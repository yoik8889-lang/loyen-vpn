# LOYEN VPN — Build, Dependencies & Future Update Guide

## Project Structure
- Android project: `<repo-root>/V2rayNG`
- Upstream foundation: `https://github.com/2dust/v2rayNG` (commit `c149b06`, version `2.4.7`)
- Native cores:
  - `V2rayNG/app/libs/libv2ray.aar` (`2dust/AndroidLibXrayLite` tag `v26.12.11`, Xray-core)
  - `V2rayNG/app/libs/<abi>/libhev-socks5-tunnel.so` & `libhevsockstun.so` (`hev-socks5-tunnel` commit `74a76b9`)
- LOYEN UI & Brand package: `V2rayNG/app/src/main/java/com/v2ray/ang/ui/loyen/`
- Design System rules: `design-system/MASTER.md`
- Application ID: `com.loyen.vpn` (coexists side-by-side with `v2rayNG`; internal JNI namespace stays `com.v2ray.ang`)

## Toolchain Requirements
- **JDK**: Temurin OpenJDK `21` (`<JAVA_HOME>`)
- **Android SDK**: `<ANDROID_SDK>`
  - `cmdline-tools;latest` (`14742923`)
  - `platform-tools`
  - `build-tools;37.0.0`
  - `platforms;android-37.2` (required by `io.github.kyant0:backdrop:2.0.2`)
  - `ndk;30.0.16248370`
- **Gradle**: `9.9.4` via `gradlew.bat` / `./gradlew`

## Added Dependencies (in `V2rayNG/gradle/libs.versions.toml`)
- `io.github.kyant0:backdrop:2.0.2` (Apache-2.0) — iOS 26/27 AGSL Liquid Glass lensing & chromatic dispersion
- `io.github.kyant0:shapes:1.2.1` (Apache-2.0) — continuous Apple Capsule/squircle geometry
- `androidx.biometric:biometric:1.4.0` (Apache-2.0) — optional biometric/device-credential lock
- Bundled fonts in `res/font/`: `Vazirmatn` (`Regular`, `Medium`, `SemiBold`, `Bold`, SIL OFL 1.1)

## Build Commands (Windows PowerShell)
```powershell
$env:JAVA_HOME = '<JAVA_HOME>'
$env:ANDROID_HOME = '<ANDROID_SDK>'
$env:ANDROID_SDK_ROOT = '<ANDROID_SDK>'
$env:PATH = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:PATH"
Set-Location '<repo-root>\V2rayNG'

# Unit tests
.\gradlew.bat :app:testPlaystoreDebugUnitTest "-PABI_FILTERS=arm64-v8a" "-PNDK_VERSION=30.0.16248370"

# Debug APK (arm64-v8a)
.\gradlew.bat :app:assemblePlaystoreDebug "-PABI_FILTERS=arm64-v8a" "-PNDK_VERSION=30.0.16248370"

# Release APKs (splits + universal)
.\gradlew.bat :app:assemblePlaystoreRelease "-PNDK_VERSION=30.0.16248370" `
  "-Pandroid.injected.signing.store.file=<path-to-your-keystore.jks>" `
  "-Pandroid.injected.signing.store.password=<store-password>" `
  "-Pandroid.injected.signing.key.alias=<alias>" `
  "-Pandroid.injected.signing.key.password=<key-password>"
```

## Security Note About the Release Keystore
Keep your release keystore (`.jks`) and signing passwords strictly outside version control (ignored via `.gitignore`). Back up your keystore safely before publishing updates. Never commit `.jks` files or passwords to Git.

## Updating Upstream `v2rayNG` / Xray Core in the Future
1. Because LOYEN's UI lives under `ui/loyen/` and core/service infrastructure (`core/`, `service/`, `fmt/`, `handler/`) is preserved cleanly, upstream merges stay minimal:
   ```powershell
   git fetch upstream master
   git merge upstream/master
   ```
2. Update `AndroidLibXrayLite` by downloading the matching `libv2ray.aar` from `https://github.com/2dust/AndroidLibXrayLite/releases` into `V2rayNG/app/libs/libv2ray.aar`.
3. Rebuild `hev-socks5-tunnel` only when its submodule commit changes (via `ndk-build` or `compile-hevtun.sh`).
4. Check `MainActivity.kt`, `AndroidManifest.xml`, `WidgetProvider.kt`, `app/build.gradle.kts`, and `gradle/libs.versions.toml` after merging upstream.

## Windows Expansion Notes
Design tokens (`LoyenThemePreset`), pure parsing/formatting helpers (`LoyenDataHelpers`), and URL redaction (`LoyenSecurityManager.maskUrl`) are intentionally decoupled from Android UI views so they can be mirrored cleanly in a future Windows desktop client.
