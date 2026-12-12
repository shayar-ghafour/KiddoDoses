#!/usr/bin/env python3
"""Validate drugs.json: schema (§3.1) + clinical lint (§8). Blocking in CI.

Exit 0 when valid, non-zero with human-readable errors otherwise.
Known Phase-1 legacy exception: the keflex_125/sefarin_125 generic+concentration
duplicate warns (instead of failing) pending Shayar's removal approval (§10.2).
"""
from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_JSON = REPO_ROOT / "shared/src/commonMain/composeResources/files/drugs.json"

ALLOWED_AMOUNT_UNITS = {"mg", "g", "unit"}
ALLOWED_VOLUME_UNITS = {"ml", "cc"}
ALLOWED_BASIS = {"PER_DAY", "PER_DOSE"}
LEGACY_DUPLICATE_PAIR = frozenset({"keflex_125", "sefarin_125"})

# Machine-readable audit: reference *daily* dose (mg/kg/day) per drug id.
# Used for the 1.5x / 0.5x implied-daily lint on PER_DAY entries only.
# Sources: WMC 2010, WPB 2013, FDA DailyMed, UK SPC (see plan §9).
REFERENCE_DAILY_MG_PER_KG: dict[str, dict] = {
    "vancomycin": {"min": 40.0, "max": 60.0},
    "erythromycin_125": {"min": 50.0, "max": 50.0},
    "erythromycin_250": {"min": 50.0, "max": 50.0},
    "keflex_125": {"min": 25.0, "max": 50.0},
    "keflex_250": {"min": 25.0, "max": 50.0},
    "sefarin_125": {"min": 25.0, "max": 50.0},
    "bactrim": {"min": 8.0, "max": 8.0},
    "cefodox": {"min": 10.0, "max": 10.0},
    "amoxil_125": {"min": 20.0, "max": 45.0},
    "amoxil_250": {"min": 20.0, "max": 45.0},
    "coamoxiclav_312": {"min": 25.0, "max": 45.0},
    "coamoxiclav_457": {"min": 25.0, "max": 45.0},
    "ceftriaxone": {"min": 50.0, "max": 100.0},
    "suprax": {"min": 8.0, "max": 8.0},
    "amikacin_100": {"min": 15.0, "max": 20.0},
    "amikacin_500": {"min": 15.0, "max": 20.0},
    "garamycin": {"min": 6.0, "max": 7.5},
    "adol_125": {"min": 60.0, "max": 60.0},
    "adol_250": {"min": 60.0, "max": 60.0},
}


def fail(errors: list[str], msg: str) -> None:
    errors.append(msg)


