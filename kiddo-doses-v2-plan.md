# KiddoDoses v2 — Implementation Plan

**Repo:** `shayar-ghafour/KiddoDoses` (clone: `~/github/kiddo-doses-live`)
**Base branch:** `master` @ `ce1be07`
**Module:** `shared` — Kotlin Multiplatform, Compose Multiplatform, Kotlin 2.4.10, Gradle 9.1.0
**Dataset under change:** `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/data/Drugs.kt` (sha256 `a314c8ec98ebcee52b2de2d4a69f6765018d700a5b25027320f4c1b4df04d3a0`, 64 active entries)

This document is self-contained. It was written for an implementing agent with no access to the
audit conversation. Where a number appears, it was verified against the source file or a cited
reference. Do not substitute values from memory.

---

## 0. Ground rules

1. English only, in code, comments, UI strings and commit messages.
2. **Never commit or push to this repo without Shayar's explicit approval.** Deliver work as a
   branch plus a PR description. Do not push to `master`.
3. One PR per phase. Each PR must build and pass tests before the next phase begins.
4. Never delete or change a drug's dose without recording the reason and a source URL in the PR body.
5. Every dose in the dataset needs a `source` with an `https://` URL. A dose without a citation is
   not mergeable.
6. No new third-party dependency without noting it in the PR body (Ktor is the one planned addition).

---

## 1. Why this rewrite exists

An audit of all 64 entries found **16 entries where the dose the app displays exceeds 1.5× the
reference daily dose**. The root cause is not wrong numbers — it is that the data model cannot
express whether `mg/kg` means *per dose* or *per day*, and the dosing frequency is free text that
the calculator never reads.

Storing a **daily total** and **dividing it by a structured interval** makes that class of error
unrepresentable. That single architectural decision drives everything below.

Two further defects were found during re-verification and must also be closed:

- **Unit blindness.** `data/models/Models.kt:69` computes `mgPerMl = amount / volume` and ignores
  the units entirely. `amoxicillin_inj` is stored as `1 g / 1 vial`, which yields 1 mg/ml, so a
  20 kg child is displayed **600 ml** of IV amoxicillin (the dilution note says 1 g + 10 cc, i.e.
  100 mg/ml, i.e. 6 ml). `protec` fails the other way: 20 kg → **0.38 ml** where the reconstituted
  vial gives 3.75 ml.
- **Broken age bands.** `Calculator.kt:16–26` resolves overlapping bands with `firstOrNull`, so
  amoxicillin drops from 5 ml at 6 months to 2 ml at 7 months. Gaps at 61–71 months match no band
  and silently fall through to weight-based dosing.

### Current behaviour, for reference

`data/Calculator.kt` today:

```kotlin
var totalMg = weightDose.average * weightKg      // midpoint of the range
if (maxDose != null && totalMg > maxDose) totalMg = maxDose
```

- The **midpoint** is used, so a 20–40 mg/kg range is presented as one authoritative-looking
  30 mg/kg that appears in no formulary.
- `maxDoseMg` is applied as a **per-dose** cap.
- `maxDosePerDay` (`Models.kt:39–40`) is set on two entries (`adol_125`, `adol_250`) and is
  **never read by the calculator** — it is inert.
- `frequency` is a display string. It never affects the arithmetic.

---

## 2. Target architecture

```
shared/src/commonMain/
  composeResources/files/drugs.json          ← bundled dataset; the unconditional offline fallback
  kotlin/com/gibrsoz/kiddodose/data/
    model/Drugs.kt                           ← @Serializable DTOs mirroring the JSON
    DrugRepository.kt                        ← bundled → cached → remote, in that order
    DoseCalculator.kt                        ← pure functions, no Compose
    RemoteUpdate.kt                          ← manifest fetch, hash verify, validate, swap
  kotlin/com/gibrsoz/kiddodose/ui/main/
    DrugCard.kt                              ← slider, interval picker, basis line
tools/
  convert_drugs.py                           ← one-shot Drugs.kt → drugs.json
  validate_drugs.py                          ← schema + clinical lint, blocking in CI
.github/workflows/ci.yml                     ← build + tests + validate
```

`data/Drugs.kt` (1034 lines of hardcoded Kotlin) is **deleted at the end of Phase 2**, once the
JSON is proven equivalent.

