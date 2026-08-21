# Step 1 — Scaffold & entry point

**Goal:** Get a clean, building baseline with the template boilerplate removed and the real
`App.kt` entry point in place. No features yet — just a project that syncs and compiles.

**Reads:** PLAN.md §1 (Overview), §3 (Project Structure — `App.kt` role), §11 (Assumptions).

## Steps
1. Confirm the freshly generated template still syncs and builds before touching anything:
   - Open in Android Studio / run `./gradlew :shared:compileKotlinJvm` and `:androidApp:assembleDebug`.
   - If it does not sync out of the box, stop and resolve the template issue first — do not
     carry a broken baseline into later steps.
2. Delete the template boilerplate under
   `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/`:
   - `Greeting.kt`
   - `GreetingUtil.kt`
   - `Platform.kt`
3. Replace `App.kt` (same path) with the real app entry point. Per §3 it is the composition root:
   - `KoinContext` (Koin initialized — concrete wiring added in step 04).
   - `KiddoDoseTheme` (defined in step 05; for now keep a minimal placeholder theme so it compiles,
     or stub the call until step 05).
   - `AppNavigation()` (defined in step 07 — stub with a single `MainScreen` placeholder for now,
     or leave a TODO and just render an empty `Surface`).
   - Keep `App.kt` top-level `@Composable fun App()` as the thing `androidApp`/`iosApp` call.

## Verification
- `./gradlew :shared:compileKotlinJvm` succeeds (no unresolved `Greeting`/`Platform` references).
- `./gradlew :androidApp:assembleDebug` succeeds.
- `git status` shows `Greeting.kt`, `GreetingUtil.kt`, `Platform.kt` removed and `App.kt` edited;
  nothing under `docs/` or `androidApp`/`iosApp` changed.

> Note: a few symbols referenced by `App.kt` (`KiddoDoseTheme`, `AppNavigation`, Koin modules)
> do not exist until steps 04–07. Either stub them locally now or keep the body minimal so the
> baseline stays green — fill them in when their steps land.
