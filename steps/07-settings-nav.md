# Step 7 — Settings screen + Nav3 wiring

**Goal:** Add the Settings screen and connect the two screens with Nav3 (`NavDisplay`). This
completes the navigation surface.

**Reads:** PLAN.md §7 (UI — SettingsScreen, `AppNavigation.kt`) + §3 (Project Structure) + §6
(SettingsViewModel from step 05).

## Steps
1. `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/navigation/AppNavigation.kt`:
   - sealed `AppRoute : NavKey { data object Main; data object Settings }`.
   - `NavDisplay` + `rememberNavBackStack(AppRoute.Main)`; route to `MainScreen` / `SettingsScreen`.
   - This replaces the placeholder `AppNavigation()` stubbed in `App.kt` (step 01).
2. `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/ui/settings/SettingsScreen.kt`:
   - theme segmented control (system / light / dark) bound to `SettingsViewModel.themeMode`.
   - notifications toggle bound to `SettingsViewModel.notificationsEnabled`.
   - About: v1.0.0 + "Reverse-engineered from Pediatric Dose Calculator by Ehab Ahmed".
   - Contact: Telegram / Facebook / Instagram.
   - Open Source Licenses + disclaimer.
3. Bind `App.kt`: call `KiddoDoseTheme { AppNavigation() }` now that both exist.

## Verification
- `./gradlew :shared:compileKotlinJvm` + `:androidApp:assembleDebug` succeed.
- Manual (Android): gear → Settings opens; theme toggle changes the surface; back returns to Main
  (see step 08 for full QA).
- `git status` shows new `navigation/AppNavigation.kt` + `ui/settings/SettingsScreen.kt`, and
  `App.kt` edited.