Note: `shared/src/commonMain/composeResources/` currently contains only `drawable/`. The `files/`
directory is new. `libs.compose.components.resources` is already a dependency, so the JSON is
readable with `Res.readBytes("files/drugs.json")`.

There is no `.github/` directory today and no Ktor in `gradle/libs.versions.toml`.

---

## 3. The JSON schema

`shared/src/commonMain/composeResources/files/drugs.json` — **one file, all drugs**.

```json
{
  "schemaVersion": 1,
  "datasetVersion": "2026.12.11",
  "generated": "2026-12-11",
  "drugs": [
    {
      "id": "vancomycin",
      "generic": "Vancomycin",
      "brand": null,
      "category": "INJECTION",
      "form": "VIAL",
      "route": "IV infusion",

      "concentration": {
        "amount": 500, "amountUnit": "mg",
        "volume": 5,   "volumeUnit": "ml"
      },

      "dosing": {
        "basis": "PER_DAY",
        "mgPerKg": { "min": 40, "max": 60 },
        "allowedIntervals": [8],
        "defaultInterval": 8,
        "maxPerDose": 1000,
        "maxPerDay": 2000,
        "maxPerKgPerDay": 60
      },

      "indications": [
        { "label": "Standard", "mgPerKg": { "min": 40, "max": 60 }, "default": true }
      ],

      "ageBands": null,

      "source": {
        "title": "WHO Model Formulary for Children 2010",
        "url": "https://iris.who.int/handle/10665/44309",
        "reviewed": "2026-12-11",
        "reviewer": "medic"
      },

      "notes": "Monitor trough levels. Infuse over 60 minutes or longer.",
      "dilution": "500 mg + 5 cc N.S, further dilute, infuse over 60 minutes or longer."
    }
  ]
}
```

### 3.1 Field rules — enforced by `tools/validate_drugs.py`, blocking in CI

| Field | Rule |
|---|---|
| `dosing.basis` | **Required. No default value.** `PER_DAY` or `PER_DOSE`. |
| `concentration.amountUnit` | `mg` \| `g` \| `unit`. `g` converts ×1000 to mg. |
| `concentration.volumeUnit` | `ml` \| `cc` **only**. `vial`, `bottle`, `ampoule` are rejected. |
| `dosing.mgPerKg.max` | Optional; omit for a single value. Must be ≥ `min` when present. |
| `dosing.allowedIntervals` | Non-empty array of hours. **The UI may only offer these.** |
| `dosing.defaultInterval` | Must be a member of `allowedIntervals`. |
| `dosing.maxPerDose` / `maxPerDay` / `maxPerKgPerDay` | All optional, all independent, all enforced. |
| `ageBands` | `null`, or a contiguous, non-overlapping, monotonically non-decreasing array. |
| `source.url` | Required, must be `https://`. |
| `id` | Unique across the file. |
| `generic` + `concentration` | The pair must also be unique (this is what catches duplicate brands). |
| `dosing` | May be `null` only when the drug is age-band or fixed-dose only. |

### 3.2 The three dosing shapes

| Shape | Count | Meaning |
|---|---|---|
| `basis: PER_DAY` | 44 | Daily total ÷ interval gives the per-dose figure. |
| `basis: PER_DOSE` | 8 | No daily total exists; the value is already per administration. |
| no weight component | 12 | Age-band (4) or fixed (8); `dosing` is `null` or `ageBands` only. |

**The 8 entries that must stay `PER_DOSE` and must never be divided by a frequency:**

- Loading doses: `aminophyline`, `phenytoin`, `luminal` — a 15–20 mg/kg load is not a daily total.
- PRN boluses: `adrenalin`, `atropine`, `midazolam`, `calcium_gluconate`, `zofran` — "0.01 mg/kg
  every 3–5 minutes" has no daily ceiling at all.

Do not force these into `PER_DAY` to make the rule look uniform. The rule is "daily where a daily
total exists".

---

## 4. Phase 1 — Data migration (no UI change, no behaviour change)

**Goal:** prove the JSON can represent all 64 entries before touching the engine.

1. Write `tools/convert_drugs.py`. It parses `Drugs.kt` and emits `drugs.json` with
   `basis: "PER_DOSE"` on every entry — deliberately preserving today's behaviour so the two paths
   can be compared.
