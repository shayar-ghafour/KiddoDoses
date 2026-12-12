# Screenshot pack — specs, order and how to regenerate

All images are built from real device captures of this build (iPhone simulator, iPad simulator,
Android emulator — phone and tablet). Nothing is a mockup of a screen the app does not have.

**The first screen does the positioning work.** Every phone capture shows the app's own strip —
*"Reference only — verify every dose against your local protocol."* — under the category filters.
That is not decoration: it is the claim the listing makes, visible in the product shot. If you
replace these images, do not crop that line out.

## What is in here

| Folder | Platform / slot | Size (px) | Count | Used for |
|---|---|---|---|---|
| `apple/iphone-6.9/` | App Store — iPhone 6.9" (Dynamic Island) | 1320 × 2868 | 3 | Required |
| `apple/ipad-13/` | App Store — iPad 13" | 2064 × 2752 | 3 | Required (the app runs on iPad) |
| `google/phone/` | Play — phone | 1080 × 1920 | 5 | Required (min 2) |
| `google/tablet-10/` | Play — 7" and 10" tablet | 1440 × 2560 | 4 | Needed for the "Designed for tablets" badge |

Sizes were chosen to match each store's accepted list exactly:

- **Apple** accepts 1320 × 2868 for the 6.9" slot and 2064 × 2752 for 13" iPad. PNG or JPEG, no
  transparency, 1–10 per slot. Three per slot clears the minimum with room to add later.
- **Play** requires each side 320–3,840 px, PNG/JPEG (24-bit, no alpha), max 8 per device type,
  and **the longest side may not be more than 2.3× the shortest**. 1080 × 1920 (1.78×) and
  1440 × 2560 (1.78×) are comfortably inside that. Tablet screenshots are delivered in 9:16, the
  ratio Play asks for on large screens.

## Order and captions

The order below is the upload order. Play and the App Store both show #1 first, and most people
never swipe past #3 — that is why the plain "how it works" shot is first and the dark-mode shot
is last.

| # | Apple (iPhone) | Play (phone) | Caption on the image |
|---|---|---|---|
| 1 | `01_home.png` | `01_home.png` | Reference doses, at the bedside. |
| 2 | `02_age.png` | `02_details.png` | Concentration, max dose, dilution. |
| 3 | `03_dark.png` | `03_age.png` | Weight-based or age-banded. |
| 4 | — | `04_search.png` | Any drug, two letters away. |
| 5 | — | `05_dark.png` | Built for the night shift. |

Tablet/iPad sets follow the same idea with a wide layout: "The whole list, side by side."

The marketing copy lives on the image. Do **not** repeat it in the store screenshot caption
fields — those are not visible on the product page.

## Design system used

- Canvas: soft mint gradient (`#F7FCFB` → `#E2F4EF`) with a teal glow top-right and an amber
  glow low-left; dark variant is `#0B1E1B` → `#051210`.
- Type: SF Pro Display — Bold for the headline, Regular for the sub-line, Semibold tracked for
  the eyebrow. Headline 112 px on iPhone, 92 px on the 1080-wide Play set, 104 px on Play
  tablet, 142 px on iPad.
- Device frame: dark `#0C1A18`, 1.7 % bezel, Dynamic Island drawn on the iPhone frame, punch-hole
  camera on the Android frame.
- Badges: `56 drugs` · `Works offline` · `ml + mg` — all verifiable in the build.

## Regenerating after a UI change

The composer is in `store/06-tooling/`:

```
mock.py   # the layout engine (backgrounds, glows, device frame, typography)
gen.py    # the 15 screenshot definitions — edit headlines/copy here
icon.py   # app icon + Play feature graphic
```

Workflow:

1. Capture fresh raw screenshots. Android:

   ```
   adb shell am start -n com.gibrsoz.kiddodose/.MainActivity
   adb exec-out screencap -p > /tmp/shots/phone_home_light.png
   ```

   iPhone (simulator):

   ```
   xcrun simctl launch booted com.gibrsoz.kiddodose.KiddoDose
   xcrun simctl io booted screenshot /tmp/shots/ios_home.png
   ```

   For a clean status bar, use Android demo mode (`adb shell am broadcast -a
   com.android.systemui.demo -e command clock -e hhmm 0941`) and
   `xcrun simctl status_bar booted override --time 9:41 --batteryState discharging
   --batteryLevel 100 --wifiBars 3 --cellularBars 4`.

2. Point `gen.py` at the new captures and run it with Pillow installed.
3. Copy the output over the files in this folder, keeping the same names and order.

## Rules that will get a listing rejected

- Status bar showing a real carrier, a real name, or a real battery level → re-capture with the
  overrides above.
- A screenshot of a screen that is not in the shipped build.
- Claiming a feature in the image that the build does not have.
- Text smaller than ~40 px on a 1080-wide canvas — unreadable in the store's thumbnail grid.
- Play: images with transparency, or a side ratio above 2.3×.
- Apple: any screenshot with an alpha channel.
