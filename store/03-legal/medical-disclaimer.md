# Medical disclaimer — vetted wording you can reuse

Use these exact paragraphs anywhere the app, the store listing or your website needs to explain
what KiddoDose is and is not. They are written to satisfy three things at once: common sense,
Apple guideline 1.4.1, and Google Play's health-app requirement for non-regulated medical apps.

## Short form (in-app footer, screenshot band, Play short description)

> KiddoDose is a quick-reference tool for qualified healthcare professionals. It is not a medical
> device and does not diagnose, treat, cure, or prevent any medical condition.

## Standard form (Settings screen, About page, support site)

> KiddoDose is a quick-reference tool for qualified healthcare professionals. It is not a medical
> device and does not diagnose, treat, cure, or prevent any medical condition. It does not replace
> your local protocol, formulary, BNFc or your own clinical judgement. Always verify the dose, the
> concentration and the maximum before prescribing or administering. Where local guidance differs
> from this app, local guidance wins.

## Long form (privacy policy, App Review notes, terms)

> KiddoDose provides reference information about pediatric medication doses for use by qualified
> healthcare professionals. The values shown are general references compiled by the developer and
> are not patient-specific recommendations.
>
> KiddoDose is not a medical device, has not been cleared or approved by any regulatory authority,
> and does not diagnose, treat, cure, or prevent any medical condition. It is not a substitute for
> professional training, local protocols, a hospital formulary, the BNFc or any other authoritative
> source, nor for the clinical judgement of the treating clinician.
>
> Doses must be independently verified against the source your institution uses before any
> medication is prescribed or administered. Where local guidance, a consultant's instruction or a
> formulary differs from this app, that guidance takes precedence.
>
> The app contains no patient data and records nothing about any patient.

## Rules of thumb

- **Never** claim accuracy you cannot document. "Calculated from published pediatric references"
  is a claim; be ready to name them.
- **Never** say "safe", "recommended for your child", "the correct dose", or "replaces".
- **Always** pair a dose figure with the instruction to verify.
- Keep the disclaimer **on the first screen** of the app, not buried three taps deep. Both stores
  look for it there. On phones that is the always-visible strip under the category filters; on
  tablets and iPad it is the card in the left rail. Neither is dismissible, on purpose.
- If you ever add patient-specific features (weight history per patient, EHR import), the wording
  changes from "reference" to a regulated claim. Get advice before shipping that.

## Where the wording appears today

| Place | Form | File |
|---|---|---|
| Main screen, phone (always visible) | Short | `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/ui/main/MainScreen.kt` — `DisclaimerStrip` |
| Main screen, wide layout card | Standard (shortened) | same file — `DisclaimerCard` |
| Settings → Disclaimer | Standard | `shared/src/commonMain/kotlin/com/gibrsoz/kiddodose/ui/settings/SettingsScreen.kt` |
| App Store description | Standard + privacy | `01-apple-app-store/metadata.txt` |
| Play full description | Standard + privacy | `02-google-play/metadata.txt` |
| Privacy policy | Long | `03-legal/privacy-policy.html` |
| Support page | Standard | `03-legal/support.html` |
