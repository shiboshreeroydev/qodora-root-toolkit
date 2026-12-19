# Qodora Root Toolkit v1.1.1 — Compatibility Test Report

**Date:** 2026-12-20 · **APK:** `QodoraRootToolkit-1.1.1.apk` (123,713 bytes)
**SHA-256:** `ba4b94ecf0e1eedbb31d0f85b1ad0d6b74e56e1b7e324005cdf0f43deb58546f`
**Package:** `com.qodora.roottoolkit` v1.1.1 (versionCode 3)

## Summary

| Result | Count |
|---|---|
| Brands tested (matrix) | 18 (17 Android + Apple) |
| Model entries in matrix | 77 |
| Android models INSTALL-COMPATIBLE (launch API ≥ 26) | **70 / 70** |
| Apple iPhone models NOT SUPPORTED (iOS cannot install APK) | **7 / 7** (iPhone 11–17) |
| APK structure checks passed | 8 / 8 |
| API-compatibility audit | PASS (1 guarded API-29 area, see §2) |
| Google Play Services / Firebase dependency | **None** (Huawei/Honor-safe) |
| Brand-specific SDK/API dependency | **None** |
| Physical phones actually run | **0 — not tested on real hardware (see §4)** |

"INSTALL-COMPATIBLE" means: the phone's launch Android version meets the APK's
`minSdkVersion 26` (Android 8.0), the APK is ABI-universal, needs no GMS and no
brand SDK, so Android's package installer should accept it on that model.
It does **not** mean the app was physically installed on that model.
Root features on every brand additionally require the phone to be **already
rooted** (Magisk/KernelSU/APatch grant). This app does not root any phone.

## 1. APK structure evidence (real command output)

| # | Test | Command | Result |
|---|---|---|---|
| 1 | Signature | `apksigner verify --verbose` | **Verifies** — v2 ✓, v3 ✓, 1 signer (CN=Android Debug, O=Qodora, C=BD; cert SHA-256 `17d09024…d3567`, same signer as v1.1.0 → in-place update) |
| 2 | Package/SDK | `aapt2 dump badging` | `com.qodora.roottoolkit` versionCode 3, versionName 1.1.1, `sdkVersion:'26'`, `targetSdkVersion:'34'`, label "Qodora Root Toolkit", launchable `MainActivity` |
| 3 | Permissions | `aapt2 dump permissions` | Only `QUERY_ALL_PACKAGES` + `WRITE_EXTERNAL_STORAGE maxSdkVersion=28` (implied READ ≤28). No internet, no contacts/SMS/location |
| 4 | Manifest | `aapt2 dump xmltree AndroidManifest.xml` | minSdk 26 / targetSdk 34; `MainActivity exported=true` with MAIN+LAUNCHER; `allowBackup=false`, `supportsRtl=true`; **no `<uses-feature>` hardware requirement** (only implied `faketouch` default) → no camera/NFC/etc. gate blocking install on any model |
| 5 | ABI universality | `unzip -l` | 11 files, `classes.dex` 67,024 bytes, **zero `lib/*.so`** → pure dex, runs on ARM64, ARM32, x86, x86_64 (covers every listed phone + emulators) |
| 6 | Icons/densities | `unzip -l` + badging | Launcher icons at 160/240/320/480/640 dpi (mdpi→xxxhdpi), `supports-any-density:'true'`, screens small→xlarge (foldables incl. Z Fold 6) |
| 7 | Alignment | `zipalign -c -v 4` | "Verification succesful" |
| 8 | Hash/size | `sha256sum`, `stat` | 123,713 bytes, SHA-256 above |

Environment check (why no emulator/device run): `/dev/kvm` absent, ~309 MiB RAM
available, `adb devices` → empty list. A software-emulated Android without
hardware acceleration is not a meaningful brand test and was not attempted.

## 2. API compatibility audit (MainActivity.java, 1,286 lines)

Imports are framework-only (`android.app/content/graphics/net/os/provider/text/
view/widget` + `java.*`). No AndroidX, no third-party libraries.

**APIs newer than API 26 — all guarded:**

| API (added) | Where | Guard / fallback |
|---|---|---|
| `MediaStore.Downloads`, `RELATIVE_PATH` (API 29) | lines 991–995 | Only inside `if (SDK_INT >= 29)` (line 988); try/catch falls back to app-specific folder on any OEM/MediaStore failure |
| Legacy public-Download write (API 26–28 path) | lines 1005–1017 | `else if` branch, only when `WRITE_EXTERNAL_STORAGE` granted; permission requested at lines 968–976 only when `SDK_INT < 29`; denied → app-folder fallback |
| `QUERY_ALL_PACKAGES` permission (API 30) | Manifest | Unknown permission string is ignored on API 26–29; app-list still works there via `getInstalledApplications` |

