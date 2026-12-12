#!/usr/bin/env python3
"""Convert Drugs.kt (hardcoded Kotlin table) to drugs.json.

Default (Phase 2): corrected dataset per plan §9 — PER_DAY daily totals with corrected
values, fixed concentrations, contiguous age bands, 7 proprietary tonics + sefarin_125
removed (56 entries). Needs Shayar's sign-off per §10 (removals + store-copy count).

    python3 tools/convert_drugs.py

Phase-1 reproduction (behaviour-preserving parity baseline, 64 entries, all PER_DOSE):

    python3 tools/convert_drugs.py --phase1

Phase-1 choices (parity only): concentrations normalised to valid units while preserving
the numeric amount/volume ratio (so the 600 ml amoxicillin and 0.38 ml protec bugs are
byte-identical); age bands removed from antibiotics/ibuprofen; intervals inferred from
the legacy frequency string; https placeholder source per category.
"""
from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_SRC = REPO_ROOT / "shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/data/Drugs.kt"
DEFAULT_OUT = REPO_ROOT / "shared/src/commonMain/composeResources/files/drugs.json"

# Age dosing is kept only for these four syrups (plan 5.3).
KEEP_AGE_BANDS = {"zinc_10", "chlorpheneramine", "desloratidne", "loratidine"}

# Plan §10: recommended removals (need Shayar's approval). Tonics carry no dose and
# `1 bottle / 1 bottle` concentrations the schema rejects; sefarin duplicates keflex_125.
REMOVE_IDS = {
    "bonnisan", "bronquium", "coldin", "colic_ez", "prospan", "solvodin", "tussilet",
    "sefarin_125",
}

# Plan §3.2: these 8 stay PER_DOSE and must never be divided by a frequency.
PER_DOSE_IDS = {
    "aminophyline", "phenytoin", "luminal",           # loading doses
    "adrenalin", "atropine", "midazolam", "calcium_gluconate", "zofran",  # PRN boluses
}

WMC_URL = "https://iris.who.int/handle/10665/44309"
WMC_TITLE = "WHO Model Formulary for Children 2010"
WPB_URL = "https://iris.who.int/handle/10665/44774"
WPB_TITLE = "WHO Pocket Book of Hospital Care for Children 2013"
DAILYMED_URL = "https://dailymed.nlm.nih.gov/dailymed/"
DAILYMED_TITLE = "FDA prescribing information via DailyMed"

# Plan §9.1: corrected daily values (verified against WMC/WPB/FDA). IDs not listed here
# and not in PER_DOSE_IDS convert neutrally: daily = legacy per-dose x 24/defaultInterval,
# which keeps the displayed per-dose figure at the default interval unchanged.
FDA_IDS = {"cefodox", "amoxil_125", "amoxil_250", "coamoxiclav_312", "coamoxiclav_457", "suprax"}

