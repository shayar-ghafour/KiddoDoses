# Kiddo Doses

A **Kotlin Multiplatform** pediatric dose calculator app for Android & iOS.

Built from reverse-engineered data from the Pediatric Dose Calculator APK by Ehab Ahmed.

## Features

- **~60 drugs** across 3 categories: Antibiotics, Syrups, Injections
- **Live dose calculation** — enter weight once, see all doses instantly
- **Weight + Age-based** dosing support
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
com.kiddodoses/
├── data/
│   ├── Drugs.kt          ← All ~60 drugs (hardcoded)
│   ├── Calculator.kt     ← Dose calculation engine
│   └── models/           ← Drug, DoseResult, DrugSection, etc.
├── ui/
│   ├── theme/            ← Material 3 colors
│   ├── main/             ← MainScreen, DrugCard, WeightInput, etc.
│   ├── settings/         ← SettingsScreen
│   └── components/       ← Shared composables
├── viewmodel/            ← Multi-ViewModel architecture
├── navigation/           ← Nav3 setup
└── di/                   ← Koin modules
```

## Screens

| Screen | Route | Content |
|--------|-------|---------|
| **MainScreen** | `/` | Weight input, search, filter chips, drug list |
| **SettingsScreen** | `/settings` | Theme, notifications, about, contact |

## Store submission

Everything needed to publish to the App Store and Google Play lives in [`store/`](store/):
listing copy within every character limit, compliance answers, legal pages, 15 screenshots and
the icon/feature graphic. Start at [`store/README.md`](store/README.md).

## Origin

Reverse-engineered from `appinventor.ai_Ehab_think.ehab15` (Pediatric Dose Calculator v1.0.5 by Ehab Ahmed).

---

*Not for clinical use. Always verify with a qualified healthcare professional.*