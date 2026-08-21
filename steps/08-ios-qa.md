# Step 8 — iOS parity pass + manual QA

**Goal:** Confirm the iOS target still builds against the shared module and run the full test plan +
manual Android QA. This is the release gate for v1.

**Reads:** PLAN.md §8 (iOS / Android Wiring) + §9 (Test Plan) + §1 (Overview — v1 scope).

## Steps
1. iOS parity:
   - `./gradlew :shared:compileKotlinIosSimulatorArm64` succeeds (shared compiles for iOS).
   - Confirm `iosApp` (Shared framework) still builds once `shared` compiles; no change expected
     beyond relying on `:shared` (per §8). Build via Xcode or `./gradlew :iosApp:build` if configured.
2. Run the test plan (§9):
   - `./gradlew :shared:testAndroidHostTest`
   - `./gradlew :shared:iosSimulatorArm64Test` (if host toolchain available)
   - `./gradlew :androidApp:assembleDebug`
3. Manual Android QA (on device/emulator):
   - Live recalculation: move weight slider / toggle age → every card updates.
   - Search + filter: typing narrows list; FilterChips All/Antibiotics/Syrups/Injections work.
   - Favorite persists across app restart (killed + reopened).
   - Theme toggle (system/light/dark) applies immediately.
   - Gear → Settings → back navigation works.

## Verification
- All three gradle commands above exit 0.
- iOS shared compile succeeds; `iosApp` builds.
- Manual QA checklist fully passes.
- `git status` clean of unintended changes — this step should add no source (only verification).
- v1 excludes auth / FCM / History / splash (§1, §11): confirm none were reintroduced.
