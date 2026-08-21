# Step 3 — Data layer (models, drugs, calculator)

**Goal:** Port the hardcoded drug knowledge and add the pure dose calculator, with green unit tests.
This is the offline brain of the app — no UI, no DI yet.

**Reads:** PLAN.md §5 (Data Layer) + §3 (Project Structure) + §9 (Test Plan — `CalculatorTest`, `ModelsTest`, `DrugListSortingTest`).

## Steps
1. Port `docs/Models.kt` → `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/data/models/Models.kt`
   (package `com.gibrsoz.kiddodose.data.models`):
   - Drop the unused `kotlinx.serialization.Serializable` import.
   - Keep all enums/classes and helpers (`matchesQuery`, `mgPerMl`, `display`) **verbatim**.
2. Port `docs/Drugs.kt` → `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/data/Drugs.kt`
   (package `com.gibrsoz.kiddodose.data`; import `com.gibrsoz.kiddodose.data.models.*`):
   - Keep all 65 entries (18 antibiotics, 26 injections, 21 syrups) unchanged.
3. Add `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/data/Calculator.kt` — pure function
   `calculate(drug, weightKg, ageMonths)` returning `DoseResult`:
   - **Age priority:** `ageMonths != null` and an `ageDoses` band matches `minMonths..maxMonths`
     → `volumeMl = band.doseMl`, `totalMg = band.doseMl * mgPerMl`, label `"Age: ${band.label}"`.
   - **Else weight:** `maxMgPerKg != null` → midpoint average × weight, else `minMgPerKg × weight`;
     cap at `maxDoseMg` (set `maxDoseApplied`); `volumeMl = finalMg / mgPerMl`.
   - **Guard:** empty/zero-volume concentration or missing inputs → `DoseResult.EMPTY`;
     `mgPerMl` only when `volume > 0`.
4. Add tests under `shared/src/commonTest/kotlin/com/gibrsoz/kiddodose/`:
   - `CalculatorTest` — single-value weight, range midpoint, max-dose cap (`maxDoseApplied=true`),
     age priority (band `doseMl` returned directly), missing weight+age → `EMPTY`,
     zero/empty concentration → safe `EMPTY`.
   - `ModelsTest` — `matchesQuery` on generic / brand / id.
   - `DrugListSortingTest` — favorites-first, category order, alphabetical, filter correctness.

## Verification
- `./gradlew :shared:testAndroidHostTest` — all green (Calculator / Models / DrugListSorting).
- (optional, if a host iOS toolchain is available) `:shared:iosSimulatorArm64Test` green.
- `git status` shows only new files under `shared/src/commonMain/.../data/` and
  `shared/src/commonTest/.../`.
