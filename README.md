<div align="center">

![LOYEN VPN Hero Banner](./docs/images/01-hero-banner.png)

# LOYEN VPN

**کلاینت VPN مدرن، سریع و شیشه‌ای برای اندروید — طراحی Liquid Glass بر پایه Xray-core و v2rayNG**

*A modern, privacy-first Android VPN client with Liquid Glass optics, real Xray delay testing, and bilingual RTL/LTR support.*

[![Version](https://img.shields.io/badge/version-1.0.0-8DF0C8?style=flat-square&labelColor=080A0D)](https://github.com/yoik8889-lang/loyen-vpn/releases)
[![Changelog](https://img.shields.io/badge/changelog-latest-7CC4FF?style=flat-square&labelColor=080A0D)](./CHANGELOG.md)
[![License](https://img.shields.io/badge/license-GPL--3.0-D4AF37?style=flat-square&labelColor=080A0D)](./NOTICE_AND_LICENSES.md)
[![Support](https://img.shields.io/badge/Telegram-@loyen__shop__bot-5EC8FF?style=flat-square&labelColor=080A0D)](https://t.me/loyen_shop_bot)

</div>

---

<div dir="rtl">

## معرفی فارسی

**LOYEN VPN** یک کلاینت متن‌باز و سمت‌کاربر برای اندروید است که بدون تغییر در هسته‌ی اصلی و پایدار **v2rayNG** و **Xray-core**، رابط کاربری شیشه‌ای، روان و کاملاً قابل شخصی‌سازی بر پایه **Liquid Glass** ارائه می‌دهد.

- **نصب مستقل و هم‌زمان** در کنار برنامه‌های دیگر با شناسه پکیج `com.loyen.vpn`.
- **پشتیبانی کامل از فارسی و انگلیسی** با فونت‌های **Vazirmatn** و **Roboto** و چیدمان دقیق راست‌به‌چپ و چپ‌به‌راست.
- **طراحی شفاف و مینیمال** با تمرکز روی سرعت، وضوح اطلاعات و مصرف بهینه باتری.

![LOYEN VPN Home Experience](./docs/images/02-home-experience.png)

### ویژگی‌های کلیدی

- **دکمه مرکزی شیشه‌ای:** نمایش لوگوی لیزر-حک‌شده `L` در چهار حالت اتصال (قطع، در حال اتصال، متصل و در حال قطع) با افکت‌های بهینه گرافیکی.
- **نوار ناوبری شیشه‌ای (Liquid Glass):** قابل کشیدن بین تب‌ها با لنز بزرگ‌نمایی و فیزیک حرکت نرم.
- **نوتیفیکیشن پایدار سرعت:** نمایش زنده سرعت دانلود و آپلود تا زمانی که اتصال برقرار است؛ با لمس اعلان بلافاصله وارد برنامه می‌شوید.
- **پینگ واقعی هسته Xray:** اندازه‌گیری دقیق تاخیر از داخل هسته اصلی شامل دست‌دهی `TLS` و `Reality`، به همراه اتصال خودکار به بهترین سرور، جستجو، علاقه‌مندی‌ها، سرورهای اخیر، مرتب‌سازی و سه چیدمان نمایش.
- **مدیریت چند اشتراک:** نمایش حجم مصرفی و باقی‌مانده، تاریخ انقضا، نوار پیشرفت، نام‌گذاری مجدد، آپدیت خودکار پس‌زمینه، دیالوگ پیش‌نمایش تایید هنگام واردکردن لینک و اسکن `QR` با دوربین یا گالری.
- **پروتکل‌های پشتیبانی‌شده:** `VLESS`، `VMess`، `Trojan`، `Shadowsocks` و فرمت‌های اشتراک سازگار با `Xray-core`.
- **تم‌های پویا بدون نیاز به ری‌استارت:** شش تم حرفه‌ای شامل `Obsidian Titanium` (پیش‌فرض)، `Arctic Glass` (روشن)، `Midnight Sapphire`، `Champagne Noir`، `Nebula Violet` و `Cyber Forest` با امکان تغییر مستقل رنگ اصلی، هاله کهکشان، شفافیت و تاری شیشه.
- **اسپلش سریع و ویجت صفحه اصلی:** شروع مینیمال با لوگوی حک‌شده `L` و ویجت شیشه‌ای برای کنترل سریع قطع و وصل.

![LOYEN VPN 4 Connection Orb States](./docs/images/03-connection-states.png)

![LOYEN VPN Servers & Real Xray Ping](./docs/images/04-servers-real-ping.png)

![LOYEN VPN Subscriptions & QR Import](./docs/images/05-subscriptions-qr.png)

![LOYEN VPN Themes & Security](./docs/images/06-themes-security.png)

---

### امنیت، حریم خصوصی و اعتماد

امنیت در **LOYEN VPN** فقط یک شعار نیست؛ معماری برنامه طوری ساخته شده که کنترل کامل داده‌ها فقط دست خود شما باشد:

- **کاملاً سمت کاربر (Client-Side):** هیچ سرور یا بک‌اند مرکزی وجود ندارد؛ اطلاعات، کانفیگ‌ها و لینک‌های اشتراک شما هرگز به سرور ثالث ارسال نمی‌شوند.
- **صفر آنالیتیکس و صفر ردیابی:** هیچ ابزار تبلیغاتی، آمارگیر یا ردیاب رفتاری داخل برنامه قرار داده نشده است.
- **امنیت اختیاری در تنظیمات:** قفل بیومتریک (اثر انگشت / چهره)، جلوگیری از اسکرین‌شات در صفحات حساس (`FLAG_SECURE`)، مخفی‌سازی لینک‌های اشتراک در رابط کاربری و لاگ‌ها و امکان پاک‌سازی کامل داده‌های محلی.
- **شفافیت متن‌باز و بررسی اصالت فایل:** کد پروژه تحت مجوز `GPL-3.0` شفاف و قابل بررسی است و فایل‌های نصبی رسمی با کلید اختصاصی امضا شده و هش `SHA-256` آن‌ها در گزارش تست منتشر می‌شود.

![LOYEN VPN Privacy, Notification & Widget](./docs/images/07-privacy-widget.png)

![LOYEN VPN Minimal Splash & Telegram Support](./docs/images/08-splash-support.png)

---

### نسخه‌ها، آپدیت‌ها و تغییرات

برای مشاهده لیست کامل نسخه‌ها، تغییرات جدید، رفع باگ‌ها و دانلود آخرین فایل نصبی:

- صفحه ریلیزها: [GitHub Releases](https://github.com/yoik8889-lang/loyen-vpn/releases)
- تاریخچه کامل تغییرات: [CHANGELOG.md](./CHANGELOG.md)

### راهنمای انتخاب فایل نصبی

| فایل | معماری | پیشنهاد استفاده |
| --- | --- | --- |
| `LOYEN-VPN_1.0.0_release_arm64-v8a.apk` | `arm64-v8a` | پیشنهادی برای اکثر گوشی‌های اندرویدی جدید (حجم کمتر) |
| `LOYEN-VPN_1.0.0_release_universal.apk` | `Universal` | گوشی‌های قدیمی‌تر یا در صورت عدم اطمینان از معماری دستگاه |

### پشتیبانی

- ربات پشتیبانی تلگرام: [@loyen_shop_bot](https://t.me/loyen_shop_bot)

</div>

---

<div dir="ltr">

## English Introduction

**LOYEN VPN** is a modern, open-source, client-side Android VPN client built on top of **`2dust/v2rayNG`** (`2.4.7`, `GPL-3.0`), **`AndroidLibXrayLite`** (`v26.12.11`), and **`hev-socks5-tunnel`**. It preserves the battle-tested Xray-core networking engine while introducing a refined **Liquid Glass** interface designed for clarity, smooth motion, and effortless one-handed use.

### Core Features

- **Laser-Etched Crystal Core Button:** Central glass orb featuring four GPU-efficient animated states (`Disconnected`, `Connecting`, `Connected`, `Disconnecting`) with subtle lighting and orbital motion.
- **Draggable Liquid Glass Navigation Bar:** Tactile capsule dock with press-zoom magnifying lens, spring physics, and full RTL/LTR support.
- **Persistent Speed Notification:** Ongoing foreground notification displaying live `↓` download and `↑` upload speeds while connected; tap to return straight to the app.
- **Real Xray Delay Testing:** Uses `RealPingWorkerService` to measure actual outbound latency through Xray-core (including `TLS` / `Reality` handshakes), paired with smart best-server Auto-Connect, search, favorites, recent servers, latency sorting, and three selectable layouts (`Hybrid`, `Compact`, `Grid`).
- **Multi-Subscription Management:** Multiple glass subscription cards with usage progress bars, remaining data and expiry tracking, automatic background refresh, configurable import confirmation (`Always` / `Ask` / `Never`), and Camera/Gallery QR scanning.
- **Protocol Support:** `VLESS`, `VMess`, `Trojan`, `Shadowsocks`, and Xray-compatible subscription formats.
- **6 Dynamic Themes (Zero Restart):** `Obsidian Titanium` (default), `Arctic Glass` (light), `Midnight Sapphire`, `Champagne Noir`, `Nebula Violet`, and `Cyber Forest`, plus independent controls for Accent color, Orb Glow, Glass Opacity, and Blur Radius.
- **Minimal Launch & Home Widget:** Fast `1.2s` etched-logo launch transition and a matching Android home-screen widget.

### Security & Trust

- **100% Client-Side Architecture:** No proprietary backend server, no account requirement, and zero transmission of subscription URLs to third-party services.
- **Zero Analytics & Zero Tracking:** No telemetry SDKs or hidden background trackers.
- **User-Controlled Privacy:** Optional Biometric app lock, `FLAG_SECURE` screenshot protection, masked subscription URLs in UI and logs, and one-tap local data clearing.
- **Verifiable Releases:** Official APKs are digitally signed and accompanied by `SHA-256` checksums in [TESTING_REPORT.md](./TESTING_REPORT.md).

### Releases & Changelog

- Download official builds: [GitHub Releases](https://github.com/yoik8889-lang/loyen-vpn/releases)
- Track version history and release notes: [CHANGELOG.md](./CHANGELOG.md)

| Release File | ABI | Recommended For |
| --- | --- | --- |
| `LOYEN-VPN_1.0.0_release_arm64-v8a.apk` | `arm64-v8a` | Most modern Android devices (smaller size) |
| `LOYEN-VPN_1.0.0_release_universal.apk` | All ABIs | Older devices or when CPU architecture is unknown |

### Documentation

- [BUILD_AND_UPDATE_GUIDE.md](./BUILD_AND_UPDATE_GUIDE.md) — Build instructions and update workflow
- [TESTING_REPORT.md](./TESTING_REPORT.md) — Automated verification results, APK checksums, and device QA checklist
- [NOTICE_AND_LICENSES.md](./NOTICE_AND_LICENSES.md) — `GPL-3.0` compliance and open-source attributions
- [CHANGELOG.md](./CHANGELOG.md) — Version history and release notes

### Support

- **Telegram Support Bot:** [@loyen_shop_bot](https://t.me/loyen_shop_bot)

### License & Attribution

Distributed under the **GNU General Public License v3.0 (`GPL-3.0`)**.
When redistributing compiled APKs publicly, the corresponding source code and license notices must remain available under `GPL-3.0`.

Built with appreciation for:
- [2dust/v2rayNG](https://github.com/2dust/v2rayNG) (`GPL-3.0`)
- [2dust/AndroidLibXrayLite](https://github.com/2dust/AndroidLibXrayLite) & Xray-core (`MPL-2.0`)
- [heiher/hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel) (`MIT`)
- [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) (`Apache-2.0`)
- [rastikerdar/vazirmatn](https://github.com/rastikerdar/vazirmatn) (`OFL-1.1`)

</div>