# Explicit Phase-2 dosing overrides: id -> dict. mg values are DAILY totals (PER_DAY)
# except for ids in PER_DOSE_IDS (per-administration). max keys map to dosing caps.
PHASE2_DOSING: dict[str, dict] = {
    "vancomycin": {"min": 40.0, "max": 60.0, "intervals": [8],
                   "maxPerDose": 1000.0, "maxPerDay": 2000.0, "maxPerKgPerDay": 60.0},
    "erythromycin_125": {"min": 50.0, "max": None, "intervals": [6], "maxPerDose": 2000.0},
    "erythromycin_250": {"min": 50.0, "max": None, "intervals": [6], "maxPerDose": 2000.0},
    "keflex_125": {"min": 25.0, "max": 50.0, "intervals": [6], "maxPerDose": 1000.0},
    "keflex_250": {"min": 25.0, "max": 50.0, "intervals": [6], "maxPerDose": 1000.0},
    "bactrim": {"min": 8.0, "max": None, "intervals": [12], "maxPerDose": 960.0},
    "cefodox": {"min": 10.0, "max": None, "intervals": [12], "maxPerDose": 400.0},
    "amoxil_125": {"min": 20.0, "max": 45.0, "intervals": [8, 12], "maxPerDose": 500.0},
    "amoxil_250": {"min": 20.0, "max": 45.0, "intervals": [8, 12], "maxPerDose": 1000.0},
    "coamoxiclav_312": {"min": 25.0, "max": 45.0, "intervals": [12], "maxPerDose": 1500.0},
    "coamoxiclav_457": {"min": 25.0, "max": 45.0, "intervals": [12], "maxPerDose": 1500.0},
    "ceftriaxone": {"min": 50.0, "max": 100.0, "intervals": [24, 12], "maxPerDose": 4000.0},
    "suprax": {"min": 8.0, "max": None, "intervals": [24, 12], "maxPerDose": 400.0},
    "amikacin_100": {"min": 15.0, "max": 20.0, "intervals": [24], "maxPerDose": 1500.0},
    "amikacin_500": {"min": 15.0, "max": 20.0, "intervals": [24], "maxPerDose": 1500.0},
    "garamycin": {"min": 6.0, "max": 7.5, "intervals": [24], "maxPerDose": 240.0},
    # Plan §9.1 table gives 60-75 with [6,4]; §9.3 caps syrups at maxPerKgPerDay 60
    # (75 is IV-only). Implemented literally; the daily cap enforces the 60 ceiling.
    "adol_125": {"min": 60.0, "max": 75.0, "intervals": [6, 4],
                 "maxPerDose": 1000.0, "maxPerKgPerDay": 60.0},
    "adol_250": {"min": 60.0, "max": 75.0, "intervals": [6, 4],
                 "maxPerDose": 1000.0, "maxPerKgPerDay": 60.0},
    # Plan §9.2 floor raises (legacy per-dose -> daily via default interval).
    "ampicillin_vial": {"min": 200.0, "max": None, "intervals": [6], "maxPerDose": 2000.0},
    "allermine": {"min": 1.0, "max": None, "intervals": [6, 8], "maxPerDose": 10.0},
    # 75 mg/kg/day is IV-only (§6.3); syrups stay capped at 60.
    "paracetamol_amp": {"min": 60.0, "max": 75.0, "intervals": [6],
                       "maxPerDose": 1000.0, "maxPerKgPerDay": 75.0},
    "paracetamol_vial": {"min": 60.0, "max": 75.0, "intervals": [6],
                        "maxPerDose": 1000.0, "maxPerKgPerDay": 75.0},
    "meronem": {"min": 30.0, "max": 120.0, "intervals": [8], "maxPerDose": 2000.0},
    "acyclovir": {"min": 30.0, "max": 45.0, "intervals": [8], "maxPerDose": 1500.0},
    "ponstan": {"min": 19.5, "max": None, "intervals": [8], "maxPerKgPerDay": 25.0},
    # PER_DOSE loading / PRN entries keep legacy per-administration values.
    "aminophyline": {"min": 5.0, "max": 6.0, "intervals": [24], "maxPerDose": 300.0},
    "phenytoin": {"min": 15.0, "max": 20.0, "intervals": [24], "maxPerDose": 1000.0},
    "luminal": {"min": 15.0, "max": 20.0, "intervals": [24], "maxPerDose": 1000.0},
    "zofran": {"min": 0.1, "max": 0.15, "intervals": [8], "maxPerDose": 8.0},
}

# Plan §9.6: true reconstituted concentrations.
CONC_OVERRIDE: dict[str, dict] = {
    "amoxicillin_inj": {"amount": 1000.0, "amountUnit": "mg", "volume": 10.0, "volumeUnit": "ml"},
    "protec": {"amount": 40.0, "amountUnit": "mg", "volume": 10.0, "volumeUnit": "ml"},
}


def source_for(category: str, drug_id: str) -> dict:
    if drug_id in FDA_IDS:
        return {"title": DAILYMED_TITLE, "url": DAILYMED_URL,
                "reviewed": "2026-12-12", "reviewer": "medic"}
    if category == "ANTIBIOTIC":
        return {"title": WMC_TITLE, "url": WMC_URL, "reviewed": "2026-12-12", "reviewer": "medic"}
    if category == "SYRUP":
        return {"title": WPB_TITLE, "url": WPB_URL, "reviewed": "2026-12-12", "reviewer": "medic"}
    return {"title": WMC_TITLE, "url": WMC_URL, "reviewed": "2026-12-12", "reviewer": "medic"}


