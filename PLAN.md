# Kiddo Doses — Build Plan (KMP + Compose Multiplatform)

## 1. Overview
Build the offline Kiddo Doses pediatric dose calculator into the existing KMP project at `/Users/shayar.ghafour/AndroidStudioProjects/KiddoDose` (package `com.gibrsoz.kiddodose`). It is fully offline: a hardcoded 65-drug database, live weight/age-based dose calculation, favorites, quick weights, and theming — all persisted locally. Two screens (Main dashboard + Settings) wired with Nav3, Koin for DI, DataStore for preferences. No backend, auth, FCM, or History in v1. The `docs/` folder is already vendored in the project as the spec archive.

## 2. Tech Stack & Versions (known-good baseline)
- Kotlin `2.4.10`, Compose Multiplatform `1.11.1`, AGP `9.0.1`
- `minSdk 24`, `compileSdk/targetSdk 36`, `material3 1.11.0-alpha07`, `androidx-lifecycle 2.11.0-beta01`, `androidx-activity 1.13.0`
- Add: Koin `4.x`, Nav3 (`navigation3-runtime` + `navigation3-ui`), DataStore MP (`datastore-preferences-core` + okio), `kotlinx-serialization`, `material-icons-extended`

## 3. Project Structure (target)
```
shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/
├── App.kt                      # KoinContext + Theme + AppNavigation
├── data/
│   ├── models/Models.kt        # ported from docs/Models.kt
│   ├── Drugs.kt                # ported from docs/Drugs.kt (65 drugs)
│   ├── Calculator.kt           # pure calculate(drug, weightKg, ageMonths)
│   └── store/AppPrefs.kt       # expect/actual DataStore
├── viewmodel/
│   ├── WeightViewModel.kt
│   ├── DrugListViewModel.kt
│   └── SettingsViewModel.kt
├── ui/
│   ├── theme/{Color,Theme,Type}.kt
│   ├── main/{MainScreen,WeightInput,DrugCard,DrugList,FilterChips}.kt
│   ├── settings/SettingsScreen.kt
│   └── components/            # StarButton, SectionHeader, etc.
├── navigation/AppNavigation.kt # Nav3 NavDisplay
└── di/AppModule.kt             # Koin module
iosApp/ and androidApp/ stay as generated (wired to Shared framework).
```

## 4. Dependencies to Add (`gradle/libs.versions.toml`)
- `io.insert-koin:koin-core`, `koin-compose`, `koin-compose-viewmodel` (commonMain)
- `org.jetbrains.androidx.navigation3:navigation3-runtime` + `navigation3-ui`
- `androidx.datastore:datastore-preferences-core` (+ okio for iOS file system)
- `org.jetbrains.kotlinx:kotlinx-serialization-core` + `-json`
- `org.jetbrains.compose.material:material-icons-extended`
- Wire all into `shared/build.gradle.kts` `commonMain.dependencies`. No new Gradle plugins.

## 5. Data Layer
- Port `docs/Models.kt` → `data/models/Models.kt` (package `com.gibrsoz.kiddodose.data.models`); drop the unused `kotlinx.serialization.Serializable` import. Keep all enums/classes and helpers (`matchesQuery`, `mgPerMl`, `display`) verbatim.
- Port `docs/Drugs.kt` → `data/Drugs.kt` (package `com.gibrsoz.kiddodose.data`, import `com.gibrsoz.kiddodose.data.models.*`); keep all 65 entries (18 antibiotics, 26 injections, 21 syrups) unchanged.
- `Calculator.kt` (pure function):
   - Age priority: `ageMonths != null` and an `ageDoses` band matches `minMonths..maxMonths` → `volumeMl = band.doseMl`, `totalMg = band.doseMl * mgPerMl`, label `"Age: ${band.label}"`.
   - Else weight: `maxMgPerKg != null` → midpoint average × weight, else `minMgPerKg × weight`; cap at `maxDoseMg` (set `maxDoseApplied`); `volumeMl = finalMg / mgPerMl`.
   - Guard: empty/zero-volume concentration or missing inputs → `DoseResult.EMPTY`; `mgPerMl` only when `volume > 0`.
- `AppPrefs.kt`: `expect fun createDataStore()` + Android/iOS `actual`s (`okioFileSystem` + `producePath`); keys `weightKg: Float(10.0)`, `useAgeBased: Boolean(false)`, `ageMonths: Int(72)`, `themeMode: String("system")`, `favorites: Set<String>` (JSON), `quickWeights: List<Float>` (JSON, max 8), `notificationsEnabled: Boolean(true)`.

