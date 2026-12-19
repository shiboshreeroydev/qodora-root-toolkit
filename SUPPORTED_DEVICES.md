# Supported Devices — Qodora Root Toolkit v1.1.0 "Universal Phone Support"

**Developed by Shiboshree Roy — Qodora Software Solution Service Ltd.**

## Universal rule

One APK works on **every Android 8.0 (API 26) or newer phone, all brands**:

- **No native code:** the APK contains no `.so` libraries (universal dex), so the
  same file runs on ARM64, ARM32 and x86/x86_64 — Snapdragon, MediaTek, Exynos,
  Google Tensor, Kirin, Unisoc, etc.
- **No Google Play Services dependency:** sideloads and runs on Huawei/Honor and
  other no-GMS phones.
- **Non-root features** (device info, passive root check, app list, shell
  terminal, APK extraction, report export) work on every supported phone.
- **Root features** (root terminal, force-stop/disable/enable/clear-cache,
  reboot options) additionally need the phone to be **already rooted**
  (e.g. Magisk) and your grant at the system `su` prompt — on any brand.
  **This app does not root any phone** and contains no exploit or bypass.
- **Apple iPhone / iOS is NOT supported.** An APK is Android-only and cannot run
  on iPhone 11–17 or any iOS device. There is no iOS version of this app.

## Supported brands & example models

Examples only — any other Android 8.0+ model from these or other brands is
equally supported. All models below shipped with Android 8.1+ (most far newer),
so `minSdk 26` covers every one of them.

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

## Brand notes (honest limits — no rooting instructions)

- **Samsung:** rooting trips the Knox warranty bit permanently; Knox/Secure
  Folder and some banking features may stop working, warranty may be refused.
- **Xiaomi / Redmi / POCO:** bootloader unlocking is account- and wait-based,
  and HyperOS-era rules are stricter; availability varies by model/region.
- **OPPO / Realme / OnePlus:** official bootloader unlock and root availability
  vary a lot by model, region and carrier; some models cannot be unlocked.
- **Vivo / iQOO:** many models have no official bootloader unlock, so root may
  simply be unavailable — non-root features still work.
- **Huawei / Honor:** newer Huawei models generally have no official bootloader
  unlock. Many Huawei phones ship without Google Play Services — this app needs
  none and sideloads fine.
- **Google Pixel:** generally the most open Magisk ecosystem, but root is still
  entirely at your own risk.
- **Motorola / Nokia / Sony / ASUS / Nothing / Tecno / Infinix:** unlock/root
  availability varies by exact model and carrier. Chipset brand does not affect
  this APK (no native code).
- **Carrier-locked or company-managed (MDM) phones** may block sideloading or
  root regardless of brand. Root features depend on the root already present on
  the phone, not on this list.

## Compatibility audit (v1.1.0)

- `minSdk 26 / targetSdk 34`, no native `.so`, no AndroidX, no GMS.
- Newer APIs are runtime-guarded: MediaStore Downloads (API 29+) is only touched
  on Android 10+; Android 8/9 uses the legacy storage permission with an
  app-folder fallback, so APK extraction and report export work on Android 8.0+
  on every brand. Everything else used is API 26 or older
  (`Build.VERSION.SECURITY_PATCH` 23, `SUPPORTED_ABIS` 21, `StatFs` totals 18,
  `Process.waitFor(timeout)`/`destroyForcibly` 26).
- Not tested on a physical phone — install/root test on the owner's phone is
  still pending.