2. Write `tools/validate_drugs.py` with the rules in §3.1 plus the clinical lint in §8.
3. Add `@Serializable` DTOs in `data/model/Drugs.kt` and a `DrugRepository` that reads the bundled
   JSON via `composeResources`.
4. Keep `data/Drugs.kt` in place. Point `DrugListViewModel` at the repository. Behaviour must be
   **byte-identical** — this is the safety net.
5. Add `commonTest` assertions:
   - exactly 64 entries load;
   - every id from the old Kotlin table is present;
   - for five representative drugs (`vancomycin`, `amoxil_125`, `adol_250`, `protec`, `zinc_10`)
     the calculated mg and ml match the old Kotlin path exactly at 10 kg and 20 kg.

**Acceptance:** `./gradlew :shared:testDebugUnitTest` green, and old vs new output identical for
all 64 entries at 10 kg and 20 kg.

---

## 5. Phase 2 — Engine rewrite

**Goal:** daily totals, structured intervals, three maxima, real unit conversion.

### 5.1 `DoseCalculator.kt`

Pure functions, no Compose, no I/O, fully unit-tested.

```kotlin
fun calculate(
    drug: Drug,
    weightKg: Double?,
    ageMonths: Int?,
    selectedMgPerKg: Double,   // from the slider; defaults to mgPerKg.min
    intervalHours: Int         // from the picker; must be in allowedIntervals
): DoseResult
```

Computation, in this order:

1. `dosesPerDay = 24.0 / intervalHours`
2. If `basis == PER_DAY` → `mgPerDose = selectedMgPerKg * weightKg / dosesPerDay`
   If `basis == PER_DOSE` → `mgPerDose = selectedMgPerKg * weightKg`
3. If `maxPerDose != null && mgPerDose > maxPerDose` → clamp, set `cappedBy = PER_DOSE`
4. `mgPerDay = mgPerDose * dosesPerDay`; clamp against `maxPerDay` and
   `maxPerKgPerDay * weightKg`, set `cappedBy` to whichever bound fired
5. `volumeMl = mgPerDose / concentration.mgPerMl` (after unit conversion)
6. Return: per-dose mg, per-day mg, volume, doses per day, which cap applied, and the basis

`DoseResult` must carry `basis`, `mgPerDose`, `mgPerDay`, `dosesPerDay`, `volumeMl` and `cappedBy`.
`DoseResult.EMPTY` is retained for the "no computable dose" case.

### 5.2 Unit conversion

```kotlin
val mgPerMl: Double get() = when (amountUnit) {
    "mg"   -> amount / volume
    "g"    -> amount * 1000.0 / volume
    "unit" -> amount / volume      // nystatin: the volume carries the meaning, not mg
    else   -> error("unsupported amount unit: $amountUnit")
}
```

`volumeUnit` must be `ml` or `cc`; the parser rejects anything else. This single rule removes the
seven proprietary tonics and the two broken rows.

### 5.3 Age bands

Half-open intervals, so overlap and gaps become structurally impossible:

```json
"ageBands": [
  { "label": "Under 6 months",   "fromMonths": 0, "toMonths": 6,    "doseMl": 5 },
  { "label": "6 months and over", "fromMonths": 6, "toMonths": null, "doseMl": 10 }
]
```

`toMonths: null` means no upper bound. The validator checks contiguity (`next.from == prev.to`),
monotonic non-decreasing `doseMl`, and no overlap.

**Remove age bands from every antibiotic.** Weight is the clinical standard there, and the existing
antibiotic age tables are the source of the 5 ml → 2 ml discontinuity. Keep age dosing only for
`zinc_10`, `chlorpheneramine`, `desloratidne`, `loratidine`.

### 5.4 Delete `Drugs.kt`

Once Phase 2 tests pass, remove the Kotlin table and the now-dead `WeightDose.display` property
(`Models.kt:82–85` — it is never called by the UI or the calculator today).

### 5.5 Acceptance

- `basis` verified in both directions;
- changing the interval keeps the **daily total constant** while per-dose volume changes;
- each of the three maxima fires and is reported distinctly;
- `g` and `unit` convert correctly;
- a 20 kg IV amoxicillin dose renders ≈6 ml, not 600 ml;
- a 20 kg pantoprazole dose renders ≈3.75 ml, not 0.38 ml.

---

## 6. Phase 3 — Card UI

Everything below lives inside the **expanded** card. The collapsed card changes only by gaining
the basis line.

### 6.1 Collapsed