**APIs at/below API 26 (no guard needed):** `Process.waitFor(timeout)` +
`destroyForcibly()` (26, lines 349–351), `Build.VERSION.SECURITY_PATCH` (23,
line 454), `Build.SUPPORTED_ABIS` (21, lines 459/1146),
`checkSelfPermission`/`requestPermissions` (23), `StatFs`, `BatteryManager`,
`getInstalledApplications(GET_META_DATA)`, `getPackageInfo(pkg, 0)` (legacy
flags form, valid on all versions), `Environment.getExternalStoragePublicDirectory`
(deprecated later but present since API 8, only used on the ≤28 branch).

**Google Play Services / Firebase:** grep for `gms|firebase|play.services`
finds **no imports and no API use** — only a runtime presence check
`packageInstalled("com.google.android.gms")` (line 1148) for display, plus
explanatory text. → Installs and runs on Huawei/Honor phones without GMS.

**Brand-specific APIs:** grep for Knox/Samsung/MIUI/ColorOS/EMUI SDKs finds
**none**. Brand strings appear only as (a) critical-package blocklist entries
(e.g. `com.sec.android.app.launcher`, `com.miui.home`, `com.coloros.launcher`,
`com.bbk.launcher2`, `com.hihonor.android.launcher`, lines 93–98) and
(b) informational text in the Phone Support tab. → No OEM SDK can block install.

**Shell commands used** (all standard Android/toybox, present across One UI,
HyperOS/MIUI, ColorOS, Funtouch, Realme UI, OxygenOS, Pixel, EMUI, My UX,
HiOS, XOS, MagicOS, Xperia UI, ROG UI, Nothing OS):
`su -c` / `sh -c` (lines 332–333), `id`, `which su`, `ls -l` su paths,
`getenforce`, `getprop`, `df -h`, `free -m`, `pm list packages`,
`cat /proc/meminfo`, `uptime`, `cat /system/etc/hosts`,
`cat /system/build.prop`, `am force-stop`, `pm disable-user --user 0`,
`pm enable`, `reboot [recovery|bootloader]`. Root commands only run after
user tap + system `su` grant prompt; failures are shown honestly.
Su/Magisk/KernelSU/APatch detection paths checked: `/system/bin/su`,
`/system/xbin/su`, `/sbin/su`, `/su/bin/su`, `/system/su`,
`/data/adb/magisk/magisk`, `/sbin/.magisk`, `/data/adb/ksu`, `/data/adb/ap`
(lines 380–382, 570–572).

Residual risk (honest): the API-29 `MediaStore.Downloads` reference sits in a
guarded branch of the same method; ART resolves classes lazily so this is the
standard pattern, but it has not been physically executed on an Android 8/9
device. The 5-minute checklist in §5 covers this on a real old phone.

## 3. Per-brand / per-model matrix

Launch Android = version the model shipped with (updates only raise it, so
install-compatibility can only improve). "Approx" = from memory, verify before
quoting commercially. Root note applies to **every** Android row: non-root
features work as-is; root features need the phone already rooted + grant.

### Samsung — install-compatible 6/6

| Model | Launch Android (API) | Verdict |
|---|---|---|
| Galaxy S24 | 14 (34) | ✅ INSTALL-COMPATIBLE |
| Galaxy S25 | 15 (35) | ✅ INSTALL-COMPATIBLE |
| Galaxy A15 | 14 (34) | ✅ INSTALL-COMPATIBLE |
| Galaxy A55 | 14 (34) | ✅ INSTALL-COMPATIBLE |
| Galaxy M15 | 14 (34) | ✅ INSTALL-COMPATIBLE |
| Galaxy Z Fold 6 | 14 (34) | ✅ INSTALL-COMPATIBLE (any-density/xlarge screens declared) |

Root caveat: rooting trips Knox warranty bit permanently; Secure Folder/Knox
features lost. Carrier-locked variants may block bootloader unlock.

### Xiaomi — 4/4

| Model | Launch Android (API) | Verdict |
|---|---|---|
| Redmi Note 13 | 13 (33) | ✅ |
| Redmi Note 14 | 14 (34) | ✅ |
| Xiaomi 14 | 14 (34) | ✅ |
| Xiaomi 15 | 15 (35) | ✅ |

Root caveat: bootloader unlock requires Xiaomi account + waiting period;
HyperOS rules vary by region.

### Redmi — 6/6