def source_for_phase1(category: str) -> dict:
    if category == "ANTIBIOTIC":
        return {"title": WMC_TITLE, "url": WMC_URL, "reviewed": "2026-12-11", "reviewer": "medic"}
    if category == "SYRUP":
        return {"title": WPB_TITLE, "url": WPB_URL, "reviewed": "2026-12-11", "reviewer": "medic"}
    return {"title": WMC_TITLE, "url": WMC_URL, "reviewed": "2026-12-11", "reviewer": "medic"}


def strip_line_comments(src: str) -> str:
    """Remove // line comments (the adol_120 block is fully commented out)."""
    out = []
    for line in src.splitlines():
        stripped = line.lstrip()
        if stripped.startswith("//"):
            continue
        if "//" in line:
            line = line.split("//", 1)[0]
        out.append(line)
    return "\n".join(out)


def extract_drug_blocks(src: str) -> list[str]:
    """Extract each top-level Drug(...) block, respecting nested parens."""
    blocks = []
    idx = 0
    while True:
        m = re.search(r"\bDrug\(", src[idx:])
        if not m:
            break
        start = idx + m.start()
        paren = src.index("(", start)
        depth = 0
        i = paren
        in_str = False
        esc = False
        while i < len(src):
            ch = src[i]
            if in_str:
                if esc:
                    esc = False
                elif ch == "\\":
                    esc = True
                elif ch == '"':
                    in_str = False
            else:
                if ch == '"':
                    in_str = True
                elif ch == "(":
                    depth += 1
                elif ch == ")":
                    depth -= 1
                    if depth == 0:
                        blocks.append(src[start : i + 1])
                        idx = i + 1
                        break
            i += 1
        else:
            raise ValueError("unbalanced parens parsing Drug block")
    return blocks


def get_str(block: str, key: str) -> str | None:
    m = re.search(rf"{key}\s*=\s*\"([^\"]*)\"", block)
    return m.group(1) if m else None


def get_nullable_str(block: str, key: str) -> str | None:
    m = re.search(rf"{key}\s*=\s*(null|\"([^\"]*)\")", block)
    if not m:
        return None
    if m.group(1) == "null":
        return None
    return m.group(2)


def get_enum_tail(block: str, key: str) -> str | None:
    m = re.search(rf"{key}\s*=\s*DrugCategory\.(\w+)", block)
    if m:
        return m.group(1)
    m = re.search(rf"{key}\s*=\s*DrugForm\.(\w+)", block)
    if m:
        return m.group(1)
    m = re.search(rf"{key}\s*=\s*DosingType\.(\w+)", block)
    if m:
        return m.group(1)
    return None


def get_float(block: str, key: str) -> float | None:
    m = re.search(rf"{key}\s*=\s*([0-9]+\.[0-9]+|[0-9]+)", block)
    return float(m.group(1)) if m else None


def parse_concentration(block: str) -> dict:
    m = re.search(
        r"Concentration\(\s*([0-9]+\.[0-9]+|[0-9]+)\s*,\s*\"([^\"]+)\"\s*,"
        r"\s*([0-9]+\.[0-9]+|[0-9]+)\s*,\s*\"([^\"]+)\"\s*\)",
        block,
    )
    if not m:
        raise ValueError(f"no Concentration found in block: {block[:120]}")
    return {
        "amount": float(m.group(1)),
        "unit": m.group(2),
        "volume": float(m.group(3)),
        "volumeUnit": m.group(4),
    }


def parse_weight_dose(block: str) -> dict | None:
    m = re.search(
        r"weightDose\s*=\s*WeightDose\(\s*([0-9]+\.[0-9]+|[0-9]+)\s*,\s*(null|[0-9]+\.[0-9]+|[0-9]+)\s*\)",
        block,
    )
    if not m:
        return None
    lo = float(m.group(1))
    hi_raw = m.group(2)
    hi = None if hi_raw == "null" else float(hi_raw)
    return {"min": lo, "max": hi}


