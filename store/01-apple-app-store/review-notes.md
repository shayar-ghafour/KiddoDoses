# App Review Notes — paste into "Notes for Review"

> Keep this factual and short enough to read in one pass. Reviewers read it before they
> launch the app, so lead with what the app is and how to test it, then the safety context.

---

## Copy this

```
KiddoDose is an offline pediatric dose REFERENCE for qualified healthcare professionals —
pediatric residents, house officers and ward nurses. It is a quick-check reference, not a
prescribing tool and not a medical device.

WHAT THE APP DOES NOT DO
KiddoDose does not compute a prescription. There is no patient record, no diagnosis input, no
dosing recommendation engine and no prescribing output. The clinician enters a weight; the app
displays the reference values it ships for that weight, exactly as a printed dose card or a
formulary table would. It does not select a drug, does not suggest a regimen, and does not tell
anyone what to prescribe. The verification and the clinical decision remain with the clinician,
and the app says so on the first screen.

HOW TO TEST IT (no account, no login, no server)
1. Launch the app. The weight defaults to 10 kg.
2. Drag the slider, tap the quick-weight chips (12/15/18/24/30 kg), or use the ±0.5 / ±1 kg
   buttons. Every entry is displayed for that weight in ml and mg.
3. Note the strip under the category filters: "Reference only — verify every dose against your
   local protocol." It is on the first screen, not buried in Settings.
4. Tap any card to expand it: concentration, dose basis, volume, maximum dose, frequency, route,
   notes and — for injectables — dilution instructions. "Copy Result" puts the line on the
   clipboard.
5. Turn on "Age-based dosing": the app adds an age slider and, for drugs dosed by age band,
   displays the band and tags the card "Age Based".
6. Use the search field ("paracetamol", "amox", "cef") and the category chips (All, Antibiotics,
   Syrups, Injections).
7. Tap the gear for Settings: theme, notification toggle, contact links, open-source licences,
   privacy policy link and the full disclaimer.
8. On iPad the layout becomes two panes; on Android tablets the same layout applies.

DATA AND PRIVACY
The app makes no network calls at all. It ships with a static local dataset and stores the last
weight, favourites and theme in on-device storage. There is no analytics SDK, no crash reporting
SDK, no advertising and no third-party code that transmits data. App Privacy is declared as
"Data Not Collected".

DOSING DATA AND DISCLAIMER
Dose values were compiled by the developer from pediatric dosing references used in routine ward
practice, and are included as a quick-check reference. The app states on the first screen, in
Settings and in the store listing that it is not a medical device, that it does not replace the
local protocol or formulary, and that every dose must be verified before prescribing or
administering. Local guidance always wins where the two differ.

The app contains no patient data, no advertising and no user-generated content.
```

---

## Why this build is framed as a reference

Apple's guideline 1.4.2 says drug dosage calculators "must come from the drug manufacturer, a
hospital, university, health insurance company, pharmacy or other approved entity, or receive
approval by the FDA or one of its international counterparts."

KiddoDose is published by an individual, so the build does not present itself as a calculator:

| Where a reviewer looks | What it says |
|---|---|
| App name | `KiddoDose: Pediatric Dosing` — no "calculator" |
| Subtitle | `Dose reference for residents` |
| Description | Opens with "a pediatric dose reference… not a prescription", and has a dedicated **"A reference, not a calculator"** section stating it does not choose a drug, decide a dose or write a prescription |
| First screen of the app | Persistent strip: "Reference only — verify every dose against your local protocol." |
| Settings | Full disclaimer |
| Screenshot 1 | Headline "Reference doses, at the bedside", and the in-app disclaimer strip is visible in the capture itself |
| Review notes | This page, first two sections |

That is a consistent, checkable position rather than a disclaimer bolted onto a calculator claim.
Two things still hold if a reviewer pushes back:

1. **An approved entity is the only definitive fix.** If you have any affiliation with a
   hospital, university department, pharmacy or clinic, publish under that organisation's Apple
   Developer account, or reference a letter of support from the department in the notes.
2. **Answer in the Resolution Center, not with a resubmission.** If 1.4.2 is cited, reply with
   the reference framing above and any entity affiliation. A human reads that reply; a new binary
   with the same listing does not help.

Do not re-add "calculator" to the name, subtitle or description in a later update. Repositioning
after approval is exactly what invites a second look.

## Before you hit Submit — a 60-second self-check

- [ ] Privacy Policy URL loads (it is required, and it is checked).
- [ ] Support URL loads and contains a working contact route.
- [ ] Screenshots match the current build — including the disclaimer strip visible on the phone.
- [ ] App Privacy answers match what the app actually does — "Data Not Collected".
- [ ] Age rating questionnaire completed (see the other file in this folder).
- [ ] The build you attach is the one you tested, and version/build numbers are unique.
- [ ] Nothing in the description claims a calculation, a recommendation or a prescription.