| Model | Launch Android (API) | Verdict |
|---|---|---|
| Redmi 9A | 10 (29) | ✅ |
| Redmi 10 | 11 (30) | ✅ |
| Redmi 12 | 13 (33) | ✅ |
| Redmi 13C | 13 (33) | ✅ |
| Redmi Note 12 | 12 (31) | ✅ |
| Redmi Note 13 | 13 (33) | ✅ (also listed under Xiaomi) |

Root caveat: same Xiaomi unlock wait.

### OPPO — 5/5

| Model | Launch Android (API) | Verdict |
|---|---|---|
| A18 | 13 (33) | ✅ |
| A38 | 13 (33) | ✅ |
| A58 | 13 (33) | ✅ |
| Reno 11 | 14 (34) | ✅ |
| Reno 12 | 14 (34) | ✅ |

Root caveat: bootloader unlock availability varies by model/region; many
budget OPPO models cannot be officially unlocked (app still installs; root
features simply stay unavailable).

### Vivo — 5/5

| Model | Launch Android (API) | Verdict |
|---|---|---|
| Y17s | 13 (33) | ✅ |
| Y27 | 13 (33) | ✅ |
| Y28 | 14 (34) | ✅ |
| V30 | 14 (34) | ✅ |
| V40 | 14 (34) | ✅ |

Root caveat: Vivo generally does not offer official bootloader unlock;
root features may be unavailable — non-root features unaffected.

### Realme — 5/5

| Model | Launch Android (API) | Verdict |
|---|---|---|
| C53 | 13 (33) | ✅ |
| C55 | 13 (33) | ✅ |
| C67 | 14 (34) | ✅ |
| 11 Pro | 13 (33) | ✅ |
| 12 Pro | 14 (34) | ✅ |

Root caveat: unlock (in-depth test) availability varies by model/region.

### OnePlus — 4/4

| Model | Launch Android (API) | Verdict |
|---|---|---|
| Nord CE 3 | 13 (33) | ✅ |
| Nord 4 | 14 (34) | ✅ |
| OnePlus 12 | 14 (34) | ✅ |
| OnePlus 13 | 15 (35) | ✅ |

Root caveat: generally unlock-friendly; carrier variants may differ.

### Google Pixel — 5/5

| Model | Launch Android (API) | Verdict |
|---|---|---|
| Pixel 6 | 12 (31) | ✅ |
| Pixel 7 | 13 (33) | ✅ |
| Pixel 8 | 14 (34) | ✅ |
| Pixel 9 | 14 (34) | ✅ |
| Pixel 10 | 16 (36) | ✅ (listed by user; verdict by its Android version) |

Root caveat: easiest Magisk ecosystem; carrier-locked Pixels may block unlock.

### Huawei — 4/4

| Model | Launch Android (API) | Verdict |
|---|---|---|
| P30 | 9 (28) | ✅ (has GMS) |
| P40 | 10 (29) | ✅ (no GMS — app needs none) |
| Pura 70 | EMUI 14.2 (approx, Android-based ≥12) | ✅ approx |
| Nova 12 | EMUI 14 (approx, Android-based ≥12) | ✅ approx |

Root caveat: Huawei stopped providing bootloader unlock codes; most units
cannot be rooted — app installs and non-root features work; sideload APK
directly (no Play Store needed). HarmonyOS NEXT (non-Android) devices would
NOT be compatible — none of the listed models ship it globally.

### Motorola — 3/3

| Model | Launch Android (API) | Verdict |
|---|---|---|
| Moto G54 | 13 (33) | ✅ |
| Moto G84 | 13 (33) | ✅ |
| Edge 50 | 14 (34) | ✅ |

Root caveat: official unlock for many models; carrier variants excluded.

### Nokia — 3/3

| Model | Launch Android (API) | Verdict |
|---|---|---|
| G42 | 13 (33) | ✅ |
| G60 | 12 (31) | ✅ |
| C32 | 13 (33) | ✅ |

Root caveat: HMD generally does not offer official unlock.

### Tecno — 4/4

| Model | Launch Android (API) | Verdict |
|---|---|---|
| Spark 20 | 13 (33) | ✅ |
| Spark 30 | 14 (34) | ✅ |
| Camon 30 | 14 (34) | ✅ |
| Phantom (series, generic) | 12+ (31+) approx | ✅ approx — specific model needed for exact API |

Root caveat: unlock support varies; MediaTek-based models differ from Unisoc.

### Infinix — 4/4

| Model | Launch Android (API) | Verdict |
|---|---|---|
| Hot 40 | 13 (33) | ✅ |
| Hot 50 | 14 (34) | ✅ |
| Note 40 | 14 (34) | ✅ |
| Zero 40 | 14 (34) | ✅ |