def parse_age_doses(block: str) -> list[dict]:
    m = re.search(r"ageDoses\s*=\s*listOf\((.*?)\)\s*,?\s*\n?\s*route", block, re.DOTALL)
    if not m:
        m2 = re.search(r"ageDoses\s*=\s*listOf\((.*?)\)", block, re.DOTALL)
        if not m2 or "AgeDose" not in m2.group(1):
            return []
        inner = m2.group(1)
    else:
        inner = m.group(1)
    out = []
    for am in re.finditer(
        r'AgeDose\(\s*"([^"]+)"\s*,\s*([0-9]+)\s*,\s*([0-9]+)\s*,\s*([0-9]+\.[0-9]+|[0-9]+)\s*\)',
        inner,
    ):
        out.append(
            {"label": am.group(1), "min": int(am.group(2)), "max": int(am.group(3)), "doseMl": float(am.group(4))}
        )
    return out


def infer_intervals(frequency: str) -> list[int]:
    f = frequency.lower()
    intervals: list[int] = []
    if "once daily" in f or "once-daily" in f or "single dose" in f or "once daily or" in f:
        intervals.append(24)
    if "twice daily" in f:
        intervals.append(12)
    if "three times daily" in f:
        intervals.append(8)
    for m in re.finditer(r"every\s+([0-9]+)(?:\s*[-–]\s*([0-9]+))?\s*hour", f):
        a = int(m.group(1))
        intervals.append(a)
        if m.group(2):
            b = int(m.group(2))
            if b != a:
                intervals.append(b)
    seen: list[int] = []
    for v in intervals:
        if v not in seen:
            seen.append(v)
    if not seen:
        return [24]
    return seen


def normalise_concentration(c: dict) -> dict:
    amount, unit, volume, vunit = c["amount"], c["unit"], c["volume"], c["volumeUnit"]
    if unit == "unit":
        amount_unit = "unit"
    else:
        amount_unit = "mg"
    if vunit in ("ml", "cc"):
        volume_unit = vunit
    else:
        volume_unit = "ml"
    return {"amount": amount, "amountUnit": amount_unit, "volume": volume, "volumeUnit": volume_unit}


def build_age_bands(drug_id: str, age_doses: list[dict]) -> list[dict] | None:
    if drug_id not in KEEP_AGE_BANDS:
        return None
    if not age_doses:
        return None
    ordered = sorted(age_doses, key=lambda a: (a["min"], a["max"]))
    bands = []
    for i, a in enumerate(ordered):
        frm = a["min"] if i == 0 else bands[-1]["toMonths"]
        to = None if i == len(ordered) - 1 else ordered[i + 1]["min"]
        if to is not None and to <= frm:
            to = None if i == len(ordered) - 1 else ordered[i + 1]["max"]
        bands.append({"label": a["label"], "fromMonths": frm, "toMonths": to, "doseMl": a["doseMl"]})
    if drug_id == "desloratidne":
        bands = [
            {"label": "1-5 years", "fromMonths": 12, "toMonths": 60, "doseMl": 2.5},
            {"label": "6-11 years", "fromMonths": 60, "toMonths": 132, "doseMl": 5.0},
            {"label": "Over 12 years", "fromMonths": 132, "toMonths": None, "doseMl": 10.0},
        ]
    elif drug_id == "loratidine":
        bands = [
            {"label": "2-5 years", "fromMonths": 24, "toMonths": 60, "doseMl": 5.0},
            {"label": "Over 6 years", "fromMonths": 60, "toMonths": None, "doseMl": 10.0},
        ]
    elif drug_id == "zinc_10":
        bands = [
            {"label": "Under 6 months", "fromMonths": 0, "toMonths": 6, "doseMl": 5.0},
            {"label": "6 months and over", "fromMonths": 6, "toMonths": None, "doseMl": 10.0},
        ]
    elif drug_id == "chlorpheneramine":
        bands = [
            {"label": "2-6 years", "fromMonths": 24, "toMonths": 72, "doseMl": 2.5},
            {"label": "6-12 years", "fromMonths": 72, "toMonths": 144, "doseMl": 5.0},
            {"label": "Over 12 years", "fromMonths": 144, "toMonths": None, "doseMl": 10.0},
        ]
    return bands


def frequency_for(intervals: list[int]) -> str:
    if intervals == [24]:
        return "Once daily"
    if len(intervals) == 1:
        return f"Every {intervals[0]} hours"
    if intervals == [24, 12]:
        return "Once daily or every 12 hours"
    return "Every " + " or ".join(str(h) for h in intervals) + " hours"


