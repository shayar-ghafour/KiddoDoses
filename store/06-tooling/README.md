# Tooling — how the screenshots and icon were made

Three small Python scripts (Pillow + numpy) generate every image in `04-screenshots/` and
`05-graphics/`. They are here so the next release does not need a designer.

| File | Does | Output |
|---|---|---|
| `mock.py` | Layout engine: gradient backgrounds, radial glows, drop shadows, device frame (iPhone island / Android punch-hole / tablet bezel), typography | — |
| `gen.py` | The 15 screenshot definitions. Edit the headlines, sub-lines and badge text here | `out/apple/…`, `out/google/…` |
| `icon.py` | App icon (teal gradient, bottle, amber plus) at 1024/512/48–432 and the 1024×500 feature graphic | `assets/…` |

## Running them

```bash
python3 -m pip install pillow numpy
python3 gen.py      # writes ./out
python3 icon.py     # writes ./assets
```

They are written against the paths used during production:

- raw captures: `/tmp/shots/…` (see `gen.py` → `SHOTS`)
- generated screenshots: `/tmp/kd/out/…`
- icons: `/tmp/kd/assets/…`

Change those three constants to your own paths before running.

## Capturing the raw screenshots

Android phone / tablet:

```bash
adb shell am start -n com.gibrsoz.kiddodose/.MainActivity
adb exec-out screencap -p > shots/phone_home_light.png
```

Clean the status bar first (this is the demo-mode trick used for the 9:41 captures):

```bash
adb shell settings put global sysui_demo_allowed 1
adb shell am broadcast -a com.android.systemui.demo -e command enter
adb shell am broadcast -a com.android.systemui.demo -e command clock -e hhmm 0941
adb shell am broadcast -a com.android.systemui.demo -e command battery -e level 100 -e plugged false
adb shell am broadcast -a com.android.systemui.demo -e command network -e wifi show -e level 4
adb shell am broadcast -a com.android.systemui.demo -e command notifications -e visible false
```

iPhone / iPad simulator:

```bash
xcrun simctl launch booted com.gibrsoz.kiddodose.KiddoDose
xcrun simctl status_bar booted override --time 9:41 --batteryState discharging \
  --batteryLevel 100 --wifiBars 3 --cellularBars 4
xcrun simctl io booted screenshot shots/ios_home.png
```

## Getting the app into a specific state without tapping

The captures need reproducible states (weight 12 kg, one favourite, age mode on/off, dark theme).
The app stores those in DataStore, so the trick is to set them on Android — where you can tap —
and copy the resulting `kiddodose.preferences_pb` into the iOS app container:

```bash
# Android: pull the preferences file
adb exec-out run-as com.gibrsoz.kiddodose cat files/kiddodose.preferences_pb > prefs_home.pb

# iOS: push it in, then relaunch
CONTAINER=$(xcrun simctl get_app_container booted com.gibrsoz.kiddodose.KiddoDose data)
cp prefs_home.pb "$CONTAINER/Documents/kiddodose.preferences_pb"
xcrun simctl terminate booted com.gibrsoz.kiddodose.KiddoDose
xcrun simctl launch booted com.gibrsoz.kiddodose.KiddoDose
```

The same file drives the Android tablet: `adb push prefs_home.pb /data/local/tmp/p.pb` then
`adb shell run-as com.gibrsoz.kiddodose cp /data/local/tmp/p.pb files/kiddodose.preferences_pb`.

Do not hand-write the protobuf — the encoding is easy to get subtly wrong, and DataStore treats
a malformed file as corruption, which crashes the app on launch.

## Editing the copy on the images

All headlines and sub-lines live in the `jobs` list at the bottom of `gen.py`:

```python
dict(name="apple/iphone/01_home.png", shot=f"{SHOTS}/ios_home.png", canvas=IOS_PHONE,
     headline=["Doses at the", "bedside."],
     sub=["Enter the weight once — every drug on the", "list recalculates in ml and mg, live."],
     badges=["64 drugs", "Works offline", "ml + mg"], ...)
```

Line breaks are manual on purpose — automatic wrapping ruins the rhythm of a two-line headline.
Keep headlines under ~22 characters per line at 112 px on a 1320-wide canvas.