```
Vancomycin 500mg/5ml
10 ml = 200 mg                 ← lower bound of the range, PER_DAY ÷ q8h
Vancomycin
Every 8 hours · IV infusion
```

### 6.2 Expanded — basis line (requirement: show the basis)

```
Basis: 40 mg/kg/DAY ÷ 3 doses (every 8 h) → 13.3 mg/kg per dose
```

### 6.3 Expanded — dose slider

- Continuous from `mgPerKg.min` to `mgPerKg.max`.
- **Defaults to `min` when collapsed** (requirement).
- **Labelled stops where the range spans indications, not severity.** A bare slider invites a
  resident to slide to 100 mg/kg for an uncomplicated cellulitis:
  - `ceftriaxone` — 50 = skin and soft tissue, 100 = meningitis
  - `meronem` — 10 = complicated skin, 20 = intra-abdominal, 40 = meningitis
  - `amoxil_125` — 20–25 = mild, 40–45 = severe or otitis media
  - `coamoxiclav_312` — 25 = less severe, 45 = otitis, sinusitis, LRTI
  - `keflex_125` — 25–50 = standard, 75–100 = otitis media
- **The slider must not be able to breach a per-dose ceiling.** Paracetamol syrup caps at
  60 mg/kg/day (oral); the 75 mg/kg/day figure is IV-only and belongs to the ampoule entry.

### 6.4 Expanded — interval picker

- `SingleChoiceSegmentedButtonRow` populated **only** from `allowedIntervals`.
- Changing it recalculates the per-dose volume while the **daily total stays fixed**. That
  invariant is the entire point of the design.
- Vancomycin offers `[8]` only — a user can never select q24h and produce a 60 mg/kg bolus.
- Amoxicillin offers `[8, 12]`; ceftriaxone `[24, 12]`; paracetamol `[6, 4]`.

### 6.5 Expanded — detail rows

```
Dose:          13.3 mg/kg per dose
Volume:        10 ml (200 mg)
Per day:       600 mg = 30 mg/kg/day  (50% of the 60 mg/kg/day maximum)
Frequency:     Every 8 hours
Route:         IV infusion
Max dose:      1000 mg per dose · 2000 mg per day · 60 mg/kg/day
Concentration: 500 mg / 5 ml
Source:        WHO Model Formulary for Children 2010   ← tappable, opens source.url
Note:          Monitor trough levels…
Dilution:      500 mg + 5 cc N.S…
```

"Max dose applied" becomes specific: "Capped at 2000 mg/day", not a generic flag.

### 6.6 Safety guards

- Age: block under 1 month globally; under 3 months for paracetamol; under 6 months for ibuprofen
  and mefenamic acid.
- Weight: confirm before calculating when the value looks like a decimal slip (7.5 typed as 75).
- Never show a volume without its concentration on the same line — 40 mg/ml drops against
  20 mg/ml syrup is a 2× trap that a card showing only "3 ml" cannot catch.

---

## 7. Phase 4 — Remote dataset

Offline-first, with the bundled JSON as the unconditional fallback.

### 7.1 Dependency

Ktor is **not** currently in `gradle/libs.versions.toml`. Add:

- `ktor-client-core`
- `ktor-client-okhttp` (Android)
- `ktor-client-darwin` (iOS)

`kotlinx-serialization` (1.11.0), `okio` (3.17.0) and `datastore-preferences-core` (1.1.7) are
already present and need no change.

### 7.2 Flow

```
app launch
  └─ load cached dataset from DataStore (if present) → else bundled drugs.json
  └─ background: GET manifest.json
        {
          "datasetVersion": "2026.12.12",
          "sha256": "…",
          "url": "https://…/drugs.json",
          "size": 48120,
          "minAppSchema": 1,
          "changelog": "…"
        }
        if manifest.datasetVersion > current:
            download → verify sha256 → verify size → validate against the schema
            if ALL pass:  write to DataStore, swap, emit "dataset updated"
            if ANY fail:  keep the current dataset, log, emit "update rejected"
```

### 7.3 Non-negotiables

- **Never** replace a working dataset with one that fails validation. Keep the old one and log.
- **Hash-pinned.** The manifest carries the sha256; the app verifies before parsing.
- **Backward compatible.** If a remote file declares a `schemaVersion` higher than the app
  understands, ignore it rather than crash.
