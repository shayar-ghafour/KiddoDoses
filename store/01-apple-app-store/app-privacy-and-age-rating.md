# Age rating questionnaire + App Privacy answers (App Store Connect)

## Age rating — the 2025 questionnaire

Apple replaced 4+/9+/12+/17+ with **4+ / 9+ / 13+ / 16+ / 18+** in July 2025. You answer the
content descriptors, then a frequency for each one, and App Store Connect derives the age
band. You cannot rate lower than the questionnaire allows, but you can override upward.

### Recommended answers for KiddoDose

| Questionnaire section | Answer |
|---|---|
| Cartoon or Fantasy Violence | None |
| Realistic Violence | None |
| Prolonged Graphic or Sadistic Realistic Violence | None |
| Profanity or Crude Humor | None |
| Mature or Suggestive Themes | None |
| Horror/Fear Themes | None |
| **Medical or Treatment Information** | **Yes — Frequent** |
| Health or Wellness Topics | Yes — Frequent (optional; "Medical or Treatment Information" already covers it) |
| Alcohol, Tobacco, or Drug Use or References | **No** |
| Contests | None |
| Gambling | No |
| Unrestricted Web Access | **No** — the app has no browser and no web content |
| User-Generated Content | **No** |
| Messaging and Chat | **No** |
| Advertising | **No** |
| In-App Purchases | **No** |

**Resulting rating: 16+.**

Why 16+ and not 13+: Apple's definition of *Medical or Treatment Information* explicitly covers
"medication guidance" and "treatment information", and the frequency question asks how often
that content appears. In KiddoDose, medication guidance is the entire app — every screen. That
is *Frequent*, and *Frequent* maps to 16+.

If you judged the exposure differently (for example, arguing the medical content only appears
after a user opens a specific drug), *Infrequent* maps to 13+. Do not pick it just to reach a
younger audience — the answer has to survive a review question about what the app is for.

> The rating applies to the store listing, not to who is "allowed" to use the app. A 16+ rating
> is normal for clinical reference tools and does not hurt you with your actual audience.

### Side effect of answering "Yes" to medical content

App Store Connect will require **"Declare Regulated Medical Device Status"** for the EU/EEA,
UK and US. KiddoDose is **not** a regulated medical device, so answer **No** in each region.
Answering "Yes" without clearance will hold the release.

---

## App Privacy (the "nutrition label")

**Answer: the app does not collect data.**

Walk-through:

1. App Privacy → **Get Started**.
2. "Do you or your third-party partners collect data from this app?" → **No, we do not
   collect data from this app**.
3. Save, then **Publish** (nothing is live until you publish).

That produces the label **"Data Not Collected"**, which matches the build:

- No account, no login, no server, no API calls.
- Weight, favourites, theme, notification toggle and quick weights are written to on-device
  DataStore only (`kiddodose.preferences_pb` inside the app sandbox).
- No analytics, no crash reporting, no advertising SDK, no attribution SDK.
- No HealthKit or CareKit access.
- Clipboard use is user-initiated ("Copy Result") and stays on the device.

### If that ever changes

Adding an analytics or crash SDK, a remote config service, or any cloud sync means updating
this label *before* the next upload. The common accidental additions that break "Data Not
Collected" are Crashlytics, Sentry, Firebase Analytics, Google Fonts fetched at runtime, and
any "rate this app" SDK.

---

## Privacy Policy URL

`https://shayar.dev/kiddodose/privacy`

Hosted file is in `store/03-legal/privacy-policy.html`. It must stay live for as long as the
app is on the store — a dead privacy link is one of the fastest ways to fail a review.