## 6. Architecture (ViewModels + Koin)
- `WeightViewModel`: weight, age toggle, ageMonths, quick-weights; persists; `setWeight`, `adjust(delta)`, `setQuickWeight`, `toggleAgeBased`, `setAge`.
- `DrugListViewModel`: `search`, `categoryFilter`, `favorites`; computes `sections: List<DrugSection>` via `Calculator.calculate` per drug with current weight/age; sort = favorites first → category order (Antibiotic→Syrup→Injection) → alphabetical; `toggleFavorite(id)`.
- `SettingsViewModel`: `themeMode`, `notificationsEnabled`; persists.
- No `CalculatorViewModel` — calculation is the stateless pure function above.

## 7. UI
- Theme: Material 3, teal `#009688`/`#80CBC4` primary, amber `#FFC107`/`#FFD54F` accent, surfaces per PLAN §12; light/dark/system via stored `themeMode`.
- `MainScreen`: search + gear→Settings; `WeightInput` slider 1–50kg + ±0.5/±0.1 buttons + quick chips; optional `AgeInput` behind toggle; `FilterChips` All/Antibiotics/Syrups/Injections; `DrugList` LazyColumn of sectioned `DrugCard`s.
- `DrugCard`: collapsed (name · `vol=mg`, generic · frequency/route · star); expanded (concentration, dose, volume, frequency, route, notes, max dose, dilution if injection, Copy Result via `LocalClipboardManager`).
- `SettingsScreen`: theme segmented control, notifications toggle, About (v1.0.0 + "Reverse-engineered from Pediatric Dose Calculator by Ehab Ahmed"), Contact (Telegram/Facebook/Instagram), Open Source Licenses, disclaimer.
- `AppNavigation.kt`: Nav3 `NavDisplay` + `rememberNavBackStack` over sealed `AppRoute: NavKey { Main; Settings }`.

## 8. iOS / Android Wiring
- `androidApp` (`MainActivity`, `AndroidManifest.xml`, label `KiddoDose`) and `iosApp` (Shared framework) are correct as generated; no change beyond relying on `:shared`. Verify `iosApp` still builds once `shared` compiles.

## 9. Test Plan (`shared/src/commonTest`)
- `CalculatorTest`: single-value weight, range midpoint, max-dose cap (`maxDoseApplied=true`), age priority (band `doseMl` returned directly), missing weight+age → `EMPTY`, zero/empty concentration → safe `EMPTY`.
- `DrugListSortingTest`: favorites-first, category order, alphabetical, filter correctness.
- `ModelsTest`: `matchesQuery` on generic/brand/id.
- Commands: `./gradlew :androidApp:assembleDebug`, `:shared:testAndroidHostTest`, `:shared:iosSimulatorArm64Test`, `:shared:compileKotlinIosSimulatorArm64`. Manual Android QA: live recalculation, search/filter, favorite persists across restart, theme toggle, gear→Settings→back.

## 10. Implementation Order (step files)
> Detail for each step now lives in its own file under `steps/`, executed in order. This section is
> the index; §3–§9 remain the source of truth the steps cite.

1. [steps/01-scaffold.md](steps/01-scaffold.md) — Confirm template builds; drop boilerplate; replace `App.kt` entry point.
2. [steps/02-dependencies.md](steps/02-dependencies.md) — Add Koin / Nav3 / DataStore / serialization / icons to the catalog + shared; confirm sync.
3. [steps/03-data-layer.md](steps/03-data-layer.md) — Port models + drugs; add pure `Calculator`; green tests.
4. [steps/04-store-koin.md](steps/04-store-koin.md) — DataStore `expect/actual` + Koin module.
5. [steps/05-theme-viewmodels.md](steps/05-theme-viewmodels.md) — Theme + Weight / DrugList / Settings ViewModels.
6. [steps/06-main-screen.md](steps/06-main-screen.md) — MainScreen (weight, filters, list, cards) with live calc.
7. [steps/07-settings-nav.md](steps/07-settings-nav.md) — SettingsScreen + Nav3 wiring.
8. [steps/08-ios-qa.md](steps/08-ios-qa.md) — iOS parity pass + manual QA (release gate).

## 11. Assumptions
- Project at `AndroidStudioProjects/KiddoDose` (package `com.gibrsoz.kiddodose`) supersedes the earlier "kiddo-doses repo root" choice; plans/docs vendored in `docs/`.
- v1 excludes Supabase/auth/FCM/History/splash; notification toggle stored only (KMPNotifier deferred).
- DataStore MP is the committed store; `com.russhwolf:multiplatform-settings` is the drop-in fallback if its KMP dependency is incompatible with Kotlin 2.4.10 at build time.
- Defaults: weight 10.0 kg, age 6y (72mo), theme "system"; quick-weights chips fall back to `[12,15,18,24,30]` when empty.
- Coil3 not needed in v1 (emoji + Material icons only).