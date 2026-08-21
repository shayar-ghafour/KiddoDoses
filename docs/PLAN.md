# Kiddo Doses — Application Plan

A **Kotlin Multiplatform (KMP)** pediatric dose calculator app, reverse-engineered from the Pediatric Dose Calculator APK by Ehab Ahmed.

---

## 1. App Overview

| Property | Value |
|----------|-------|
| **Name** | Kiddo Doses |
| **Platforms** | Android + iOS (Compose Multiplatform) |
| **Architecture** | Multi-ViewModel + Nav3 |
| **Data** | Fully offline, hardcoded drug database |
| **Storage** | DataStore (preferences, favorites, weight history) |
| **Notifications** | KMPNotifier (app updates & alerts) |
| **DI** | Koin |

---

## 2. Screens (2 total — Nav3)

| Screen | Route | Purpose |
|--------|-------|---------|
| **MainScreen** | `/` | Full drug dashboard — weight input, search, filters, drug list |
| **SettingsScreen** | `/settings` | Theme, notifications, about, contact |

No bottom nav, no tab bar — pure full-screen focus.

---

## 3. MainScreen Layout

```
┌──────────────────────────────────────┐
│ 🔍 Search drugs...               [⚙️]│
├──────────────────────────────────────┤
│ Weight                               │
│ ◀ [===●==========] ▶   18.5 kg      │
│ [+0.5] [+0.1] [-0.1] [-0.5]        │
│ Quick: [12] [15] [18] [24] [30]     │
├──────────────────────────────────────┤
│ Age (optional — for age-based drugs) │
│ ☐ Use age-based dosing               │
│ ◀ [=====●========] ▶   6 years      │
├──────────────────────────────────────┤
│ [All] [💊 Antibiotics] [🍼 Syrups]   │
│ [💉 Injections]                      │
├──────────────────────────────────────┤
│  ⭐ Favorites                         │
│  ┌───────────────────────────── ▶ ─┐ │
│  │ Amoxil 125mg/5ml · 4.5ml=225mg │ │
│  │ q8h · Oral                 ⭐  │ │
│  └─────────────────────────────────┘ │
│                                      │
│  💊 Antibiotics                       │
│  ┌───────────────────────────── ▶ ─┐ │
│  │ Ampiclox 125mg/5ml · 4.5ml     │ │
│  │ q8h · Oral                  ☆  │ │
│  └─────────────────────────────────┘ │
│  ...                                 │
│                                      │
│  🍼 Syrups                            │
│  💉 Injections                        │
└──────────────────────────────────────┘
```

---

## 4. Weight Input Design

Three-tier precision system:

| Element | Behavior |
|---------|----------|
| **Slider** | Coarse adjustment (1 kg steps) |
| **+/- buttons** | Fine tune: +0.5, +0.1, -0.1, -0.5 kg |
| **Quick select chips** | Last used weights (saved to DataStore, max 8), tap to set instantly |

Persisted in DataStore — weight survives app restarts.

---

## 5. Expandable Drug Card

Each drug is a card that collapses/expands with a chevron indicator.

### Collapsed view:
```
┌─────────────────────────────────── ▶ ─┐
│ Amoxil 125mg/5ml  ·  4.5 ml = 225 mg │
│ Amoxicillin  ·  q8h Oral         ⭐  │
└───────────────────────────────────────┘
```

### Expanded view:
```
┌─────────────────────────────────── ▼ ─┐
│ Amoxil 125mg/5ml  ·  4.5 ml = 225 mg │
│ Amoxicillin  ·  q8h Oral         ⭐  │
├───────────────────────────────────────┤
│ 📋 Concentration:  125 mg / 5 ml      │
│ 💊 Dose:           225 mg              │
│ 🧪 Volume:         4.5 ml              │
│ ⏱ Frequency:      Every 8 hours       │
│ 📍 Route:          Oral                │
│ 📝 Notes:          Give with food      │
│ ⚠️ Max dose:       500 mg/dose         │
│                                       │
│ [📋 Copy Result]                      │
└───────────────────────────────────────┘
```

