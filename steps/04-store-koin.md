# Step 4 — DataStore (expect/actual) + Koin module

**Goal:** Add the local persistence layer (`AppPrefs`) and wire it plus the calculator into Koin.
This is what makes weight, favorites, theme, etc. survive restarts.

**Reads:** PLAN.md §5 (`AppPrefs.kt` keys/defaults) + §6 (AppModule.kt) + §3 (Project Structure) +
§11 (DataStore MP as committed store; `multiplatform-settings` fallback).

## Steps
1. Add `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/data/store/AppPrefs.kt`:
   - `expect fun createDataStore(): DataStore<Preferences>`.
   - Keys and defaults (per §5):
     - `weightKg: Float` default `10.0`
     - `useAgeBased: Boolean` default `false`
     - `ageMonths: Int` default `72` (6y)
     - `themeMode: String` default `"system"`
     - `favorites: Set<String>` (stored as JSON)
     - `quickWeights: List<Float>` (stored as JSON, max 8)
     - `notificationsEnabled: Boolean` default `true`
2. Add the `actual`s:
   - `shared/src/androidMain/.../data/store/AppPrefs.actual.kt` — Android `createDataStore()`
     using `androidx.datastore.core.handlers` + `context.createDataStore`/file path.
   - `shared/src/iosMain/.../data/store/AppPrefs.actual.kt` — iOS using `okioFileSystem` +
     `producePath` (okio dependency from step 02).
3. Add `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/di/AppModule.kt` — Koin module:
   - `createDataStore()` (or `AppPrefs`) as a single source.
   - `Calculator` (stateless — provide a plain `single`/`factory` or inject the object directly).
   - ViewModels are added in step 05 as their files land; leave the module ready to receive them.

> If `datastore-preferences-core` is incompatible with Kotlin 2.4.10 at build time, fall back to
> `com.russhwolf:multiplatform-settings` (see §11) — same keys/defaults, different wrapper.

## Verification
- `./gradlew :shared:compileKotlinJvm` and `:shared:compileKotlinIosSimulatorArm64` both succeed
  (expect/actual resolved on every target).
- `./gradlew :androidApp:assembleDebug` succeeds.
- `git status` shows new `data/store/` + `di/AppModule.kt`, plus the androidMain/iosMain actuals.
