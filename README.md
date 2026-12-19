# Qodora Root Toolkit v1.1.1 — Universal Phone Support

![Qodora Root Toolkit](logo/banner-1280x640.png)

**Developed by Shiboshree Roy — Qodora Software Solution Service Ltd.**
Package: `com.qodora.roottoolkit` · Min Android 8.0 (API 26) · Target Android 14 (API 34)

A legitimate root utility for a phone **you own** that is **already rooted**
(e.g. with Magisk). Pure Java, no Gradle, no AndroidX, no external dependencies.

## ⚠️ Safety boundary — read first

- This app **does NOT root any phone**. It has no exploit, no one-click rooter,
  no bootloader/FRP/security bypass, no credential theft, no spyware, no remote access.
- It only **detects** root status and, **only after your explicit tap + the system
  `su` prompt** (Magisk grant/deny), runs admin actions on **your own** device.
- Do not use it on someone else's phone.
- Critical system packages (`android`, `com.android.systemui`, `com.android.phone`,
  `com.android.settings`, launchers, keyboards, Magisk, this app, …) are
  **blocklisted** — the app refuses to disable them.
- Destructive actions (disable, clear cache, reboot, root terminal commands)
  always ask for confirmation first; reboot asks **twice**.
- Root is powerful: a wrong root command or disabling the wrong system app can
  break Android. Back up first. You use root at your own risk.

## Features (all real, no fake buttons)

1. **Dashboard** — manufacturer/brand/model/device, Android version + API,
   security patch, build type/tags/ID/fingerprint, CPU ABI + cores, hardware/board,
   RAM total/free, internal storage total/free, battery %/status/health/temperature,
   uptime, kernel version, SELinux (`getenforce`), verified-boot / flash-locked /
   device-state props.
2. **Root Check** — passive checks (no prompt): `su` binary paths
   (`/system/bin/su`, `/system/xbin/su`, `/sbin/su`, Magisk/KernelSU/APatch paths),
   `which su`, Magisk/KernelSU/APatch app presence, test-keys vs release-keys,
   SELinux. **Request Root** button runs `su -c id` and shows the real `uid=0`
   result or an honest denial. Status badge: Rooted / Not rooted / Root denied.
3. **Root Terminal** — command input, **Run as ROOT (su)** (with warning +
   confirmation before every root command) and **Run as shell**, scrollable
   selectable output, Clear, Copy output, preset chips
   (`id`, `getenforce`, `df -h`, `free -m`, `pm list packages | head -n 20`, …).
4. **App Manager** — all installed apps (label, package, SYSTEM/USER badge,
   version, DISABLED flag), search filter. Tap an app: Open, App Info,
   Force Stop (root), Disable/Enable (root, confirmation, critical-package
   blocklist, reversible `pm disable-user`), Clear Cache (root, cache only —
   not app data), Extract APK to `Download/QodoraRootToolkit/` (base APK;
   split-APK apps also need their split files). Root denial is shown honestly.
5. **System Tools** — Reboot / Reboot Recovery / Reboot Bootloader (root,
   double confirmation), view `/system/etc/hosts`, view `getprop`,
   view `/system/build.prop`, export full device+root report `.txt` to
   `Download/QodoraRootToolkit/` + share intent.
6. **Phone Support** (v1.1.0) — detects this phone's brand/manufacturer/model/
   Android/API/ABI and shows a SUPPORTED verdict, the full supported-brand list,
   brand-specific honest notes (Samsung Knox, Xiaomi unlock wait, Huawei no-GMS,
   Pixel Magisk, …) and the clear iOS not-supported note.
7. **About** — developer credit and the honest limits above, in-app.

**Without root** the app still works for: device info, passive root check,
app list + search, Open/App Info, shell terminal, hosts/getprop view,
APK extraction, report export. Root-only actions fail honestly with the
real `su` error shown.

## Supported phones (v1.1.0 Universal Phone Support)

One APK for **every Android 8.0+ phone, all brands**: no native `.so` code
(ARM64/ARM32/x86 — Snapdragon/MediaTek/Exynos/Tensor/Kirin/Unisoc), no Google
Play Services dependency (sideloads on Huawei/Honor). Full details and brand
notes: [SUPPORTED_DEVICES.md](SUPPORTED_DEVICES.md).

| Brand | Example models | Support |
|---|---|---|
| Samsung | Galaxy S24, S25, A15, A55, M15, Z Fold 6 | ✅ Android |
| Xiaomi | Redmi Note 13, Note 14, Xiaomi 14, 15 | ✅ Android |
| Redmi | 9A, 10, 12, 13C, Note 12, Note 13 | ✅ Android |
| OPPO | A18, A38, A58, Reno 11, Reno 12 | ✅ Android |
| Vivo | Y17s, Y27, Y28, V30, V40 | ✅ Android |
| Realme | C53, C55, C67, 11 Pro, 12 Pro | ✅ Android |
| OnePlus | Nord CE 3, Nord 4, 12, 13 | ✅ Android |
| Google | Pixel 6, 7, 8, 9, 10 | ✅ Android |
| Huawei | P30, P40, Pura 70, Nova 12 | ✅ Android (no GMS needed) |
| Motorola | G54, G84, Edge 50 | ✅ Android |
| Nokia | G42, G60, C32 | ✅ Android |
| Tecno | Spark 20, Spark 30, Camon 30, Phantom | ✅ Android |
| Infinix | Hot 40, Hot 50, Note 40, Zero 40 | ✅ Android |
| Honor | X7b, X9b, 200, Magic 6 | ✅ Android |
| Sony | Xperia 1, 5, 10 | ✅ Android |
| ASUS | ROG Phone, Zenfone | ✅ Android |
| Nothing | Phone (1), Phone (2), Phone (3) | ✅ Android |
| Apple | iPhone 11, 12, 13, 14, 15, 16, 17 | ❌ **Not supported — iOS, APK cannot run** |

