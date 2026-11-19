# Google Play Console — listing, filled in

Package: `com.gibrsoz.kiddodose` · Version **1.0.2** (versionCode **2**)
Category: **Medical** · Tags: *Dose reference, Clinical, Reference*
Price: **Free**, no in-app products, no ads

**Positioning: a dose *reference*, not a dose calculator.** The short description, the first line
of the full description and the first screenshot all lead with "reference". This matters twice
over on Play: it matches the health-app declaration (reference/education, not regulated device)
and it keeps the listing consistent with what the app says on its first screen.

---

## Store listing

| Field | Limit | Copy | Count |
|---|---|---|---|
| **App name** | 30 | `KiddoDose: Pediatric Dosing` | 27 |
| **Short description** | 80 | `Pediatric dose reference for ward rounds: ml, mg, by weight or age.` | 67 |
| **Full description** | 4,000 | see below | 2,544 |

### Short description

```
Pediatric dose reference for ward rounds: ml, mg, by weight or age.
```

No emoji, no "best app", no keyword stuffing — Play suspends listings for that, and the short
description is the field it is checked in most often. The word "reference" is first because that
is the position the whole listing holds.

### Full description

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
• Two-pane layout on tablets — weight on the left, every reference value on the right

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
healthcare professionals. It is not a medical device and does not diagnose, treat, cure, or
prevent any medical condition. It does not replace your local protocol, formulary, BNFc or your
own clinical judgement.

Always verify the dose, the concentration and the maximum before prescribing or administering.
Where local guidance differs from this app, local guidance wins.

PRIVACY
No account. No ads. No analytics. No tracking. Every weight, favourite and setting stays in local
storage on your device and is never transmitted anywhere.
```

> The sentence **"It is not a medical device and does not diagnose, treat, cure, or prevent any
> medical condition"** is not optional. Google's health-app policy requires non-regulated health
> apps to carry that exact idea in the store description, alongside a reminder to consult a
> qualified professional. Keep both sentences if you rewrite anything.

---

## Graphics

| Asset | Requirement | File |
|---|---|---|
| App icon | 512 × 512, 32-bit PNG with alpha, ≤ 1 MB | `05-graphics/play-icon-512.png` |
| Feature graphic | 1024 × 500, PNG/JPEG, no alpha | `05-graphics/play-feature-graphic-1024x500.png` |
| Phone screenshots | 2–8, 16:9 to 9:16, 320–3840 px | `04-screenshots/google/phone/` (5) |
| 7" tablet screenshots | 2–8 | `04-screenshots/google/tablet-10/` (4) — the same 9:16 art works for both tablet buckets |
| 10" tablet screenshots | 4+ for the tablet badge | `04-screenshots/google/tablet-10/` (4) |
| Promo video | optional | not supplied |

Feature graphic note: the centre third is what survives cropping in the Play UI. The icon and
wordmark sit left of centre on purpose; if you replace it, keep the product name inside the
middle third.

The first screenshot is the one that carries the position: it reads **"Reference doses, at the
bedside."** and the app's own disclaimer strip is legible inside the device frame. Both continue
the same claim the listing makes.

---

## Contact details and store settings

| Field | Value |
|---|---|
| Email | `me@shayar.dev` |
| Phone | leave blank (optional, shown publicly) |
| Website | `https://shayar.dev/kiddodose` |
| Privacy policy | `https://shayar.dev/kiddodose/privacy` |
| Countries | all |
| Release track | Internal testing → Closed testing → Production |
| Managed publishing | on (so you can review the listing before it goes live) |

---

## App content declarations (the checklist Play makes you finish)

| Declaration | Answer |
|---|---|
| **Privacy policy** | `https://shayar.dev/kiddodose/privacy` (required even with no data collection) |
| **App access** | All functionality is available without special access — no login, no PIN |
| **Ads** | **No, my app does not contain ads** |
| **Content rating** | See `content-rating-and-health-declaration.md` → Everyone / PEGI 3 |
| **Target audience** | 18+ (adults only) — medical professionals |
| **News app** | No |
| **COVID-19 apps** | No |
| **Data safety** | See `data-safety.md` — no data collected, no data shared |
| **Government app** | No |
| **Financial features** | None |
| **Health apps** | Yes → Clinical Decision Support + Medical Reference and Education; not a medical device |
| **Photo/video permissions** | None requested |
| **SMS/call log** | None |
| **Sensitive permissions** | None — the manifest declares no runtime permissions |
| **Families policy** | Not enrolled; target audience is 18+ |
| **Play App Signing** | Enrol (required for new apps) |

### Target audience: pick 18+, not 13+

A dose reference is a professional tool, and the 18+ answer keeps it out of Play's Families
programme — which would otherwise add design requirements (no external links, stricter content
rules) that conflict with the contact and privacy links in Settings.

### Health apps declaration is mandatory

Every app now has to answer it, even to say "my app has no health features". KiddoDose does have
health features, so it must be completed properly. Details in
`content-rating-and-health-declaration.md`.