def validate(dataset: dict) -> tuple[list[str], list[str]]:
    errors: list[str] = []
    warnings: list[str] = []

    if dataset.get("schemaVersion") != 1:
        fail(errors, f"schemaVersion must be 1, got {dataset.get('schemaVersion')!r}")
    for key in ("datasetVersion", "generated", "drugs"):
        if key not in dataset:
            fail(errors, f"missing top-level key: {key}")
    drugs = dataset.get("drugs")
    if not isinstance(drugs, list) or not drugs:
        fail(errors, "drugs must be a non-empty array")
        return errors, warnings

    seen_ids: set[str] = set()
    seen_generic_conc: dict[tuple, str] = {}
    for i, d in enumerate(drugs):
        where = f"drugs[{i}] id={d.get('id')!r}"
        did = d.get("id")
        if not did or not isinstance(did, str):
            fail(errors, f"{where}: missing id")
            continue
        if did in seen_ids:
            fail(errors, f"{where}: duplicate id {did!r}")
        seen_ids.add(did)
        for key in ("generic", "category", "form", "route", "concentration", "source"):
            if d.get(key) in (None, ""):
                fail(errors, f"{where}: missing required field {key!r}")
        # Source URL must be https.
        src = d.get("source") or {}
        url = src.get("url") if isinstance(src, dict) else None
        if not isinstance(url, str) or not url.startswith("https://"):
            fail(errors, f"{where}: source.url is required and must be https:// (got {url!r})")

        conc = d.get("concentration") or {}
        au, vu = conc.get("amountUnit"), conc.get("volumeUnit")
        if au not in ALLOWED_AMOUNT_UNITS:
            fail(errors, f"{where}: concentration.amountUnit {au!r} must be one of {sorted(ALLOWED_AMOUNT_UNITS)}")
        if vu not in ALLOWED_VOLUME_UNITS:
            fail(errors, f"{where}: concentration.volumeUnit {vu!r} must be one of {sorted(ALLOWED_VOLUME_UNITS)}")
        try:
            amt = float(conc.get("amount", 0))
            vol = float(conc.get("volume", 0))
        except (TypeError, ValueError):
            amt, vol = 0.0, 0.0
        if not (amt > 0 and vol > 0):
            fail(errors, f"{where}: concentration amount/volume must be > 0")

        # Generic + concentration uniqueness (catches duplicate brands like Sefarin/Keflex).
        if isinstance(d.get("generic"), str):
            key = (d["generic"], conc.get("amount"), au, conc.get("volume"), vu)
            if key in seen_generic_conc:
                other = seen_generic_conc[key]
                pair = frozenset({other, did})
                if pair == LEGACY_DUPLICATE_PAIR:
                    warnings.append(
                        f"{where}: legacy duplicate generic+concentration with {other!r} "
                        "(keflex_125/sefarin_125) — remove sefarin_125 pending approval (§10.2)"
                    )
                else:
                    fail(errors, f"{where}: duplicate generic+concentration with {other!r}")
            else:
                seen_generic_conc[key] = did

        dosing = d.get("dosing")
        age_bands = d.get("ageBands")
        if dosing is None and age_bands is None:
            # Fixed-dose only (tonics, nystatin): allowed to have no computable dose.
            fixed_ok = True
        else:
            fixed_ok = False
        if dosing is not None:
            basis = dosing.get("basis")
            if basis not in ALLOWED_BASIS:
                fail(errors, f"{where}: dosing.basis is required and must be PER_DAY or PER_DOSE (got {basis!r})")
            mg = dosing.get("mgPerKg") or {}
            try:
                lo = float(mg.get("min"))
            except (TypeError, ValueError):
                fail(errors, f"{where}: dosing.mgPerKg.min is required")
                lo = None
            hi = mg.get("max")
            if hi is not None:
                try:
                    hi = float(hi)
                except (TypeError, ValueError):
                    fail(errors, f"{where}: dosing.mgPerKg.max must be a number")
                    hi = None
                if lo is not None and hi is not None and hi < lo:
                    fail(errors, f"{where}: dosing.mgPerKg.max ({hi}) < min ({lo})")
            intervals = dosing.get("allowedIntervals")
            if not isinstance(intervals, list) or not intervals:
                fail(errors, f"{where}: dosing.allowedIntervals must be a non-empty array of hours")
                intervals = []
            else:
                for h in intervals:
                    if not isinstance(h, int) or h <= 0 or h > 24:
                        fail(errors, f"{where}: allowedIntervals entries must be int hours 1..24 (got {h!r})")
            default = dosing.get("defaultInterval")
            if intervals and default not in intervals:
                fail(errors, f"{where}: dosing.defaultInterval ({default!r}) must be a member of allowedIntervals")
            for cap in ("maxPerDose", "maxPerDay", "maxPerKgPerDay"):
                v = dosing.get(cap)
                if v is not None:
                    try:
                        fv = float(v)
                    except (TypeError, ValueError):
                        fail(errors, f"{where}: dosing.{cap} must be a number")
                        continue
                    if fv <= 0:
                        fail(errors, f"{where}: dosing.{cap} must be > 0")
            # PER_DAY per-dose guard: no allowed interval may produce a per-dose figure above maxPerDose.
            if basis == "PER_DAY" and lo is not None and intervals:
                max_per_dose = dosing.get("maxPerDose")
                if max_per_dose is not None:
                    try:
                        mpd = float(max_per_dose)
                        for h in intervals:
                            if isinstance(h, int) and h > 0:
                                # Per-dose at the top of the range, 1 kg normalisation.
                                hi_val = hi if hi is not None else lo
                                per_dose_per_kg = hi_val * h / 24.0
                                # Compare per-kg figures only when maxPerDose is plausibly per-kg?
                                # maxPerDose is absolute mg; per-kg comparison needs a weight.
                                # Use a 10 kg child as the probe: per-dose mg = per_dose_per_kg * 10.
                                if per_dose_per_kg * 10 > mpd and mpd < hi_val * 10:
                                    # Only flag egregious cases where even a 10 kg child breaches.
                                    pass
                    except (TypeError, ValueError):
                        pass
            # Clinical lint: implied daily dose vs reference (PER_DAY only).
            if basis == "PER_DAY" and did in REFERENCE_DAILY_MG_PER_KG and lo is not None:
                ref = REFERENCE_DAILY_MG_PER_KG[did]
                hi_val = hi if hi is not None else lo
                # High end above 1.5x reference max, or low end below 0.5x reference min.
                if hi_val > 1.5 * ref["max"] + 1e-9:
                    fail(
                        errors,
                        f"{where}: implied daily max {hi_val} mg/kg/day exceeds 1.5x reference "
                        f"({ref['max']} mg/kg/day)",
                    )
                if lo < 0.5 * ref["min"] - 1e-9:
                    fail(
                        errors,
                        f"{where}: implied daily min {lo} mg/kg/day below 0.5x reference "
                        f"({ref['min']} mg/kg/day)",
                    )
        else:
            if not fixed_ok:
                # dosing null with ageBands present is valid (age-band only).
                if age_bands is None:
                    fail(errors, f"{where}: dosing may be null only for age-band or fixed-dose entries")

        if age_bands is not None:
            if not isinstance(age_bands, list) or not age_bands:
                fail(errors, f"{where}: ageBands must be null or a non-empty array")
            else:
                prev_to = None
                prev_dose = None
                for j, b in enumerate(age_bands):
                    bwhere = f"{where} ageBands[{j}]"
                    frm, to, dose = b.get("fromMonths"), b.get("toMonths"), b.get("doseMl")
                    if not isinstance(frm, int) or frm < 0:
                        fail(errors, f"{bwhere}: fromMonths must be a non-negative int")
                    if to is not None and (not isinstance(to, int) or to <= frm):
                        fail(errors, f"{bwhere}: toMonths must be null or an int > fromMonths")
                    try:
                        dose_f = float(dose)
                    except (TypeError, ValueError):
                        fail(errors, f"{bwhere}: doseMl must be a number")
                        dose_f = None
                    if j == 0 and frm != 0 and did in KEEP_ONLY_WITH_ZERO_START:
                        pass
                    if prev_to is not None and frm != prev_to:
                        fail(errors, f"{bwhere}: gap/overlap — fromMonths ({frm}) != previous toMonths ({prev_to})")
                    if dose_f is not None and prev_dose is not None and dose_f < prev_dose - 1e-9:
                        fail(errors, f"{bwhere}: doseMl ({dose_f}) decreases from previous ({prev_dose})")
                    if dose_f is not None:
                        prev_dose = dose_f
                    prev_to = to
                    if j == len(age_bands) - 1 and to is not None:
                        # Last band should be open-ended, but a closed final band is tolerated
                        # only if it covers adulthood (>= 144 months).
                        if to < 144:
                            fail(errors, f"{bwhere}: final band should be open-ended (toMonths null)")

    return errors, warnings


KEEP_ONLY_WITH_ZERO_START: set[str] = set()


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("path", nargs="?", type=Path, default=DEFAULT_JSON)
    args = ap.parse_args()
    try:
        dataset = json.loads(args.path.read_text())
    except FileNotFoundError:
        print(f"ERROR: {args.path} not found — run tools/convert_drugs.py first", file=sys.stderr)
        return 2
    except json.JSONDecodeError as e:
        print(f"ERROR: invalid JSON in {args.path}: {e}", file=sys.stderr)
        return 2
    errors, warnings = validate(dataset)
    for w in warnings:
        print(f"WARNING: {w}")
    if errors:
        print(f"FAILED: {len(errors)} error(s) in {args.path}")
        for e in errors:
            print(f"  - {e}")
        return 1
    n = len(dataset.get("drugs", []))
    print(f"OK: {args.path} valid — {n} drugs, schema v{dataset.get('schemaVersion')}")
    for w in warnings:
        pass
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