Examples only — any other Android 8.0+ model is equally supported. Non-root
features work everywhere; root features need the phone to be already rooted.
**iPhone/iOS is not supported** — an APK is Android-only.

## Changelog

### v1.1.1 — Professional logo (versionCode 3)
- New professional launcher logo: teal/cyan shield + terminal `>_` prompt +
  root-branch accent on deep navy, readable at small sizes, no cropped text.
  Master artwork in `logo/` (1024px logo + 1280×640 banner, generator script
  `logo/make_logo.py`).
- Same signing key as v1.1.0 — installs as an in-place update over v1.1.0.
- No feature changes.

### v1.1.0 — Universal Phone Support (versionCode 2)
- New **Phone Support** tab: this-device detection + SUPPORTED verdict, full
  supported-brand/model list, brand notes (Knox, unlock availability, no-GMS),
  explicit iOS not-supported note.
- Compatibility audit for Android 8.0+: MediaStore Downloads (API 29+) stays
  runtime-guarded; Android 8/9 export now requests the legacy storage
  permission and falls back to the app folder if denied (previously public
  Download/ writes could fail on Android 8/9); MediaStore failures on any OEM
  also fall back instead of erroring.
- Critical-package blocklist expanded with more brands' launchers/keyboards
  (ColorOS, Vivo, Honor, Motorola, Nothing, Sony, ASUS, Realme, KernelSU/APatch…).
- `SUPPORTED_DEVICES.md` added. Still: no native code, no GMS, minSdk 26.
- **Upgrade note:** v1.1.0 is signed with a new debug key (v1.0.0's key was
  regenerated by the old build script), so uninstall v1.0.0 before installing
  v1.1.0. `build.sh` now persists the keystore outside `build/`, so future
  versions will upgrade in place.

### v1.0.0 — first release (versionCode 1)
- Dashboard, Root Check, Root Terminal, App Manager, System Tools, About.


## Install (English)

1. Copy `QodoraRootToolkit-1.1.1.apk` to your phone.
2. Tap it. Android will ask to **allow install from unknown sources** for your
   file manager/browser — allow it (normal for sideloaded APKs).
3. Play Protect may warn because the APK is **debug-signed** (not from Play Store).
   Tap **Install anyway / More details → Install anyway** if you trust this build.
4. Open the app → **Root Check** → **Request Root** → grant in Magisk (your own phone only).
5. Test: Terminal → `id` → Run as ROOT → you should see `uid=0(root)`.

## ইনস্টল গাইড (বাংলা, সংক্ষেপে)

1. `QodoraRootToolkit-1.1.1.apk` ফাইলটি নিজের ফোনে কপি করুন।
2. ফাইলে ট্যাপ করুন। **Unknown sources** থেকে ইনস্টলের অনুমতি চাইলে অনুমতি দিন
   (Play Store-এর বাইরের APK-তে এটা স্বাভাবিক)।
3. APKটি debug-signed, তাই Play Protect সতর্কতা দেখাতে পারে —
   **Install anyway** চাপুন (যদি এই বিল্ডে আস্থা থাকে)।
4. অ্যাপ খুলুন → **Root Check** → **Request Root** → Magisk-এ Grant দিন
   (শুধু নিজের ফোনে)।
5. টেস্ট: Terminal → `id` → Run as ROOT → `uid=0(root)` দেখা উচিত।
6. মনে রাখুন: এই অ্যাপ ফোন **রুট করে না**। ফোন আগে থেকেই রুট করা থাকতে হবে।

## Build from source (no Gradle)

Toolchain (official sources only):

- Temurin JDK 17 — https://adoptium.net (Adoptium API:
  `https://api.adoptium.net/v3/binary/latest/17/ga/linux/x64/jdk/hotspot/normal/eclipse`)
- Android command-line tools / SDK packages — https://dl.google.com/android/repository/
  (`platform-tools`, `build-tools;34.0.0`, `platforms;android-34` via `sdkmanager`,
  or the equivalent official zips: `build-tools_r34-linux.zip`,
  `platform-34-ext7_r03.zip`, `platform-tools_r37.0.4-linux.zip`)

Then:

```bash
# defaults: JAVA_HOME=~/workspace/tools/jdk  ANDROID_SDK=~/workspace/tools/android-sdk
./build.sh
# or: JAVA_HOME=/path/jdk ANDROID_SDK=/path/sdk ./build.sh
```

`build.sh` runs: `aapt2 compile` → `aapt2 link` → `javac` (against `android.jar`) →
`d8` → zip `classes.dex` → `zipalign` → `apksigner` (generated debug keystore) →
`apksigner verify` + `aapt2 dump badging`.

**Signing note:** debug-signed with a locally generated debug keystore
(standard `android` debug password), persisted at
`~/workspace/tools/qodora-root-toolkit-debug.keystore` (override with
`KEYSTORE=/path`) so rebuilds keep the same signer. Installable on any phone, but not a
Play Store release signature. For a public release, sign with your own
release keystore and keep it private.

## Project layout

```
qodora-root-toolkit/
  AndroidManifest.xml
  build.sh
  README.md
  SUPPORTED_DEVICES.md
  LICENSE
  res/mipmap-*/ic_launcher.png     (generated icon set)
  src/com/qodora/roottoolkit/MainActivity.java   (whole app, programmatic dark UI)
```

## Honest verification status

Built and verified in the build VM: `apksigner verify` passes, badging shows
package/version/min/target, APK contains `classes.dex` + `AndroidManifest.xml`.
**Not tested on a real phone** — install, Magisk grant, terminal `id`, and
disable/enable on a safe app must be tested on the owner's phone.
