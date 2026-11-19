# App Store Connect — every field, filled in

App: **KiddoDose** · Version **1.0.2** · Build **2** · Bundle ID `com.gibrsoz.kiddodose.KiddoDose`
Category: **Medical** (primary) · **Education** (secondary)
Price: **Free**, no in-app purchases, no ads

**Positioning: this is a dose *reference*, not a dose calculator.** The name, subtitle,
description and first sentence all lead with "reference". Nothing in the listing promises a
prescription, a recommendation or a decision. That choice is deliberate — see
`review-notes.md` for the guideline 1.4.2 reasoning.

Character limits are Apple's; the count after each field is what this copy actually uses.

---

## App Information (set once, shared across versions)

| Field | Limit | Copy | Count |
|---|---|---|---|
| **Name** | 30 | `KiddoDose: Pediatric Dosing` | 27 |
| **Subtitle** | 30 | `Dose reference for residents` | 28 |
| **Primary category** | — | Medical | — |
| **Secondary category** | — | Education | — |
| **Content rights** | — | Does not contain third-party content that requires rights | — |
| **Age rating** | — | **16+** (see `app-privacy-and-age-rating.md` for the exact questionnaire answers) | — |
| **SKU** | — | `KIDDODOSE-IOS-001` | — |
| **Copyright** | — | `© 2026 Shayar Ghafour` | — |

Why the subtitle changed from "Dose calculator for residents": the word "calculator" is the
single term that invites guideline 1.4.2. "Dose reference" says the same thing about the job
while describing the tool accurately. The keyword field still carries `calculator`, because
keywords are not public and short of dropping the term entirely there is no other way to be
found by people searching for it.

---

## Version Information (per release)

| Field | Limit | Copy | Count |
|---|---|---|---|
| **Promotional text** | 170 | `Now with a two-pane layout on iPad: weight and age on the left, every reference value on the right. Refreshed dark theme for night shifts.` | 138 |
| **Keywords** | 100 | `pediatric,paediatric,dose,reference,ward,resident,mg/kg,neonatal,dosage,ml,antibiotic,calculator` | 96 |
| **Support URL** | — | `https://shayar.dev/kiddodose/support` | — |
| **Marketing URL** | — | `https://shayar.dev/kiddodose` | — |
| **Privacy Policy URL** | — | `https://shayar.dev/kiddodose/privacy` | — |

**Keywords notes**
- No spaces after commas — every space is lost budget.
- Each term is > 2 characters (Apple rejects shorter ones).
- Nothing here repeats the app name or the company name.
- `reference` is third on purpose: it is the term that should match how the app is described.
- `calculator` stays at the end: it is the most-searched term in the category, keywords are not
  displayed anywhere, and removing it would cost discoverability without changing a single claim
  a reviewer can see.
- `paediatric` is included on purpose: it is the spelling used across the UK, Ireland,
  Australia, New Zealand, South Africa and much of Asia, and it is a different search term.
- `mg/kg` is the single most-used query in this niche.

---

## Description (4,000 max — this one is 2,457)

```
KiddoDose is a pediatric dose reference for doctors, residents and nurses on the ward — a
second reference at the bedside, not a prescription.

Set the child's weight and every drug entry is displayed in ml and mg for that weight, using the
concentration that is actually on the shelf. Read the value, then check it against your own
protocol. That is the whole job.

A REFERENCE, NOT A CALCULATOR
KiddoDose does not choose a drug, does not decide a dose for you, and does not write a
prescription. It shows the reference value recorded for the weight you entered, and flags the
maximum where one applies. The clinical decision — and the verification — stay with you.

WHAT'S INSIDE
• 64 pediatric drugs across antibiotics, syrups and injections
• Values shown for the entered weight, with maximum doses flagged where they apply
• Age-banded entries where the reference doses by age rather than weight
• Concentration-aware — 125mg/5ml and 250mg/5ml are separate entries
• Dilution notes on injectables
• Frequency, route and practical administration notes on every card
• Favourites pinned to the top of the list
• Search by brand or generic name, or filter by category
• Fully offline — no signal needed on the ward
• Light and dark themes, with a dark theme built for night shifts
• ml and mg side by side, plus one-tap copy for your notes

HOW IT IS USED
1. Set the child's weight — slider, quick-weight chips, or ±0.5 kg steps.
2. Scan the list. Every entry shows the volume and the milligram value for that weight.
3. Tap a card for concentration, max dose, dilution and administration notes.
4. Verify against your local protocol before prescribing.

WHO IT IS FOR
Pediatric residents, house officers, interns and ward nurses who check doses dozens of times per
shift and want a second reference at the bedside.

SAFETY
A reference is only useful if it is checked. KiddoDose is a quick-reference tool for qualified
healthcare professionals. It is not a medical device and does not diagnose, treat, cure or
prevent any medical condition. It does not replace your local protocol, formulary, BNFc or your
own clinical judgement.

Always verify the dose, the concentration and the maximum before prescribing or administering.
Where local guidance differs from this app, local guidance wins.

PRIVACY
No account. No ads. No analytics. No tracking. Every weight, favourite and setting stays in local
storage on your device and is never transmitted anywhere.
```

---

## What's New (4,000 max — this one is 412)

```
First App Store release.

• A reference, clearly labelled — "Reference only — verify every dose against your local
  protocol" now sits on the first screen
• Two-pane layout on iPad — weight and age on the left, every reference value on the right
• Refreshed palette, rebuilt light and dark themes
• Category filters wrap on tablets and scroll on phones
• New app icon
• Copy a result to the clipboard in one tap
```

---

## App Review Information

| Field | Value |
|---|---|
| Sign-in required | **No** — the app has no accounts, no login and no server |
| Demo account | Not needed |
| Contact | Shayar Ghafour · me@shayar.dev |
| Notes | See `review-notes.md` — paste it in full |

---

## Pricing and Availability

- Price: **Free**
- Availability: all territories (the drug list is generic and not country-specific)
- App Store discovery: **not** available on Apple Watch, Apple TV, visionOS
- Release: manual release after approval (recommended, so you can check the listing first)

---

## Export Compliance

`ITSAppUsesNonExemptEncryption` is already set to **NO** in the Xcode project
(`INFOPLIST_KEY_ITSAppUsesNonExemptEncryption = NO`). You will not be asked the encryption
question on each upload. Confirm it stays `NO` unless you add custom cryptography.
