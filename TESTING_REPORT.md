# LOYEN VPN — Testing & Verification Report

Date: 2026-12-20
Version: `1.0.0` (`versionCode=4000100`, `applicationId=com.loyen.vpn`)
Base Foundation: `2dust/v2rayNG` commit `c149b06` (`2.4.7`), `AndroidLibXrayLite` `v26.12.11`, `hev-socks5-tunnel` `74a76b9`

## 1. Verified Checks (Passed)
| Check | Result | Details |
| --- | --- | --- |
| Native `hev-socks5-tunnel` build (`NDK r30`) | **PASS** | Built `libhev-socks5-tunnel.so` and `libhevsockstun.so` for all 4 ABIs (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`). |
| `LoyenHelpersTest` (JUnit 5) | **PASS (6/6)** | `detectCountryCode`, `formatBytes/Speed`, `formatDuration`, `remainingDays`, `maskUrl`, `LoyenThemePreset` & `LoyenImportConfirmMode` fallbacks (`0` failures, `0` skipped). |
| Full Android Unit Test Suite (`:app:testPlaystoreDebugUnitTest`) | **235 / 239 PASS** | Only 4 failures are pre-existing upstream `RootProcessRunnerTest` tests invoking POSIX `sh -c "sleep 5"` on Windows host. |
| `:app:assemblePlaystoreDebug` (`arm64-v8a`) | **PASS** | Built cleanly (`LOYEN-VPN_1.0.0_debug_arm64-v8a.apk`, `44.2 MB`). |
| `:app:assemblePlaystoreRelease` + `lintVitalPlaystoreRelease` | **PASS** | Zero lint-vital errors; built signed `arm64-v8a` (`34.4 MB`) and `universal` (`73.3 MB`). |
| `apksigner verify` (V2 Signer) | **PASS** | All 3 APKs verified (`debug` SHA-256 `67538c2d...`; `release` SHA-256 `6294a94c...`). |
| `aapt2 dump badging` | **PASS** | Confirmed `com.loyen.vpn`, label `LOYEN VPN`, `targetSdkVersion=37`, and all expected native ABIs. |

## 2. Deliverable APK Checksums (SHA-256)
- `releases/LOYEN-VPN_1.0.0_debug_arm64-v8a.apk` (`44.2 MB`): `5127F2D8704C85DDB1315706BCAE25FCBE72270D6232013579CF9AADA4902B2A`
- `releases/LOYEN-VPN_1.0.0_release_arm64-v8a.apk` (`34.4 MB`): `98ACB4A00D190E6A85F605C058696BBA7BB59FDA78B0DFFA69597CFDBA64B76E`
- `releases/LOYEN-VPN_1.0.0_release_universal.apk` (`73.3 MB`): `8B1C85FE436CFC0EB1A56EEB08D8DF2CCCEDD11507B830D7AED9258D97467FA8`

## 3. Not Run (Requires Physical Android Device or Emulator)
No Android phone or emulator is currently attached to this workstation (`adb` device list unavailable). Before public release, test these scenarios on a real Android device (ideally both Android 13+ for AGSL `backdrop` lensing and Android 10–12 for Fresnel fallback):
- Cold launch -> minimal laser-etched `L` splash glow -> clean fade into Home with no logo overlap.
- Home `+` circular button & RTL/LTR floating glass menu alignment & outside-tap dismissal.
- Dragging & press-zooming the iOS 27 Liquid Glass bottom tab bar across all 4 tabs in both Persian (RTL) and English (LTR).
- Real VPN tunnel establish/disconnect (`VpnService` permission prompt, `VLESS` / `VMess` / `Trojan` / `Shadowsocks`), live `TrafficStats` speed, real ping test, Auto-Connect best server, and real public IP fetch.
- Subscription import (`3x-ui` / `Marzban` / `Remnawave` headers), confirmation dialog (`Always` / `Ask` / `Never`), Camera QR & Gallery QR decoding.
- Biometric prompt lock, `FLAG_SECURE` screenshot blocking, notification permissions (Android 13+), and Home Screen widget toggle/open.
- Support button (`@loyen_shop_bot`) with Telegram installed and uninstalled fallback.
- Battery/frame-rate profiling on a mid-range device (with `Galaxy & Liquid Motion` toggle on vs off).