def mg_dict(lo: float, hi: float | None) -> dict:
    d: dict = {"min": lo}
    if hi is not None:
        d["max"] = hi
    return d


def indications_for(drug_id: str, dosing_mg: dict) -> list[dict]:
    """Labelled slider stops (§6.3) + maintenance/indication variants (§9.4, §9.5)."""
    std = {"label": "Standard", "mgPerKg": dict(dosing_mg), "default": True}
    if drug_id in ("amoxil_125", "amoxil_250"):
        return [std,
                {"label": "Mild infection", "mgPerKg": {"min": 20.0, "max": 25.0}, "default": False},
                {"label": "Severe or otitis media", "mgPerKg": {"min": 40.0, "max": 45.0}, "default": False}]
    if drug_id in ("coamoxiclav_312", "coamoxiclav_457"):
        return [std,
                {"label": "Less severe", "mgPerKg": {"min": 25.0}, "default": False},
                {"label": "Otitis, sinusitis, LRTI", "mgPerKg": {"min": 45.0}, "default": False}]
    if drug_id == "ceftriaxone":
        return [std,
                {"label": "Skin and soft tissue", "mgPerKg": {"min": 50.0}, "default": False},
                {"label": "Meningitis", "mgPerKg": {"min": 100.0}, "default": False}]
    if drug_id == "meronem":
        # Per-dose 10/20/40 q8h -> daily 30/60/120.
        return [{"label": "Complicated skin (10 mg/kg/dose)", "mgPerKg": {"min": 30.0}, "default": True},
                {"label": "Intra-abdominal (20 mg/kg/dose)", "mgPerKg": {"min": 60.0}, "default": False},
                {"label": "Meningitis (40 mg/kg/dose)", "mgPerKg": {"min": 120.0}, "default": False}]
    if drug_id == "acyclovir":
        return [std,
                {"label": "Encephalitis / zoster (20 mg/kg/dose)",
                 "mgPerKg": {"min": 60.0}, "default": False}]
    if drug_id == "aminophyline":
        return [{"label": "Loading", "mgPerKg": dict(dosing_mg), "default": True},
                {"label": "Maintenance (5 mg/kg every 6 hours)",
                 "mgPerKg": {"min": 5.0}, "default": False}]
    if drug_id == "phenytoin":
        return [{"label": "Loading", "mgPerKg": dict(dosing_mg), "default": True},
                {"label": "Maintenance (2.5-5 mg/kg twice daily, max 300 mg/day)",
                 "mgPerKg": {"min": 2.5, "max": 5.0}, "default": False}]
    if drug_id == "luminal":
        return [{"label": "Loading", "mgPerKg": dict(dosing_mg), "default": True},
                {"label": "Maintenance (2.5-5 mg/kg/day)",
                 "mgPerKg": {"min": 2.5, "max": 5.0}, "default": False}]
    return [std]


def apply_phase2(entry: dict, legacy_weight: dict | None, legacy_max: float | None) -> dict:
    """Rewrite a Phase-1 entry in place with §9 corrected values. Mutates and returns entry."""
    drug_id = entry["id"]
    if drug_id in CONC_OVERRIDE:
        entry["concentration"] = dict(CONC_OVERRIDE[drug_id])
    if entry.get("dosing") is None:
        if drug_id == "nystatin" and entry.get("notes"):
            entry["notes"] = entry["notes"] + " 1 ml (100 000 units) four times daily."
        return entry

    legacy_mg = entry["dosing"]["mgPerKg"]
    legacy_intervals = entry["dosing"]["allowedIntervals"]
    default_iv = legacy_intervals[0]
    per_dose = drug_id in PER_DOSE_IDS
    basis = "PER_DOSE" if per_dose else "PER_DAY"

    override = PHASE2_DOSING.get(drug_id)
    if override is not None:
        lo, hi = override["min"], override["max"]
        intervals = list(override["intervals"])
    elif per_dose:
        lo = legacy_mg["min"]
        hi = legacy_mg.get("max")
        intervals = legacy_intervals
    else:
        # Neutral conversion: daily total = legacy per-dose x doses/day at default interval.
        factor = 24.0 / default_iv
        lo = round(legacy_mg["min"] * factor, 6)
        hi = round(legacy_mg["max"] * factor, 6) if legacy_mg.get("max") is not None else None
        intervals = legacy_intervals

    dosing_mg = mg_dict(lo, hi)
    dosing: dict = {
        "basis": basis,
        "mgPerKg": dosing_mg,
        "allowedIntervals": intervals,
        "defaultInterval": intervals[0],
    }
    if override is not None:
        for cap in ("maxPerDose", "maxPerDay", "maxPerKgPerDay"):
            if override.get(cap) is not None:
                dosing[cap] = override[cap]
    elif legacy_max is not None:
        dosing["maxPerDose"] = legacy_max

    entry["dosing"] = dosing
    entry["frequency"] = frequency_for(intervals)
    entry["indications"] = indications_for(drug_id, dosing_mg)
    entry["source"] = source_for(entry["category"], drug_id)
    return entry