Root caveat: unlock support varies by model.

### Honor — 4/4

| Model | Launch Android (API) | Verdict |
|---|---|---|
| X7b | 13 (33) | ✅ |
| X9b | 13 (33) | ✅ |
| Honor 200 | 14 (34) | ✅ |
| Magic 6 | 14 (34) | ✅ |

Root caveat: Honor unlock availability limited; global models include GMS,
app does not require it.

### Sony — 3/3

| Model | Launch Android (API) | Verdict |
|---|---|---|
| Xperia 1 | 9 (28) | ✅ |
| Xperia 5 | 9 (28) | ✅ |
| Xperia 10 | 9 (28) | ✅ |

Root caveat: official unlock for many Xperia models (DRM keys lost on older
models); carrier variants may be locked. Newer Xperia 1/5/10 generations
ship newer Android — also compatible.

### ASUS — 2/2

| Model | Launch Android (API) | Verdict |
|---|---|---|
| ROG Phone (series, generic) | 8.1 (27) first gen → newer | ✅ approx — every ROG Phone generation ≥ API 27 |
| Zenfone (series, generic) | 8.0 (26) Zenfone 5 era → newer | ✅ approx — Zenfone 5 and later meet minSdk; pre-2018 Zenfones (Android ≤7) would NOT |

Root caveat: ASUS unlock tool availability has varied over time.

### Nothing — 3/3

| Model | Launch Android (API) | Verdict |
|---|---|---|
| Phone (1) | 12 (31) | ✅ |
| Phone (2) | 13 (33) | ✅ |
| Phone (3) | 15 (35) | ✅ (listed by user; verdict by its Android version) |

Root caveat: generally unlock-friendly.

### Apple — 0/7 NOT SUPPORTED

| Model | Launch Android (API) | Verdict |
|---|---|---|
| iPhone 11, 12, 13, 14, 15, 16, 17 | iOS | ❌ NOT SUPPORTED — iOS cannot install APK files; no iOS version of this app exists. Jailbreaking is out of scope. |

## 4. What was NOT tested (honest limits)

- **No physical phone was tested.** Install, first launch, Phone Support
  verdict, Magisk grant (`uid=0`), root terminal, app disable/enable, and
  export were not executed on any real Samsung/Xiaomi/etc. device.
- **No emulator run:** this VM has no `/dev/kvm`, ~309 MiB free RAM, and no
  adb device attached. 17-brand physical testing requires real devices or a
  device lab (e.g. Firebase Test Lab / BrowserStack) — not available here.
- Launch-Android versions in §3 are from knowledge; rows marked "approx"
  (Huawei Pura 70/Nova 12 EMUI mapping, Tecno Phantom generic, ASUS generic
  series) should be re-verified before commercial claims. All are far above
  API 26, so the verdict does not hinge on the exact number.
- OEM skins can still surprise: aggressive battery managers, `pm` behaviour
  differences, or `su` prompt UX differ per brand. The app surfaces real
  command errors instead of faking success, but only real-device testing
  proves each skin.
- Debug-signed build: Play Protect / unknown-sources prompt expected on
  every brand; some OEMs (Xiaomi, Vivo, OPPO) show extra install warnings.

## 5. Five-minute manual test checklist (per phone, for Devil/testers)

1. Copy `QodoraRootToolkit-1.1.1.apk` to the phone; tap it; allow
   "install unknown apps" for the file manager; Play Protect → Install anyway.
   ✅ Pass: installs without "app not compatible" / parse error.
2. Open the app. ✅ Pass: dashboard shows correct brand/model/Android/API,
   battery, RAM, storage; no crash.
3. Phone Support tab. ✅ Pass: shows SUPPORTED + correct device + brand note.
4. Root Check → Request Root. Rooted phone: grant in Magisk →
   ✅ badge ROOTED and `uid=0(root)`. Non-rooted: ✅ honest "Not rooted /
   denied" message, no crash, no fake success.
5. Terminal: run `id` as shell, then (rooted only) as ROOT.
   ✅ Pass: real output + exit code shown.
6. Apps tab: search works; open a safe user app's actions; (rooted only)
   disable then re-enable a safe user app. ✅ Pass: state changes and reverses;
   critical packages (SystemUI/Settings/launcher) refuse disable.
7. System Tools: view hosts + getprop; export report.
   ✅ Pass: `.txt` appears in `Download/QodoraRootToolkit/` (or app folder
   message on Android 8/9 without permission).
8. Record: phone model, Android version, rooted Y/N + root manager,
   pass/fail per step, screenshot of any error. Send back for fixes.

*Report generated from real command output on 2026-12-20. No APK changes made.*