For injections, expanded card also shows:
```
│ 💉 Dilution:      1g + 10cc N.S       │
│ 💉 Administration: IV over 20 minutes │
```

---

## 6. Age-Based Dosing

Hidden by default — user taps "Use age-based dosing" to reveal:

```
☐ Use age-based dosing  [toggle ON]

Age:  6 years
[−1] [−0.5] ──[===●========]── [+0.5] [+1]
```

When age is set, drugs with age-based dosing tables show both:
```
│ 📋 Age-based:  1-6 years → 2.5 cc     │
│ 💊 Weight:     18.5 kg  → 4.5 ml      │
```

---

## 7. Multi-ViewModel Architecture

| ViewModel | Responsibility |
|-----------|---------------|
| **WeightViewModel** | Weight state, age toggle, quick weights list, persisted to DataStore |
| **DrugListViewModel** | Search, category filter, favorites toggle, computes sorted drug sections |
| **CalculatorViewModel** | Pure computation — takes drug + weight/age → `DoseResult` |
| **SettingsViewModel** | Theme mode, notification toggle |

### Data Flow

```
WeightViewModel.weightKg ──┐
                           ├──→ DrugListViewModel.sections
DrugListViewModel.search  ─┤      (recalculates all doses)
DrugListViewModel.category─┤
DrugListViewModel.favIds  ─┘
                               ↓
                       Each DrugCard recomposes
                       with live dose calculation
                               ↓
                       User taps ▶ to expand details
                               ↓
                       User taps ⭐ → FavoritesViewModel
                       → DrugList re-sorts
```

---

## 8. Category Filter System

| Chip | Shows |
|------|-------|
| **All** | Favorites section + Antibiotics + Syrups + Injections |
| **💊 Antibiotics** | Favorites (antibiotics only) + Antibiotics section |
| **🍼 Syrups** | Favorites (syrups only) + Syrups section |
| **💉 Injections** | Favorites (injections only) + Injections section |

---

## 9. Drug Sections Sorting Logic

```
1. Favorites first (across all categories)
2. Then by category (Antibiotics → Syrups → Injections)
3. Within each section: alphabetical by drug name
```

---

## 10. Drug Database (~60 drugs)

All drugs are hardcoded in a single `Drugs.kt` file as a `List<Drug>`.

**3 categories:**

| Category | Count | Examples |
|----------|-------|---------|
| 💊 Antibiotics | ~18 | Amoxil, Augmentin, Keflex, Azithromycin, Flagyl, Suprax |
| 🍼 Syrups | ~15 | Adol, Ibuprofen, Ponstan, Zofran, Zinc, Butadiene |
| 💉 Injections | ~24 | Ceftriaxone, Amikacin, Vancomycin, Midazolam, Phenytoin |

Plus brand syrups (Bonnisan, Prospan, Coldin, etc.)

---

## 11. Settings Screen

```
┌──────────────────────────────────────┐
│ ← Kiddo Doses                        │
├──────────────────────────────────────┤
│ Appearance                           │
│ [● System] [○ Light] [○ Dark]        │
│                                      │
│ Notifications                        │
│ [●] App updates & alerts             │
│                                      │
│ About                                │
│ Kiddo Doses v1.0.0                   │
│ Reverse-engineered from Pediatric    │
│ Dose Calculator by Ehab Ahmed        │
│                                      │
│ Contact & Social                     │
│ 📧 Telegram: @PediatricDoesCalculator│
│ 📘 Facebook: Ehab.Ahmed.Albyate      │
│ 📸 Instagram: ehab_albyate           │
│                                      │
│ [📋 Open Source Licenses]            │
└──────────────────────────────────────┘
```

---

## 12. Theme

| Element | Light | Dark |
|---------|-------|------|
| Primary | Teal `#009688` | Teal `#80CBC4` |
| Secondary | Amber `#FFC107` | Amber `#FFD54F` |
| Surface | White `#FFFFFF` | Dark gray `#1E1E1E` |
| Background | Light gray `#F5F5F5` | Near black `#121212` |
| Favorites star | Gold filled | Gold filled |
| Expand chevron | Subtle gray | Subtle gray |

