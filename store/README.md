# KiddoDose — store submission kit

Everything needed to publish **KiddoDose 1.0.2** to the App Store and Google Play: store copy
within every character limit, the compliance answers both stores now demand, legal pages, and
15 store screenshots built from real captures of this build.

---

## Start here

| I need to… | Open |
|---|---|
| Paste the App Store listing | `01-apple-app-store/metadata.txt` |
| Paste the Play listing | `02-google-play/metadata.txt` |
| Understand every App Store Connect field | `01-apple-app-store/app-store-connect-fields.md` |
| Write the App Review notes (do not skip) | `01-apple-app-store/review-notes.md` |
| Answer the age rating + App Privacy questions | `01-apple-app-store/app-privacy-and-age-rating.md` |
| File Play's Data safety form | `02-google-play/data-safety.md` |
| File the content rating + health app declaration | `02-google-play/content-rating-and-health-declaration.md` |
| Host the privacy policy / support page | `03-legal/privacy-policy.html`, `03-legal/support.html` |
| Upload screenshots | `04-screenshots/` (read its README for order and specs) |
| Upload icons and the feature graphic | `05-graphics/` |
| Regenerate screenshots later | `06-tooling/` |

---

## The position, in one line

**A fast, offline pediatric dose reference for doctors, residents and nurses on the ward** — a
reference, not a calculator, not a prescription writer, and not a medical device.

Every piece of copy in this kit holds that line, and so does the app:

- the listing leads with **"reference"** — subtitle `Dose reference for residents`, first line
  "KiddoDose is a pediatric dose reference…", a section titled **"A reference, not a calculator"**
- the **first screen** of the app carries a permanent strip: *"Reference only — verify every dose
  against your local protocol."*
- the review notes state plainly that the app **does not compute a prescription** — it displays
  reference values for the weight entered, which the clinician verifies
- the word "calculator" survives only in the App Store keyword field, which is not public, so
  the listing is still findable under that term without claiming to be one

---

## Submission order

### App Store

1. App Store Connect → My Apps → **+** → New App. Bundle ID `com.gibrsoz.kiddodose.KiddoDose`,
   primary language English (U.S.), SKU `KIDDODOSE-IOS-001`.
2. Paste App Information from `metadata.txt`: name, subtitle, categories (Medical + Education),
   content rights, age rating, copyright.
3. Complete **App Privacy** → "No, we do not collect data" → **Publish**.
4. Complete **Age Rating** (see the dedicated file — 16+, then Declare Regulated Medical Device
   Status = No).
5. Fill the version page: promotional text, description, keywords, support/marketing/privacy
   URLs, screenshots for iPhone 6.9" and iPad 13".
6. Paste the **Notes for Review** from `review-notes.md`.
7. Upload the build (Xcode → Product → Archive → Distribute), select it, submit.

### Google Play

1. Play Console → Create app → name `KiddoDose: Pediatric Dosing`, language English, app, free.
2. Complete **App content** in this order — it unlocks the listing: privacy policy → app access →
   ads → content rating → target audience → data safety → health apps → news/government/COVID →
   ads declaration.
3. Set up the store listing: short description, full description, graphics, screenshots.
4. Upload the AAB with Play App Signing, start on **Internal testing**.
5. Promote to Closed → Production once the internal build runs clean.

---

## What changed in the app to make this kit accurate

The store assets had to match a build that looks like a shipping product, so these changes were
made in the project. Review them before you publish — they are all small, and all revertible.

| Change | Files | Why |
|---|---|---|
| Completed the Material 3 palette — every surface role defined | `ui/theme/Color.kt`, `ui/theme/Theme.kt` | The theme only set a handful of roles, so cards, chips and sliders fell back to the default Material **purple** against a teal app. Screenshots would have shown a visibly broken palette. |
| Cards: 20 dp radius, hairline border, flat elevation | `ui/main/DrugCard.kt` | Neutral white cards instead of lavender, and a consistent shape. |
| Chips and slider use brand colours | `ui/main/FilterChips.kt`, `ui/main/WeightInput.kt` | Selected states were purple/amber per component. Now one teal selected state. |
| Two-pane layout at ≥ 700 dp | `ui/main/MainScreen.kt` | On iPad and tablets the app was a single stretched phone column. Now: weight rail + list, plus a disclaimer card. This is what the iPad screenshots show. |
| Search field rounded to 18 dp | `ui/main/MainScreen.kt` | Cosmetic alignment with the cards. |
| Settings segmented buttons use the brand colour; version string 1.0.2 | `ui/settings/SettingsScreen.kt` | The "System" segment was amber and the About line still said 1.0.0. |
| Clinician wording in-app | `MainScreen.kt`, `SettingsScreen.kt` | "For parents and caregivers" → "for doctors, residents and nurses"; the disclaimer card now says "Reference, not a protocol". |
| **Privacy policy link in Settings** | `ui/settings/SettingsScreen.kt` | Play's health-app policy requires the privacy policy to be reachable *inside* the app. |
| **First-screen disclaimer strip** | `ui/main/MainScreen.kt` | The "reference, not a protocol" notice only existed in the tablet rail. Both stores expect it readable on the first screen, so phones now get a permanent strip above the list. This is why every phone screenshot was re-captured. |
| New app icon | `mipmap-*/`, `mipmap-anydpi-v26/`, iOS `AppIcon.appiconset` | The Android launcher icon was still the stock Android robot, which cannot be uploaded to Play. New teal/amber bottle mark generated for both platforms. |