- **Versioned display.** Settings shows "Dataset v2026.12.11 · 64 drugs · updated 2 days ago", with
  a manual **Check for updates**, the changelog, and a **Revert to bundled** action.

### 7.4 Governance

Remote updates are simultaneously the feature and the risk: a dose can be corrected on a Tuesday
without store review, and so could a compromised host. Every version bump requires `medic`
sign-off and a changelog row naming the changed drugs and their sources.

---

## 8. Phase 5 — CI gate

`.github/workflows/ci.yml` (none exists today):

1. `./gradlew :shared:testDebugUnitTest`
2. `python3 tools/validate_drugs.py` — schema + clinical lint, **blocking**.

`validate_drugs.py` must fail the build on:

- missing `dosing.basis`, missing `source.url`, or a non-`https` URL
- `volumeUnit` outside `ml`/`cc`; `amountUnit` outside `mg`/`g`/`unit`
- empty `allowedIntervals`, or a `defaultInterval` not in it
- overlapping, gapped or non-monotonic `ageBands`
- duplicate `id`, or duplicate `generic` + `concentration`
- **implied daily dose above 1.5× or below 0.5× the cited reference** — the reference table lives
  in the validator, keyed by drug id, and is the machine-readable form of the audit
- any `PER_DAY` entry whose `allowedIntervals` would produce a per-dose figure above its
  `maxPerDose`

This turns the audit spreadsheet into a permanent gate rather than a one-off review.

---

## 9. Data decisions already made — apply in Phase 1

All values verified against WHO Model Formulary for Children 2010 (WMC), WHO Pocket Book of
Hospital Care for Children 2013 (WPB), FDA prescribing information via DailyMed, or UK SPC.

### 9.1 Convert to `PER_DAY` with corrected values

| id | now (per dose) | new (per day) | intervals | reference |
|---|---|---|---|---|
| `vancomycin` | 40–60 | 40–60 | [8] | WMC 15 mg/kg q8h |
| `erythromycin_125` | 30–50 | 50 | [6] | WMC 12.5 mg/kg q6h |
| `erythromycin_250` | 30–50 | 50 | [6] | WMC 12.5 mg/kg q6h |
| `keflex_125` | 25–50 | 25–50 | [6] | WMC 6.25–12.5 mg/kg q6h |
| `keflex_250` | 25–50 | 25–50 | [6] | WMC 6.25–12.5 mg/kg q6h |
| `sefarin_125` | 25–50 | 25–50 | [6] | duplicate of `keflex_125` |
| `bactrim` | 6–12 (TMP) | 8 (TMP) | [12] | WMC 4 mg/kg TMP q12h |
| `cefodox` | 8–12 | 10 | [12] | FDA 5 mg/kg q12h |
| `amoxil_125` | 20–40 | 20–45 | [8, 12] | FDA 20–45 mg/kg/day |
| `amoxil_250` | 20–40 | 20–45 | [8, 12] | FDA 20–45 mg/kg/day |
| `coamoxiclav_312` | 20–40 | 25–45 | [12] | FDA 25–45 mg/kg/day |
| `coamoxiclav_457` | 20–40 | 25–45 | [12] | FDA 25–45 mg/kg/day |
| `ceftriaxone` | 50–100 | 50–100 | [24, 12] | WMC 50–100 mg/kg/day |
| `suprax` | 8 | 8 | [24, 12] | FDA 8 mg/kg/day |
| `amikacin_100` | 15–20 | 15–20 | [24] | WMC 15–30 once daily |
| `amikacin_500` | 15–20 | 15–20 | [24] | WMC 15–30 once daily |
| `garamycin` | 6–7.5 | 6–7.5 | [24] | WMC 7.5 once daily |
| `adol_125` | 10–15 | 60–75 | [6, 4] | max 60 mg/kg/day oral |
| `adol_250` | 10–15 | 60–75 | [6, 4] | max 60 mg/kg/day oral |

### 9.2 Raise the floor where the low bound under-treats

- `ampicillin_vial`: 25 → **50** mg/kg (WMC severe infection 50 mg/kg q4–6h)
- `allermine` (chlorpheniramine injection): 0.1 → **0.25** mg/kg (WPB 0.25 mg/kg)

### 9.3 Fix the paracetamol cap