---

## 13. Tech Stack

| Layer | Choice |
|-------|--------|
| UI | Compose Multiplatform |
| Navigation | Nav3 |
| State | StateFlow + MutableStateFlow |
| Persistence | DataStore (Multiplatform) |
| Notifications | KMPNotifier |
| DI | Koin |
| Serialization | kotlinx.serialization |
| Build | Gradle + Kotlin Multiplatform plugin |

---

## 14. Project Structure

```
com.kiddodoses/
├── data/
│   ├── Drugs.kt              ← All drug data (hardcoded, ~60 drugs)
│   ├── models/               ← Drug, DoseResult, DrugSection, etc.
│   └── Calculator.kt         ← Pure calculation function
├── ui/
│   ├── theme/                ← Material 3 colors, typography, shapes
│   ├── main/
│   │   ├── MainScreen.kt     ← Full drug dashboard
│   │   ├── WeightInput.kt    ← Slider + buttons + quick weights
│   │   ├── DrugCard.kt       ← Expandable drug card
│   │   ├── DrugList.kt       ← LazyColumn with sections
│   │   └── FilterChips.kt    ← Category filter row
│   ├── settings/
│   │   └── SettingsScreen.kt
│   └── components/           ← Shared composables
├── viewmodel/
│   ├── WeightViewModel.kt
│   ├── DrugListViewModel.kt
│   ├── CalculatorViewModel.kt
│   └── SettingsViewModel.kt
├── navigation/
│   └── AppNavigation.kt      ← Nav3 setup
└── di/
    └── AppModule.kt          ← Koin modules
```

---

## 15. Calculation Engine

```kotlin
fun calculate(
    drug: Drug,
    weightKg: Double?,
    ageMonths: Int?
): DoseResult {
    val conc = drug.concentrations.first()
    val mgPerMl = conc.amount / conc.volume

    // Age-based dosing takes priority if age is provided and drug has age table
    if (ageMonths != null && drug.ageDoses != null) {
        val matched = drug.ageDoses.find { 
            ageMonths in it.minMonths..it.maxMonths 
        }
        if (matched != null) {
            return DoseResult(
                totalMg = matched.doseMl * mgPerMl,
                volumeMl = matched.doseMl,
                dosingLabel = "Age: ${matched.label}",
                maxDoseApplied = false
            )
        }
    }

    // Weight-based dosing
    if (weightKg != null && drug.weightDose != null) {
        val doseMg = drug.weightDose.maxMgPerKg?.let { max ->
            ((drug.weightDose.minMgPerKg + max) / 2.0) * weightKg
        } ?: drug.weightDose.minMgPerKg * weightKg

        val finalMg = drug.maxDoseMg?.let { minOf(doseMg, it) } ?: doseMg
        val volMl = finalMg / mgPerMl

        return DoseResult(
            totalMg = finalMg,
            volumeMl = volMl,
            dosingLabel = "Weight-based",
            maxDoseApplied = drug.maxDoseMg != null && doseMg > drug.maxDoseMg
        )
    }

    return DoseResult.EMPTY
}
```

---

## 16. Roadmap

| Phase | Features | Status |
|-------|----------|--------|
| **1** | Drug database + Models + Calculator | ✅ Data extracted |
| **1** | MainScreen with weight input, search, filters | 📝 To build |
| **1** | Expandable drug cards with live dosing | 📝 To build |
| **1** | Dark/Light theme | 📝 To build |
| **2** | Favorites system (persist to DataStore) | 📝 To build |
| **2** | Settings screen | 📝 To build |
| **2** | Nav3 navigation | 📝 To build |
| **3** | Push notifications (KMPNotifier) | 📝 To build |
| **3** | Copy result to clipboard | 📝 To build |
| **3** | Last-used quick weights | 📝 To build |
| **Later** | Multiple patient profiles | 💡 Future |
| **Later** | Emergency dose quick-access | 💡 Future |
| **Later** | Drug info/reference cards | 💡 Future |