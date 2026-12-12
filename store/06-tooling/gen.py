#!/usr/bin/env python3
import sys, os
sys.path.insert(0, '/tmp/kd')
from mock import build

OUT = "/tmp/kd/out"
os.makedirs(OUT, exist_ok=True)

SHOTS = "/tmp/shots"

IOS_PHONE = (1320, 2868)
PLAY_PHONE = (1080, 1920)
PLAY_TABLET = (1440, 2560)
IPAD = (2064, 2752)

jobs = []

# ---------------- Apple: iPhone 6.9" ----------------
jobs += [
    dict(name="apple/iphone/01_home.png", shot=f"{SHOTS}/ios_home.png", canvas=IOS_PHONE,
         headline=["Doses at the", "bedside."],
         sub=["Enter the weight once — every drug on the", "list recalculates in ml and mg, live."],
         badges=["56 drugs", "Works offline", "ml + mg"],
         headline_size=112, sub_size=42, device_kind="iphone", device_width=1030),
    dict(name="apple/iphone/02_age.png", shot=f"{SHOTS}/ios_age.png", canvas=IOS_PHONE,
         headline=["Weight-based or", "age-banded."],
         sub=["Both schemes are in, worded the way your", "protocol writes them."],
         headline_size=112, sub_size=42, device_kind="iphone", device_width=1030),
    dict(name="apple/iphone/03_dark.png", shot=f"{SHOTS}/ios_dark.png", canvas=IOS_PHONE,
         headline=["Built for the", "night shift."],
         sub=["A true dark theme that won't blind you on", "a 3 a.m. ward call."],
         headline_size=112, sub_size=42, device_kind="iphone", device_width=1030, dark_bg=True),
]

# ---------------- Apple: iPad 13" ----------------
jobs += [
    dict(name="apple/ipad/01_home.png", shot=f"{SHOTS}/ipad_home.png", canvas=IPAD,
         headline=["The whole list,", "side by side."],
         sub=["Weight and age on the left, every result", "on the right. Made for ward trolleys."],
         badges=["56 drugs", "Works offline", "ml + mg"],
         headline_size=142, sub_size=50, device_kind="ipad", device_width=1760,
         margin=140, device_top=1010),
    dict(name="apple/ipad/02_age.png", shot=f"{SHOTS}/ipad_age.png", canvas=IPAD,
         headline=["Age-banded doses,", "built in."],
         sub=["Turn on age bands and the right band is", "selected from the table."],
         headline_size=142, sub_size=50, device_kind="ipad", device_width=1760,
         margin=140, device_top=1010),
    dict(name="apple/ipad/03_dark.png", shot=f"{SHOTS}/ipad_dark.png", canvas=IPAD,
         headline=["Built for the", "night shift."],
         sub=["A true dark theme that won't blind you on", "a 3 a.m. ward call."],
         headline_size=142, sub_size=50, device_kind="ipad", device_width=1760,
         margin=140, device_top=1010, dark_bg=True),
]

# ---------------- Google Play: phone ----------------
jobs += [
    dict(name="google/phone/01_home.png", shot=f"{SHOTS}/phone_home_light.png", canvas=PLAY_PHONE,
         headline=["Doses at the", "bedside."],
         sub=["Enter the weight once — every drug on the", "list recalculates in ml and mg, live."],
         badges=["56 drugs", "Works offline", "ml + mg"],
         headline_size=92, sub_size=35, device_kind="android", device_width=790, device_top=690),
    dict(name="google/phone/02_details.png", shot=f"{SHOTS}/phone_expanded.png", canvas=PLAY_PHONE,
         headline=["Concentration,", "max dose, dilution."],
         sub=["The numbers you need mid-round, one tap", "from the list."],
         headline_size=92, sub_size=35, device_kind="android", device_width=790, device_top=690),
    dict(name="google/phone/03_age.png", shot=f"{SHOTS}/phone_age.png", canvas=PLAY_PHONE,
         headline=["Weight-based or", "age-banded."],
         sub=["Both schemes are in, worded the way your", "protocol writes them."],
         headline_size=92, sub_size=35, device_kind="android", device_width=790, device_top=690),
    dict(name="google/phone/04_search.png", shot=f"{SHOTS}/phone_search.png", canvas=PLAY_PHONE,
         headline=["Any drug,", "two letters away."],
         sub=["Search brand or generic name, or jump", "straight to a category."],
         headline_size=92, sub_size=35, device_kind="android", device_width=790, device_top=690),
    dict(name="google/phone/05_dark.png", shot=f"{SHOTS}/phone_dark.png", canvas=PLAY_PHONE,
         headline=["Built for the", "night shift."],
         sub=["A true dark theme that won't blind you on", "a 3 a.m. ward call."],
         headline_size=92, sub_size=35, device_kind="android", device_width=790, device_top=690,
         dark_bg=True),
]

# ---------------- Google Play: tablet ----------------
jobs += [
    dict(name="google/tablet/01_home.png", shot=f"{SHOTS}/tab_home.png", canvas=PLAY_TABLET,
         headline=["The whole list,", "side by side."],
         sub=["Weight and age on the left, every result", "on the right. Made for ward trolleys."],
         badges=["56 drugs", "Works offline", "ml + mg"],
         headline_size=104, sub_size=38, device_kind="ipad", device_width=1020, device_top=780),
    dict(name="google/tablet/02_search.png", shot=f"{SHOTS}/tab_search.png", canvas=PLAY_TABLET,
         headline=["Any drug,", "two letters away."],
         sub=["Search brand or generic name, or jump", "straight to a category."],
         headline_size=104, sub_size=38, device_kind="ipad", device_width=1020, device_top=780),
    dict(name="google/tablet/03_age.png", shot=f"{SHOTS}/tab_age.png", canvas=PLAY_TABLET,
         headline=["Weight-based or", "age-banded."],
         sub=["Both schemes are in, worded the way your", "protocol writes them."],
         headline_size=104, sub_size=38, device_kind="ipad", device_width=1020, device_top=780),
    dict(name="google/tablet/04_dark.png", shot=f"{SHOTS}/tab_dark.png", canvas=PLAY_TABLET,
         headline=["Built for the", "night shift."],
         sub=["A true dark theme that won't blind you on", "a 3 a.m. ward call."],
         headline_size=104, sub_size=38, device_kind="ipad", device_width=1020, device_top=780,
         dark_bg=True),
]

for j in jobs:
    path = os.path.join(OUT, j.pop("name"))
    os.makedirs(os.path.dirname(path), exist_ok=True)
    build(path, **j)
    print("wrote", path)
