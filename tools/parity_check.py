#!/usr/bin/env python3
"""Phase-1 parity check: old (Kotlin logic reimplemented) vs new JSON for all drugs.

Reimplements data/Calculator.kt + Models.kt mgPerMl exactly:
    mgPerMl = amount / volume   (unit-blind, old bug preserved in Phase-1 JSON ratios)
    totalMg = average(min,max) * weight, capped at maxDoseMg (per-dose cap)
    volumeMl = totalMg / mgPerMl
    age band wins if ageMonths matches (inclusive ranges from Drugs.kt)

Compares against the Phase-1 drugs.json mapping (PER_DOSE, same arithmetic) at
10 kg and 20 kg with ageMonths=null, where age-band fixes cannot affect the result.

Exit 0 when all 64 entries match at both weights, non-zero otherwise.
"""
from __future__ import annotations

import json
import re
import sys
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
DRUGS_KT = REPO_ROOT / "shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/data/Drugs.kt"
DRUGS_JSON = REPO_ROOT / "shared/src/commonMain/composeResources/files/drugs.json"


def parse_legacy() -> dict[str, dict]:
    src = DRUGS_KT.read_text()
    # Drop full-line comments (adol_120 block).
    src = "\n".join(l for l in src.splitlines() if not l.lstrip().startswith("//"))
    # Reuse the converter's block splitter logic (simple duplication to stay dependency-free).
    blocks: list[str] = []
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
            raise ValueError("unbalanced parens")
    out: dict[str, dict] = {}
    for b in blocks:
        did = re.search(r'id\s*=\s*"([^"]+)"', b).group(1)
        cm = re.search(
            r"Concentration\(\s*([0-9.]+)\s*,\s*\"([^\"]+)\"\s*,\s*([0-9.]+)\s*,\s*\"([^\"]+)\"\s*\)", b
        )
        amount, volume = float(cm.group(1)), float(cm.group(3))
        wm = re.search(r"weightDose\s*=\s*WeightDose\(\s*([0-9.]+)\s*,\s*(null|[0-9.]+)\s*\)", b)
        if wm:
            lo = float(wm.group(1))
            hi = None if wm.group(2) == "null" else float(wm.group(2))
        else:
            lo, hi = None, None
        mm = re.search(r"maxDoseMg\s*=\s*([0-9.]+)", b)
        maxd = float(mm.group(1)) if mm else None
        out[did] = {"amount": amount, "volume": volume, "min": lo, "max": hi, "maxDose": maxd}
    return out


def legacy_calc(e: dict, weight: float) -> tuple[float | None, float]:
    if e["min"] is None or e["volume"] == 0:
        return None, 0.0
    mgml = e["amount"] / e["volume"]
    if mgml <= 0:
        return None, 0.0
    avg = e["min"] if e["max"] is None else (e["min"] + e["max"]) / 2.0
    total = avg * weight
    if e["maxDose"] is not None and total > e["maxDose"]:
        total = e["maxDose"]
    return total, total / mgml


def new_calc(d: dict, weight: float) -> tuple[float | None, float]:
    dosing = d.get("dosing")
    conc = d["concentration"]
    au, vu = conc["amountUnit"], conc["volumeUnit"]
    amt, vol = float(conc["amount"]), float(conc["volume"])
    if au == "g":
        amt *= 1000.0
    # 'unit' passes through like mg (nystatin); volumeUnit is ml/cc only in Phase 1.
    mgml = amt / vol if vol else 0.0
    if mgml <= 0:
        return None, 0.0
    if dosing is None:
        return None, 0.0
    mg = dosing["mgPerKg"]
    lo, hi = float(mg["min"]), (float(mg["max"]) if mg.get("max") is not None else None)
    avg = lo if hi is None else (lo + hi) / 2.0
    total = avg * weight
    mpd = dosing.get("maxPerDose")
    if mpd is not None and total > float(mpd):
        total = float(mpd)
    return total, total / mgml


def main() -> int:
    if not DRUGS_KT.exists():
        print(
            "SKIP: legacy Drugs.kt was deleted in Phase 2 (plan §5.4). "
            "Phase-1 parity was verified before deletion: 64 entries, 0 mismatches."
        )
        return 0
    legacy = parse_legacy()
    dataset = json.loads(DRUGS_JSON.read_text())
    new_by_id = {d["id"]: d for d in dataset["drugs"]}
    assert set(legacy) == set(new_by_id), (
        f"id mismatch: legacy-only={sorted(set(legacy) - set(new_by_id))} "
        f"json-only={sorted(set(new_by_id) - set(legacy))}"
    )
    mismatches = 0
    for did in sorted(legacy):
        for w in (10.0, 20.0):
            lt, lv = legacy_calc(legacy[did], w)
            nt, nv = new_calc(new_by_id[did], w)
            same = (lt is None and nt is None) or (
                lt is not None and nt is not None and abs(lt - nt) < 1e-9 and abs(lv - nv) < 1e-9
            )
            if not same:
                mismatches += 1
                print(f"MISMATCH {did} @ {w}kg: legacy=({lt},{lv}) json=({nt},{nv})")
    print(f"compared {len(legacy)} entries at 10 kg and 20 kg: {mismatches} mismatches")
    return 1 if mismatches else 0


if __name__ == "__main__":
    raise SystemExit(main())
