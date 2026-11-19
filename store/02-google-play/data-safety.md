# Data safety — exact answers

Play Console → **App content → Data safety**. Every app must file this, including apps that
collect nothing. It is not skippable, and it is checked against your APK.

## Section 1 — Data collection and security

**Does your app collect or share any of the required user data types?**
→ **No**

Choosing "No" is correct here and it skips the rest of the form (encryption in transit,
deletion requests, etc.). Publish after this step.

Why "No" is accurate for this build:

- The app makes **no network requests**. It has no `INTERNET` permission in the manifest and no
  HTTP client in the dependency graph.
- The drug list is compiled into the binary — there is no download, no sync, no remote config.
- Weight, age, favourites, theme, notification toggle and quick weights are written to
  `DataStore` inside the app's private storage and never leave the device.
- No advertising SDK, no analytics SDK, no crash reporting SDK, no social login, no attribution.
- Nothing is shared with any third party because there is no third party in the app.

## If a reviewer asks for the mapping

| Data type Play lists | Collected? | Why |
|---|---|---|
| Personal info (name, email, user IDs) | No | No account, no profile |
| Financial info | No | Free, no purchases |
| Health and fitness | No | No patient data is entered or stored |
| Messages | No | No messaging |
| Photos and videos | No | No media upload |
| Audio | No | None |
| Files and docs | No | None |
| Calendar | No | None |
| Contacts | No | None |
| App activity (in-app search history, installed apps, other actions) | No | Search is in-memory only, not persisted, not transmitted |
| Web browsing | No | No browser |
| App info and performance (crash logs, diagnostics) | No | No crash SDK |
| Device or other IDs | No | No advertising ID, no device ID collection |

## Things that would invalidate this declaration

- Adding Firebase, Crashlytics, Sentry, Amplitude, Mixpanel, Segment, AppsFlyer, Adjust…
- Adding Google Fonts downloaded at runtime.
- Adding a "rate us" or "share" SDK that phones home.
- Adding cloud backup of preferences (Android Auto Backup is enabled via `allowBackup="true"`;
  that is OS-level backup to the user's own Google account, not collection by you, and it does
  not need to be declared — but if you add your own sync, that changes the answer).

## Security practices (asked even when nothing is collected)

- **Data encrypted in transit** — N/A, no data leaves the device. The form will not ask.
- **Data deletion request** — N/A, nothing stored off-device.
- **Committed to Play Families policy** — No, the app is not enrolled in Families.
- **Independent security review** — No.

## Privacy policy

Required regardless of the answers above:

`https://shayar.dev/kiddodose/privacy`

Play also expects the policy to be reachable **from inside the app** for health apps. Settings →
Privacy → Privacy policy was added for that reason; keep it pointing at a live page.
