# Step 6 — Main screen (weight, filters, list, cards)

**Goal:** Build the primary dashboard with live, weight/age-driven dose calculation. This is the
screen most users see on launch.

**Reads:** PLAN.md §7 (UI — MainScreen, WeightInput, DrugCard, DrugList, FilterChips) + §3 (Project
Structure) + §5 (calculator behavior) + §6 (ViewModels from step 05).

## Steps
1. `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/ui/main/WeightInput.kt`:
   - slider 1–50 kg + `±0.5` / `±0.1` adjust buttons + quick-weight chips
     (chips fall back to `[12,15,18,24,30]` when `quickWeights` is empty — see §11).
   - optional `AgeInput` behind the `useAgeBased` toggle.
2. `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/ui/main/FilterChips.kt`:
   - All / Antibiotics / Syrups / Injections.
3. `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/ui/components/`:
   - `StarButton` (favorite toggle), `SectionHeader`, and any small shared composables used by cards.
4. `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/ui/main/DrugCard.kt`:
   - collapsed: name · `vol=mg` · generic · frequency/route · star.
   - expanded: concentration, dose, volume, frequency, route, notes, max dose, dilution (if
     injection), Copy Result via `LocalClipboardManager`.
5. `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/ui/main/DrugList.kt`:
   - `LazyColumn` of sectioned `DrugCard`s driven by `DrugListViewModel.sections` (live recompute
     when weight/age/search/filter/favorites change).
6. `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/ui/main/MainScreen.kt`:
   - search field + gear icon → Settings (navigation wired in step 07), composes the pieces above
     and binds to `WeightViewModel` + `DrugListViewModel`.

## Verification
- `./gradlew :shared:compileKotlinJvm` succeeds; `:androidApp:assembleDebug` succeeds.
- Manual (Android): changing weight slider / age toggle live-updates every card's dose; search and
  filter narrow the list; tapping star updates the card and persists (see step 08 for full QA).
- `git status` shows new `ui/main/*` and `ui/components/*`.
