# Changelog / تاریخچه تغییرات — LOYEN VPN

All notable releases and updates to **LOYEN VPN** are documented in this file.
تمامی نسخه‌ها، تغییرات و به‌روزرسانی‌های رسمی **LOYEN VPN** در این فایل ثبت می‌شوند.

Format based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and Semantic Versioning (`MAJOR.MINOR.PATCH`).

---

## [1.0.0] — 2026-12-20

<div dir="rtl">

### نسخه اول (انتشار اولیه)

#### اضافه شده (Added)
- رابط کاربری شیشه‌ای **Liquid Glass** با پشتیبانی کامل از فارسی (راست‌به‌چپ) و انگلیسی (چپ‌به‌راست) و فونت‌های `Vazirmatn` و `Roboto`.
- دکمه مرکزی شیشه‌ای با لوگوی لیزر-حک‌شده `L` و چهار حالت انیمیشن بهینه (`Disconnected`، `Connecting`، `Connected`، `Disconnecting`).
- نوار ناوبری شیشه‌ای قابل کشیدن بین تب‌ها با لنز بزرگ‌نمایی و فیزیک حرکت نرم.
- سیستم تم پویا با ۶ تم اختصاصی (`Obsidian Titanium`، `Arctic Glass`، `Midnight Sapphire`، `Champagne Noir`، `Nebula Violet`، `Cyber Forest`) و تنظیم مستقل رنگ اصلی، هاله، شفافیت و تاری شیشه بدون نیاز به ری‌استارت.
- مدیریت چند اشتراک با نوار پیشرفت حجم، تاریخ انقضا، دیالوگ پیش‌نمایش تایید واردکردن لینک (`Always` / `Ask` / `Never`) و اسکن `QR` از دوربین و گالری.
- مدیریت سرورها با جستجو، علاقه‌مندی‌ها، سرورهای اخیر، مرتب‌سازی بر اساس پینگ، سه چیدمان نمایش و اتصال خودکار به بهترین سرور.
- نوتیفیکیشن پایدار سرعت دانلود و آپلود هنگام اتصال (با لمس اعلان مستقیم وارد برنامه می‌شوید).
- قابلیت‌های امنیتی و حریم خصوصی اختیاری: قفل بیومتریک، جلوگیری از اسکرین‌شات (`FLAG_SECURE`)، مخفی‌سازی لینک اشتراک در رابط کاربری و لاگ‌ها و پاک‌سازی کامل داده‌های محلی.
- ویجت صفحه اصلی اندروید، هشدارهای هوشمند اتمام حجم و انقضا و دکمه پشتیبانی تلگرام `@loyen_shop_bot`.
- مستندات کامل دوزبانه، راهنمای ساخت و گزارش تست به همراه هش `SHA-256` برای فایل‌های نصبی.

#### بهبود و اصلاح شده (Changed & Fixed)
- جایگزینی تست ساده `TCP` با اندازه‌گیری پینگ واقعی از داخل هسته `Xray` (`RealPingWorkerService`) شامل دست‌دهی `TLS` و `Reality`.
- بهینه‌سازی رندر کارت‌های شیشه‌ای برای اسکرول روان و مصرف باتری کمتر.
- حذف اسپلش سنگین ویدیویی و جایگزینی آن با شروع مینیمال `1.2` ثانیه‌ای لوگوی حک‌شده `L`.
- اصلاح تراز دکمه افزودن (`+`) و منوی شیشه‌ای آن.

#### امنیت (Security)
- بدون بک‌اند اختصاصی، بدون ردیابی و بدون آنالیتیکس.
- امضای دیجیتال فایل‌های نصبی رسمی با کلید خصوصی خارج از مخزن گیت.

</div>

---

<div dir="ltr">

### English Release Notes — v1.0.0

#### Added
- **Liquid Glass UI** built on `2dust/v2rayNG` (`2.4.7`, `GPL-3.0`), `AndroidLibXrayLite` (`v26.12.11`), and `hev-socks5-tunnel`, with full Persian (`RTL`) and English (`LTR`) support using `Vazirmatn` and `Roboto`.
- **Laser-Etched Crystal Core** central connection button with four GPU-efficient animated states (`Disconnected`, `Connecting`, `Connected`, `Disconnecting`).
- **Draggable Liquid Glass Dock** with press-zoom magnifying lens and spring physics.
- **6 Dynamic Themes** applied instantly with zero restart, plus independent controls for Accent color, Orb Glow, Glass Opacity, and Blur Radius.
- **Multi-Subscription Management** with usage progress bars, expiry tracking, configurable import confirmation (`Always` / `Ask` / `Never`), and Camera/Gallery QR scanning.
- **Smart Server Management** with search, favorites, recent servers, latency sorting, three layouts (`Hybrid`, `Compact`, `Grid`), and Auto-Connect best server.
- **Persistent Foreground Speed Notification** showing live `↓ / ↑` speeds while connected; tap to open the app.
- **Optional Privacy & Security**: Biometric lock, `FLAG_SECURE` screenshot blocking, masked subscription URLs, and local data wipe.
- **Android Home Widget**, deduplicated low-traffic/expiry alerts, and Telegram support (`@loyen_shop_bot`).

#### Changed & Fixed
- Switched server latency measurement to real outbound Xray delay (`RealPingWorkerService`) including `TLS` / `Reality` handshakes.
- Optimized scrolling glass cards with lightweight Fresnel rendering for smoother performance and lower battery usage.
- Replaced heavy video splash with a minimal `1.2s` laser-etched `L` launch glow.
- Fixed circular `+` button padding and floating menu alignment.

#### Security
- Zero analytics, zero tracking, zero proprietary backend servers.
- Official release APKs are digitally signed offline and verified via `SHA-256` checksums in [TESTING_REPORT.md](./TESTING_REPORT.md).

### Deliverable Checksums (`SHA-256`)
- `LOYEN-VPN_1.0.0_release_arm64-v8a.apk` (`34.4 MB`): `98ACB4A00D190E6A85F605C058696BBA7BB59FDA78B0DFFA69597CFDBA64B76E`
- `LOYEN-VPN_1.0.0_release_universal.apk` (`73.3 MB`): `8B1C85FE436CFC0EB1A56EEB08D8DF2CCCEDD11507B830D7AED9258D97467FA8`

</div>