Remove the 325 mg and 500 mg figures entirely. Use `maxPerDose: 1000` and
`maxPerKgPerDay: 60`. Today those caps truncate a 30 kg child to 10.8 mg/kg per dose.

### 9.4 Add missing maxima and maintenance entries

- `aminophyline`: `maxPerDose: 300` on the loading dose; add a maintenance entry
  (5 mg/kg q6h or 0.9 mg/kg/h)
- `phenytoin`: add maintenance 2.5–5 mg/kg twice daily (max 300 mg/day)
- `luminal`: add maintenance 2.5–5 mg/kg/day
- `nystatin`: add the volume — 1 ml (100 000 units) four times daily
- `ponstan`: add `maxPerKgPerDay: 25` and surface the 6-month lower age limit

### 9.5 Add indication variants

- `acyclovir`: a separate 20 mg/kg q8h entry for encephalitis and zoster (the current 10–15
  covers mucocutaneous HSV only)
- `meronem`: 10 / 20 / 40 mg/kg by indication

### 9.6 Fix broken concentrations

- `amoxicillin_inj`: `1 g` + `10 cc` → **100 mg/ml**
- `protec`: `40 mg` + `10 cc` → **4 mg/ml**
- `paracetamol_vial` and `flagyl_iv`: currently 500 mg / 100 ml = 5 mg/ml; the usual bags are
  1 g/100 ml and 500 mg/50 ml (both 10 mg/ml). **Verify the actual product before shipping.**

---

## 10. Open decisions — need Shayar's answer before Phase 1

1. **The seven proprietary tonics** — `bonnisan`, `bronquium`, `coldin`, `colic_ez`, `prospan`,
   `solvodin`, `tussilet`. They carry no dose at all, and their concentration is stored as
   `1 bottle / 1 bottle`, which the schema rejects outright.
   *Recommendation: remove. Cough and cold combinations are not recommended under 6 years by WHO
   and most regulators.*
2. **`sefarin_125`** — a byte-for-byte duplicate of `keflex_125`. It fails the duplicate lint.
   *Recommendation: delete.*
3. **Remote host** — where does `manifest.json` live?
   *Recommendation: a Supabase Storage bucket with a versioned path, matching the Medace pattern.*
4. **Store copy** — `store/03-legal/support.html`, `store/04-screenshots/README.md`,
   `store/06-tooling/gen.py`, `store/06-tooling/icon.py` and `README.md` all say "64 drugs". If the
   tonics and Sefarin go, the count becomes 56.
   *Recommendation: update the copy and regenerate the badges.*

---

## 11. Suggested PR sequence

| PR | Scope | Risk |
|---|---|---|
| 1 | Converter, validator, DTOs, repository. `Drugs.kt` still live; behaviour identical. | Low |
| 2 | Engine rewrite — basis, intervals, maxima, units — then delete `Drugs.kt`. | **High — the core** |
| 3 | Card UI — slider, interval picker, basis line, source link, guards. | Medium |
| 4 | Remote dataset + Settings version display. | Medium |
| 5 | CI workflow + clinical lint gate. | Low |
| 6 | Data corrections from §9, each citing its source. | **High — clinical** |

PR 2 and PR 6 are the ones to review hardest. Everything else is plumbing.

---

## 12. Verification commands

```bash
# current state
cd ~/github/kiddo-doses-live
git status --porcelain          # must be clean before starting
sha256sum shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/data/Drugs.kt
# expect a314c8ec98ebcee52b2de2d4a69f6765018d700a5b25027320f4c1b4df04d3a0

# after Phase 1
python3 tools/validate_drugs.py
./gradlew :shared:testDebugUnitTest

# after Phase 2
./gradlew :shared:testDebugUnitTest      # basis, maxima, unit conversion, interval invariance
grep -rn "allDrugs\|Drugs.kt" --include=*.kt shared/src   # should return nothing once deleted

# after Phase 5
python3 tools/validate_drugs.py          # must fail on a deliberately bad entry
```

---

## 13. What not to do

- Do not force the 8 `PER_DOSE` entries into `PER_DAY` to make the rule look uniform.
- Do not reintroduce midpoint averaging. The slider replaces it.
- Do not add age bands back to antibiotics.
- Do not let the interval picker offer an interval outside `allowedIntervals`.
- Do not let the slider exceed a per-dose ceiling.
- Do not ship a remote dataset that has not passed hash verification and schema validation.
- Do not change a dose without a source URL.
