# Open-Source Notices & Licenses — LOYEN VPN

LOYEN VPN is a modified derivative work based on **v2rayNG** (`https://github.com/2dust/v2rayNG`, commit `c149b06`, version `2.4.7`), copyright by **2dust and contributors**.

## Primary License: GNU General Public License v3.0 (GPL-3.0)
The full text of GPL-3.0 is preserved in [`LICENSE`](./LICENSE).
Under GPL-3.0:
- Copyright notices and attribution to the original authors are retained.
- Modified files are visibly documented (LOYEN VPN additions live primarily under `V2rayNG/app/src/main/java/com/v2ray/ang/ui/loyen/` alongside branding, manifest, widget, and Gradle configuration changes made on 2026-12-20).
- The entire combined work is distributed under GPL-3.0. If you distribute the compiled APK publicly, you must also make the Corresponding Source code available under GPL-3.0.

## Key Third-Party Components
| Component | Source / Author | License | Purpose |
| --- | --- | --- | --- |
| v2rayNG | https://github.com/2dust/v2rayNG | GPL-3.0 | VPN architecture, Xray integration, subscriptions, protocols |
| Xray-core / AndroidLibXrayLite | https://github.com/2dust/AndroidLibXrayLite | MPL-2.0 / GPL-3.0 | Core proxy engine (`libv2ray.aar` v26.12.11) |
| hev-socks5-tunnel | https://github.com/heiher/hev-socks5-tunnel | MIT | Native TUN packet routing |
| AndroidLiquidGlass (Backdrop & Shapes) | https://github.com/Kyant0/AndroidLiquidGlass | Apache-2.0 | AGSL Liquid Glass optics, lensing & spring drag components |
| Vazirmatn Font | https://github.com/rastikerdar/vazirmatn | SIL OFL 1.1 | Persian typography (Regular/Medium/SemiBold/Bold) |
| Jetpack Compose / AndroidX / Biometric | Google / AOSP | Apache-2.0 | UI framework, lifecycle, biometric lock |
| OkHttp / Gson / CameraX / ZXing / MMKV / Coil | Respective authors | Apache-2.0 / BSD-3 | Networking, JSON, QR scanning, storage |
| ui-ux-pro-max-skill (design guidance only) | https://github.com/nextlevelbuilder/ui-ux-pro-max-skill | Reference only | UX/RTL checklist consulted during design |
| mobile-app-ui-design (design guidance only) | https://github.com/ceorkm/mobile-app-ui-design | Reference only | Spacing & thumb-zone guidelines |
