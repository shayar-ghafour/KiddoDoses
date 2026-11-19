# App Store Connect — every field, filled in

App: **KiddoDose** · Version **1.0.2** · Build **2** · Bundle ID `com.gibrsoz.kiddodose.KiddoDose`
Category: **Medical** (primary) · **Education** (secondary)
Price: **Free**, no in-app purchases, no ads

Character limits are Apple's; the count after each field is what this copy actually uses.

---

## App Information (set once, shared across versions)

| Field | Limit | Copy | Count |
|---|---|---|---|
| **Name** | 30 | `KiddoDose: Pediatric Dosing` | 27 |
| **Subtitle** | 30 | `Dose calculator for residents` | 29 |
| **Primary category** | — | Medical | — |
| **Secondary category** | — | Education | — |
| **Content rights** | — | Does not contain third-party content that requires rights | — |
| **Age rating** | — | **16+** (see `app-privacy-and-age-rating.md` for the exact questionnaire answers) | — |
| **SKU** | — | `KIDDODOSE-IOS-001` | — |
| **Copyright** | — | `© 2026 Shayar Ghafour` | — |

> The name fits the 30-character cap with the colon and subtitle intact. If you later want the
> subtitle to carry the audience, `Pediatric ward dose calculator` is 31 — one over. Use
> `Ward dose calculator` (19) instead, or keep the keyword in the keyword field.

---

## Version Information (per release)

| Field | Limit | Copy | Count |
|---|---|---|---|
| **Promotional text** | 170 | `Now with a two-pane layout on iPad: weight and age on the left, every dose on the right. Refreshed dark theme for night shifts, faster category filters.` | 152 |
| **Keywords** | 100 | `pediatric,paediatric,dose,dosage,calculator,ward,resident,mg/kg,neonatal,ml,antibiotic,syrup,intern` | 99 |
| **Support URL** | — | `https://shayar.dev/kiddodose/support` | — |
| **Marketing URL** | — | `https://shayar.dev/kiddodose` | — |
| **Privacy Policy URL** | — | `https://shayar.dev/kiddodose/privacy` | — |

**Keywords notes**
- No spaces after commas — every space is lost budget.
- Each term is > 2 characters (Apple rejects shorter ones).
- Nothing here repeats the app name or the company name.
- "paediatric" is included on purpose: it is the spelling used across the UK, Ireland,
  Australia, New Zealand, South Africa and much of Asia, and it is a different search term.
- `mg/kg` is the single most-used query in this niche.

---

## Description (4,000 max — this one is 2,049)

```
KiddoDose is a fast pediatric dose reference for doctors, residents and nurses on the
ward — built to answer one question in seconds: how much do I give this child?

Enter a weight once. Every drug in the list recalculates immediately in ml and mg, using
the concentration that is actually on the shelf.

WHAT'S INSIDE
• 64 pediatric drugs across antibiotics, syrups and injections
• Weight-based dosing in mg/kg, with max-dose caps flagged when they apply
• Age-banded dosing where the reference doses by age rather than weight
• Concentration-aware volumes — 125mg/5ml and 250mg/5ml are separate entries
• Dilution notes on injectables
• Frequency, route and practical administration notes on every card
• Favourites pinned to the top of the list
• Search by brand or generic name, or filter by category
• Fully offline — no signal needed on the ward
• Light and dark themes, with a dark theme built for night shifts
• ml and mg side by side, plus one-tap copy for your notes

HOW IT IS USED
1. Set the child's weight — slider, quick-weight chips, or ±0.5 kg steps.
2. Scan the list. Every card shows the volume and the milligram dose for that weight.
3. Tap a card for concentration, max dose, dilution and administration notes.

WHO IT IS FOR
Pediatric residents, house officers, interns and ward nurses who calculate doses dozens
of times per shift and want a second reference at the bedside — not a replacement for the
protocol they already follow.

SAFETY
KiddoDose is a quick-reference tool for qualified healthcare professionals. It is not a
medical device and does not diagnose, treat, cure or prevent any medical condition. It does
not replace your local protocol, formulary, BNFc or your own clinical judgement.

Always verify the dose, the concentration and the maximum before prescribing or
administering. Where local guidance differs from this app, local guidance wins.

PRIVACY
No account. No ads. No analytics. No tracking. Every weight, favourite and setting stays in
local storage on your device and is never transmitted anywhere.
```

---

## What's New (4,000 max — this one is 287)

```
First App Store release.

• Two-pane layout on iPad — weight and age on the left, every dose on the right
• Refreshed Material You palette, rebuilt light and dark themes
• Category filters wrap on tablets and scroll on phones
• New app icon
• Copy dose result to the clipboard in one tap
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
