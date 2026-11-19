# App Review Notes — paste into "Notes for Review"

> Keep this factual and short enough to read in one pass. Reviewers read it before they
> launch the app, so lead with what the app is and how to test it, then the safety context.

---

## Copy this

```
KiddoDose is an offline pediatric dose reference for qualified healthcare professionals —
pediatric residents, house officers and ward nurses. It is a quick-check tool, not a
prescribing system and not a medical device.

WHY THIS APP EXISTS
On a pediatric ward a doctor recalculates a dose dozens of times per shift. KiddoDose keeps
the arithmetic in one place: enter the child's weight once, and every drug in the list shows
the volume (ml) and the milligram dose for that weight, using the concentration on the shelf.

HOW TO TEST IT (no account, no login, no server)
1. Launch the app. The weight defaults to 10 kg.
2. Drag the slider, tap the quick-weight chips (12/15/18/24/30 kg), or use the ±0.5 / ±1 kg
   buttons. Every card recalculates live in ml and mg.
3. Tap any card to expand it: concentration, dose basis, volume, maximum dose, frequency,
   route, notes and — for injectables — dilution instructions. "Copy Result" puts the line on
   the clipboard.
4. Turn on "Age-based dosing": the app adds an age slider and, for drugs dosed by age band,
   picks the band and tags the card "Age Based".
5. Use the search field ("paracetamol", "amox", "cef") and the category chips (All,
   Antibiotics, Syrups, Injections).
6. Tap the gear for Settings: theme (System / Light / Dark), notification toggle, contact
   links, open-source licences, privacy policy link and the disclaimer.
7. On iPad the layout becomes two panes; on Android tablets the same layout applies.

DATA AND PRIVACY
The app has no network calls at all. It ships with a static local dataset and stores the last
weight, favourites and theme in on-device storage. There is no analytics SDK, no crash
reporting SDK, no advertising and no third-party code that transmits data. App Privacy is
declared as "Data Not Collected".

DOSING DATA AND DISCLAIMER
Dose values were compiled by the developer from pediatric dosing references used in routine
ward practice, and are included as a quick-check reference. The app states on the main screen,
in Settings and in the store listing that it is not a medical device, that it does not replace
the local protocol or formulary, and that every dose must be verified before prescribing or
administering. Local guidance always wins where the two differ.

The app contains no patient data, no advertising and no user-generated content.
```

---

## Why guideline 1.4.2 needs a plan before you submit

Apple's guideline 1.4.2 says drug dosage calculators "must come from the drug manufacturer, a
hospital, university, health insurance company, pharmacy or other approved entity, or receive
approval by the FDA or one of its international counterparts."

KiddoDose is currently published by an individual developer. On a strict reading, that is the
one clause that can get this build rejected, no matter how good the disclaimer is. Pick one of
these before your first submission, in order of strength:

1. **Publish under an approved entity.** If you have any affiliation with a hospital,
   university department, pharmacy or clinic, put the app on that organisation's Apple
   Developer account, or get a short letter of support from the department and reference it in
   the notes. This is the cleanest fix and it makes 1.4.2 a non-issue.
2. **Reposition as a reference, not a calculator, and say so.** Lead the listing with
   "reference", keep the disclaimer on the first screen, and make the review notes explicit
   that the app does not compute a prescription — it displays reference values for a given
   weight that a clinician verifies. Reviewers have approved reference-style apps on this
   basis; they have also rejected calculator-style claims from individuals.
3. **Apply the same content inside a regulated product.** If you later pursue a CE/FDA claim,
   declare the medical device status in App Store Connect and add the clearance link.

If the first submission is rejected under 1.4.2, do not resubmit the same binary with new
words. Reply in the Resolution Center with the entity affiliation or the reference-tool
framing above; a human reads it.

## Before you hit Submit — a 60-second self-check

- [ ] Privacy Policy URL loads (it is required, and it is checked).
- [ ] Support URL loads and contains a working contact route.
- [ ] Screenshots match the current build (no removed features, no fake screens).
- [ ] App Privacy answers match what the app actually does — "Data Not Collected".
- [ ] Age rating questionnaire completed (see the other file in this folder).
- [ ] The build you attach is the one you tested, and version/build numbers are unique.
- [ ] The description's claims are all true of this build.
