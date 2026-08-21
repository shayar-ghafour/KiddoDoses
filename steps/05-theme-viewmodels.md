# Step 5 — Theme + three ViewModels

**Goal:** Add the Material 3 theme and the three state-holding ViewModels, registered in Koin.
Calculation stays a pure function (no `CalculatorViewModel`).

**Reads:** PLAN.md §6 (Architecture) + §7 (UI — theme `color/Theme/Type.kt`) + §3 (Project Structure)
+ §5 (defaults) + §12 (surfaces, referenced from §7).

## Steps
1. Theme — under `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/ui/theme/`:
   - `Color.kt` — teal `#009688` / `#80CBC4` primary, amber `#FFC107` / `#FFD54F` accent; light/dark
     surface tokens.
   - `Type.kt` — typography (per §12).
   - `Theme.kt` — `KiddoDoseTheme(themeMode, darkTheme, content)` reading stored `themeMode`
     (`"system"|"light"|"dark"`); this is what `App.kt` calls (stubbed in step 01).
2. `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/viewmodel/WeightViewModel.kt`:
   - state: weight, age toggle (`useAgeBased`), ageMonths, quick-weights.
   - persists via `AppPrefs`; methods `setWeight`, `adjust(delta)`, `setQuickWeight`,
     `toggleAgeBased`, `setAge`.
3. `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/viewmodel/DrugListViewModel.kt`:
   - state: `search`, `categoryFilter`, `favorites`.
   - computes `sections: List<DrugSection>` via `Calculator.calculate` per drug with current
     weight/age (observes `WeightViewModel` or takes weight/age as inputs).
   - sort = favorites first → category order (Antibiotic→Syrup→Injection) → alphabetical.
   - `toggleFavorite(id)` (persists).
4. `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/viewmodel/SettingsViewModel.kt`:
   - state: `themeMode`, `notificationsEnabled`; persists both.
5. Register all three with the Koin module from step 04 (`di/AppModule.kt`).

## Verification
- `./gradlew :shared:compileKotlinJvm` + `:shared:compileKotlinIosSimulatorArm64` succeed.
- `:shared:testAndroidHostTest` still green (no behavior change to `Calculator`).
- `git status` shows new `ui/theme/*` and `viewmodel/*`, and `di/AppModule.kt` edited.
