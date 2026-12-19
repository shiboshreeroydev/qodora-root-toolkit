# Qodora Root Toolkit v1.0.0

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
6. **About** — developer credit and the honest limits above, in-app.

**Without root** the app still works for: device info, passive root check,
app list + search, Open/App Info, shell terminal, hosts/getprop view,
APK extraction, report export. Root-only actions fail honestly with the
real `su` error shown.

## Install (English)

1. Copy `QodoraRootToolkit-1.0.0.apk` to your phone.
2. Tap it. Android will ask to **allow install from unknown sources** for your
   file manager/browser — allow it (normal for sideloaded APKs).
3. Play Protect may warn because the APK is **debug-signed** (not from Play Store).
   Tap **Install anyway / More details → Install anyway** if you trust this build.
4. Open the app → **Root Check** → **Request Root** → grant in Magisk (your own phone only).
5. Test: Terminal → `id` → Run as ROOT → you should see `uid=0(root)`.

## ইনস্টল গাইড (বাংলা, সংক্ষেপে)

1. `QodoraRootToolkit-1.0.0.apk` ফাইলটি নিজের ফোনে কপি করুন।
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
(standard `android` debug password). Installable on any phone, but not a
Play Store release signature. For a public release, sign with your own
release keystore and keep it private.

## Project layout

```
qodora-root-toolkit/
  AndroidManifest.xml
  build.sh
  README.md
  res/mipmap-*/ic_launcher.png     (generated icon set)
  src/com/qodora/roottoolkit/MainActivity.java   (whole app, programmatic dark UI)
```

## Honest verification status

Built and verified in the build VM: `apksigner verify` passes, badging shows
package/version/min/target, APK contains `classes.dex` + `AndroidManifest.xml`.
**Not tested on a real phone** — install, Magisk grant, terminal `id`, and
disable/enable on a safe app must be tested on the owner's phone.