def convert_block(block: str, phase1: bool = False) -> dict:
    drug_id = get_str(block, "id")
    assert drug_id, f"missing id in block: {block[:100]}"
    generic = get_str(block, "genericName") or ""
    brand = get_nullable_str(block, "brandName")
    category = get_enum_tail(block, "category") or "SYRUP"
    form = get_enum_tail(block, "form") or "SYRUP"
    route = get_str(block, "route") or "Oral"
    frequency = get_str(block, "frequency") or "Once daily"
    notes = get_str(block, "notes")
    dilution = get_str(block, "dilutionInstructions")
    conc = parse_concentration(block)
    norm_conc = normalise_concentration(conc)
    weight = parse_weight_dose(block)
    age_doses = parse_age_doses(block)
    max_dose = get_float(block, "maxDoseMg")

    dosing = None
    indications: list[dict] = []
    if weight is not None:
        intervals = infer_intervals(frequency)
        mg: dict = {"min": weight["min"]}
        if weight["max"] is not None:
            mg["max"] = weight["max"]
        dosing = {
            "basis": "PER_DOSE",
            "mgPerKg": mg,
            "allowedIntervals": intervals,
            "defaultInterval": intervals[0],
        }
        if max_dose is not None:
            dosing["maxPerDose"] = max_dose
        indications = [{"label": "Standard", "mgPerKg": dict(mg), "default": True}]

    age_bands = build_age_bands(drug_id, age_doses)

    entry: dict = {
        "id": drug_id,
        "generic": generic,
        "brand": brand,
        "category": category,
        "form": form,
        "route": route,
        "frequency": frequency,
        "concentration": norm_conc,
        "dosing": dosing,
        "indications": indications,
        "ageBands": age_bands,
        "source": source_for_phase1(category) if phase1 else source_for(category, drug_id),
        "notes": notes,
        "dilution": dilution,
    }
    if not phase1:
        entry = apply_phase2(entry, weight, max_dose)
    return entry


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--src", type=Path, default=DEFAULT_SRC)
    ap.add_argument("--out", type=Path, default=DEFAULT_OUT)
    ap.add_argument("--phase1", action="store_true",
                    help="reproduce the behaviour-preserving Phase-1 baseline (64 entries)")
    args = ap.parse_args()

    raw = args.src.read_text()
    cleaned = strip_line_comments(raw)
    blocks = extract_drug_blocks(cleaned)
    drugs = [convert_block(b, phase1=args.phase1) for b in blocks]
    if not args.phase1:
        drugs = [d for d in drugs if d["id"] not in REMOVE_IDS]
    drugs.sort(key=lambda d: d["id"])

    if args.phase1:
        version, generated = "2026.12.11", "2026-12-11"
    else:
        version, generated = "2026.12.12", "2026-12-12"
    dataset = {
        "schemaVersion": 1,
        "datasetVersion": version,
        "generated": generated,
        "drugs": drugs,
    }
    args.out.parent.mkdir(parents=True, exist_ok=True)
    args.out.write_text(json.dumps(dataset, indent=2, ensure_ascii=False) + "\n")
    print(f"wrote {len(drugs)} drugs -> {args.out}")
    ids = [d["id"] for d in drugs]
    if len(set(ids)) != len(ids):
        print("ERROR: duplicate ids", file=sys.stderr)
        return 1
    if args.phase1:
        print("active entries: 64 (commented adol_120 excluded)")
    else:
        print(f"active entries: {len(drugs)} (7 tonics + sefarin_125 removed pending approval)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
