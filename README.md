# Kiddo Doses

A **Kotlin Multiplatform** pediatric dose reference app for Android & iOS.

Dose dataset compiled from standard pediatric references (WHO Model Formulary for Children,
WHO Pocket Book of Hospital Care for Children, FDA labeling). Every drug card links its
source.

## Features

- **~60 drugs** across 3 categories: Antibiotics, Syrups, Injections
- **Live dose calculation** — enter weight once, see all doses instantly
- **Weight-based** dosing support
- **Search & Filter** — find drugs fast
- **Favorites** — pin frequently used drugs to top
- **Dark/Light** theme
- **Expandable drug cards** — tap for details, notes, and administration instructions
- **Push notifications** — app updates and alerts

## Tech Stack

| Layer | Choice |
|-------|--------|
| UI | Compose Multiplatform |
| Navigation | Nav3 |
| DI | Koin |
| State | StateFlow + MutableStateFlow |
| Persistence | DataStore |
| Notifications | KMPNotifier |

## Project Structure

```
shared/src/commonMain/
├── composeResources/files/drugs.json  ← bundled dataset (offline fallback)
├── kotlin/com/gibrsoz/kiddodose/
│   ├── data/
│   │   ├── model/DrugJson.kt      ← dataset DTOs
│   │   ├── DrugRepository.kt      ← bundled → cached → remote
│   │   ├── DoseCalculator.kt      ← pure dose calculation functions
│   │   └── RemoteUpdate.kt        ← dataset update manifest fetch + verify
│   ├── ui/
│   │   ├── theme/                 ← Material 3 colors
│   │   ├── main/                  ← MainScreen, DrugCard, WeightInput, etc.
│   │   ├── settings/              ← SettingsScreen
│   │   └── components/            ← Shared composables
│   ├── viewmodel/                 ← Multi-ViewModel architecture
│   ├── navigation/                ← Nav3 setup
│   └── di/                        ← Koin modules
```

## Screens

| Screen | Route | Content |
|--------|-------|---------|
| **MainScreen** | `/` | Weight input, search, filter chips, drug list |
| **SettingsScreen** | `/settings` | Theme, notifications, about, contact |

## Data sources

Dosing values are compiled from standard pediatric references (WHO Model Formulary for
Children, WHO Pocket Book of Hospital Care for Children, FDA labeling). Each entry in
`shared/src/commonMain/composeResources/files/drugs.json` carries a `source` with an
`https://` URL — tap the source line on any drug card to open it. Validate with
`python3 tools/validate_drugs.py`.

---

*Not for clinical use. Always verify with a qualified healthcare professional.*
