# LOYEN VPN — Liquid Glass Design System & Engineering Rules

Synthesized from top-starred open-source repositories studied for this project:
- `nextlevelbuilder/ui-ux-pro-max-skill` (★165.8k) — Design intelligence, RTL safety (`rtl_level: full`), contrast & pre-delivery rules
- `Kyant0/AndroidLiquidGlass` (★5.2k, Apache-2.0) — Real AGSL `RuntimeShader` Backdrop (`io.github.kyant0:backdrop:2.0.2`), SDF lensing, chromatic dispersion, `DampedDragAnimation`, `InteractiveHighlight`
- `chrisbanes/haze` (★2.8k) — Fallback blur strategy & adaptive contrast patterns
- `ceorkm/mobile-app-ui-design` (★745) — 8-pt grid, 60/30/10 hierarchy, thumb-zone placement, peak-end motion craft

## 1. Visual Identity & Core Palette Strategy
LOYEN moves away from harsh single-hue neon green toward **optical titanium-obsidian crystal glass** (matching the 3D crystal `L` launch video) while giving users full freedom to recolor every token.

### Default Theme: `Obsidian Titanium`
- Background canvas: `#080A0D` -> `#10141B` -> `#050709` (radial studio depth, zero green cast by default)
- Glass surface: adaptive frosted white/silver `alpha 0.06–0.12`, directional Fresnel specular rim (`135deg`, top highlight `0.38`, bottom fade `0.06`)
- Primary accent: `#E4ECF5` (Platinum Ice) or user-selected hue
- Connected orbital halo: subtle `#7EE8C0` / `#56C2FF` (user-customizable independently from accent!)

### Built-in Theme Presets (Zero-restart switching)
1. **Obsidian Titanium** (Default — matches studio launch video)
2. **Arctic Glass** (iOS 27 Light — `#F2F4F8` porcelain frost, `#0E1116` ink, `#0A84FF` cobalt accent)
3. **Midnight Sapphire** (Deep Starlink navy `#060B16`, `#5EC8FF` ice-blue accent)
4. **Champagne Noir** (Matte carbon `#0B0A08`, `#D4AF37` Promo Ticket Gold accent)
5. **Nebula Violet** (Velvet indigo `#0A0814`, `#B392FF` iris accent)
6. **Cyber Forest** (Classic brand option — `#091913`, `#3BF58D` Neon Circuit Green accent)
7. **System Default** (Follows OS dark/light picking Obsidian Titanium / Arctic Glass)

### Independent Color Customization
Users can independently customize:
- `accentColor` (tabs, primary actions, toggles, active pills)
- `orbGlowColor` (galaxy particles, wave rings, connected halo)
- `glassTintColor` & `glassOpacity` (surface frost intensity)
- `ambientMotionEnabled` (battery-friendly pause toggle, respects OS animator duration scale)

## 2. True iOS 26/27 Liquid Glass Physics (Jetpack Compose)
- **Android 13+ (API 33+)**: Use `io.github.kyant0:backdrop:2.0.2` (`drawBackdrop` with `vibrancy()`, `blur()`, `lens(refractionHeight, refractionAmount, chromaticAberration = true)`), `Highlight.Default` / `Highlight.Ambient` specular rim, `Shadow`, and `InnerShadow`.
- **Android 7–12 (API 24–32)**: Graceful fallback using multi-layer translucent gradient surfaces + directional Fresnel `Brush.linearGradient` border stroke (zero crashes, crisp visual parity).
- **Shapes**: Continuous Apple squircle/capsule curves via `io.github.kyant0:shapes:1.2.1` (`Capsule()`, `RoundedRectangle`).

## 3. Draggable & Press-Zooming Apple Liquid Bottom Tab Bar
Exact architecture adapted from `LiquidBottomTabs.kt`:
- Floating compact capsule (`64dp` tall, `4dp` inner pad, 4 tabs: Home, Servers, Subscriptions, Settings).
- **Press & Hold / Tap**: Active glass capsule scales smoothly to `~1.38x` (`78f / 56f`) with `spring(dampingRatio = 0.6f..0.7f, stiffness = 250f)`, revealing refractive `lens(chromaticAberration = true)` + specular rim + inner shadow.
- **Horizontal Drag / Scrub**: Continuous pointer tracking across tabs (`RTL` aware via `LocalLayoutDirection`), outer capsule exhibits subtle elastic rubber-band drift (`±4dp` via `EaseOut`), droplet squashes/stretches with velocity (`velocity / 10f`), active icons magnify (`1.2x`) beneath the tinted `tabsBackdrop` layer, and on release snaps magnetically to the nearest tab index (`spring(1f, 1000f)`).
- **Haptics**: Crisp `TextHandleMove` / `SegmentTick` on crossing tab boundaries and selection settle.

## 4. iOS Spring Tactile Button Interaction
Adapted from `InteractiveHighlight.kt` & `LiquidButton.kt`:
- Touch-down instant slight press-in/expand bloom + touch-tracking radial AGSL shader glow (`BlendMode.Plus`, radius `1.5 * minDimension`).
- Damped elastic rebound on release: `spring(dampingRatio = 0.5f, stiffness = 300f)`.
- Sub-pixel magnetic drag tilt (`tanh(0.05f * offset / maxOffset)`).

## 5. Splash Motion-Graphics Isolation Rule
- Fullscreen `res/raw/loyen_splash.mp4` (`1080×1920`, `24fps`, `5.0s`, `#080A0D` obsidian studio stage) played cleanly via **Media3 ExoPlayer 1.11.1** in a dedicated splash layer.
- Player respects tap-to-skip and a safety timeout (`5.8s`) so startup never stalls.
- **Strict isolation**: Fades out smoothly to solid obsidian over `320ms` **before** mounting/fading in the Home screen so the video's 3D `L` **never overlaps or mixes** with the central connection orb's laser-etched `L` (`loyen_logo_etched.png`).

## 6. Central Connection Button & Laser-Etched Logo
- Asset: `res/drawable-nodpi/loyen_logo_etched.png` (alpha-cutout, high-pass edge-enhanced platinum glass engraving derived from the user's official crystal `L`).
- Mounted **inside** a convex frosted circular Liquid Glass orb with internal bevel rim, subtle specular sweep on touch/connect, and GPU-efficient `Canvas` galaxy ring system (capped particle count, pauses off-screen or when screen off).
- States: `DISCONNECTED` (calm crystal glass, near-static star dust), `CONNECTING` (pulsing liquid wave rings, stars pulled inward), `CONNECTED` (stable orbital ellipses, shimmering particles tinted with `orbGlowColor`), `DISCONNECTING` (gentle outward fade back to rest).

## 7. Typography, Icons & RTL Rules
- Persian: `Vazirmatn` (`Regular`, `Medium`, `SemiBold`, `Bold` bundled in `res/font/`)
- English: `Roboto` (system default / explicit `FontFamily.SansSerif`)
- Numerals: `tnum` (tabular figures) on speeds, pings, durations, quotas
- **Zero emojis as UI icons**: Use crisp monoline Material Rounded/SF-style vector drawables everywhere (44dp–48dp minimum touch targets).
- Contrast `>= 4.5:1` verified across both dark themes and Arctic Glass Light theme.