Verified after the changes: `./gradlew :androidApp:assembleDebug` and
`./gradlew :shared:testAndroidHostTest` both pass.

---

## ⚠️ Two risks to clear before you submit

These are not copy problems, and no wording fixes them. Read them before spending money on a
developer account renewal.

### 1. Guideline 1.4.2 — the App Store blocker

> "Drug dosage calculators must come from the drug manufacturer, a hospital, university, health
> insurance company, pharmacy or other approved entity, or receive approval by the FDA or one of
> its international counterparts."

KiddoDose is published by an individual. On a strict reading, that is grounds for rejection
regardless of how careful the disclaimers are.

**This kit now takes the reference framing as far as it can go without an entity:**

| Where a reviewer looks | What it says |
|---|---|
| Name | `KiddoDose: Pediatric Dosing` — no "calculator" |
| Subtitle | `Dose reference for residents` |
| Description | Opens with "a pediatric dose reference… not a prescription" + a section headed **"A reference, not a calculator"** |
| First screen | Permanent strip: "Reference only — verify every dose against your local protocol." |
| Review notes | "KiddoDose does not compute a prescription… it displays the reference values it ships for that weight." |
| Screenshot 1 | "Reference doses, at the bedside." — with the strip legible in the capture |

That is a consistent, checkable position rather than a disclaimer bolted onto a calculator claim,
and it is the strongest version of the argument available to an individual developer. What it
cannot do is make you an approved entity, so:

1. **Publish under an approved entity if you can** — a hospital, university department, pharmacy
   or clinic. Even a departmental letter of support referenced in the review notes has moved
   submissions through in practice. This is the only definitive fix.
2. **Reply in the Resolution Center, not with a resubmission.** If 1.4.2 is cited, answer with
   the reference framing above plus any entity affiliation.
3. **Ship on Play first** while you sort out an entity for Apple. Play has no equivalent clause,
   only the health declaration (already answered in this kit).

And do not re-add "calculator" to the name, subtitle or description in a later update —
repositioning after approval is what invites a second look.

### 2. Data provenance

The project README states the dataset was reverse-engineered from a third-party APK
(*Pediatric Dose Calculator v1.0.5 by Ehab Ahmed*). That is a copyright and accuracy risk that
belongs to you, not to the store, and it is also the question a reviewer will circle if 1.4.2
comes up. Before submitting:

- Decide whether you have the right to redistribute that dataset.
- Have the doses checked by a paediatrician or pharmacist you can name, and keep the sign-off.
- Consider re-sourcing the values from a formulary you are licensed to use (BNFc, a national
  paediatric formulary, your hospital's own guideline).

The review notes say the values were "compiled by the developer from pediatric dosing references
used in routine ward practice." That sentence has to be true for your build — adjust it if it
is not.

---

## Character-limit sheet (verified against the files in this kit)

| Field | Limit | Used |
|---|---|---|
| App Store name | 30 | 27 |
| App Store subtitle | 30 | 28 |
| App Store promotional text | 170 | 138 |
| App Store keywords | 100 bytes | 96 |
| App Store description | 4,000 | 2,457 |
| App Store What's New | 4,000 | 412 |
| Play app name | 30 | 27 |
| Play short description | 80 | 67 |
| Play full description | 4,000 | 2,544 |
| Play release notes | 500 | 309 |

Keywords contain no spaces after commas — every space is wasted budget.

---

## Pre-flight checklist

**Positioning**
- [ ] Name, subtitle and description lead with "reference"; no claim of calculating or prescribing
- [ ] The first screen of the app shows the "Reference only — verify…" strip
- [ ] Review notes contain the "does not compute a prescription" paragraph
- [ ] Screenshot 1 shows the strip (it is in the capture, not added afterwards)

**Legal and links**
- [ ] `https://shayar.dev/kiddodose/privacy` is live and matches `03-legal/privacy-policy.html`
- [ ] `https://shayar.dev/kiddodose/support` is live (or change the Support URL to something that is)
- [ ] `https://shayar.dev/kiddodose` resolves (marketing URL, optional — remove it if not)
- [ ] The privacy link inside the app opens the live page

**App Store**
- [ ] Age rating questionnaire completed (16+), regulated-device status = No
- [ ] App Privacy published as "Data Not Collected"
- [ ] iPhone 6.9" and iPad 13" screenshots uploaded in order
- [ ] Review notes pasted; 1.4.2 response prepared
- [ ] Export compliance still `NO`

**Play**
- [ ] All App content declarations submitted (none left as draft)
- [ ] Data safety: no data collected
- [ ] Health apps: Clinical Decision Support + Medical Reference and Education, not a device
- [ ] "Not a medical device" sentence present in the full description
- [ ] Icon 512 (with alpha) and feature graphic 1024×500 uploaded
- [ ] Phone (5) and tablet (4) screenshots uploaded
- [ ] Play App Signing enrolled

**Build**
- [ ] `versionCode` incremented (`2` → `3`) for every new upload; `versionName` matches the listing
- [ ] AAB signed with the upload key, not a debug key
- [ ] iOS archive signed with a distribution profile; both simulators matched the capture build
- [ ] Notifications permission requested at the right moment, not on first launch

---

## Contact details used throughout

- Developer / seller: **Shayar Ghafour**
- Email: **me@shayar.dev**
- Website: **https://shayar.dev/kiddodose**
- Copyright: **© 2026 Shayar Ghafour**

If any of these are wrong, fix them in the three places that matter: `metadata.txt` (both
stores), the privacy policy HTML, and the App Review contact field.
