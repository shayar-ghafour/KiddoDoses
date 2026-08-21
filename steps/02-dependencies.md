# Step 2 — Add dependencies

**Goal:** Add Koin, Nav3, DataStore MP, kotlinx-serialization, and material-icons-extended to the
version catalog and the shared module, then confirm Gradle syncs. No code uses them yet.

**Reads:** PLAN.md §4 (Dependencies to Add) + §2 (Tech Stack — known-good versions).

## Versions available today (from `gradle/libs.versions.toml`)
Kotlin `2.4.10`, Compose Multiplatform `1.11.1`, AGP `9.0.1`, material3 `1.11.0-alpha07`,
androidx-lifecycle `2.11.0-beta01`. Use Koin `4.x`. If a specific Koin/Nav3 version causes a
Kotlin 2.4.10 resolution conflict, pick the latest compatible release and note it (see §11 fallback
for DataStore).

## Steps
1. In `gradle/libs.versions.toml` `[versions]`, add pins if you want them explicit
   (e.g. `koin`, `navigation3`, `datastore`, `kotlinxSerialization`).
2. In `gradle/libs.versions.toml` `[libraries]`, add:
   - `io.insert-koin:koin-core` (commonMain) — KMP core
   - `io.insert-koin:koin-compose` (commonMain) — `KoinContext` / `koinInject`
   - `io.insert-koin:koin-compose-viewmodel` (commonMain) — `koinViewModel()`
   - `org.jetbrains.androidx.navigation3:navigation3-runtime` + `navigation3-ui`
   - `androidx.datastore:datastore-preferences-core` (+ `okio` for the iOS file system, used in step 04)
   - `org.jetbrains.kotlinx:kotlinx-serialization-core` + `-json`
   - `org.jetbrains.compose.material:material-icons-extended`
3. Wire them into `shared/build.gradle.kts` inside `commonMain.dependencies { … }`
   (currently holds compose + lifecycle — see `shared/build.gradle.kts:47`). Add
   `implementation(libs.koin.core)` etc. matching the catalog keys you created.
4. Confirm sync with no resolution errors.

## Verification
- Gradle sync succeeds (Android Studio) or `./gradlew :shared:dependencies --configuration commonMainCompileClasspath` runs clean.
- `./gradlew :shared:compileKotlinJvm` still succeeds (no code uses the new libs yet, so it must stay green).
- `git status` shows only `gradle/libs.versions.toml` and `shared/build.gradle.kts` edited.
