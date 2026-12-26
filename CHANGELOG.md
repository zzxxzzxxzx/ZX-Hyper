# Changelog

All notable changes to **ZX Hyper** are documented in this file.

## [v1.0.2] - 2026-12-26

### UI, Accessibility & Polish
- **Material 3 48dp touch targets & TalkBack semantics**
  - Upgraded icon buttons, action chips, filter chips, segmented controls, FAQ rows, copy/star buttons, and inline links to meet the 48×48dp minimum touch target without altering visual density.
  - Added checkable/checked state announcements on app picker rows, selection states on filter chips and segmented controls, expand/collapse actions on FAQ accordions, heading semantics on section titles, and hidden decorative icons from TalkBack.
- **Search UX & visual consistency**
  - Added one-tap clear buttons (`ui_close`) to the Home app search, Hidden HyperOS settings search, and Activity Explorer search.
  - Upgraded Activity Explorer with a matching glass search bar, card-grouped rows with dividers, and checkable filled/outline favourite stars.
  - Deduplicated the Android version chip on the Device tab when ROM name matches Android version, and updated the Privacy row value to `No telemetry`.
- **Light theme contrast & adaptivity**
  - Fixed hardcoded dark/low-contrast colors across the game-check dialog, Onboarding intro card & pacing lanes, About link buttons, and violet/indigo icon badges.
  - Added landscape cutout/system-bar left/right insets, IME keyboard bottom inset handling (and auto-hiding the floating nav bar while typing), and centered max-width layout (`600dp` content / `440dp` nav bar) for tablets and landscape viewports.
  - Added Android 13+ Predictive Back (`OnBackInvokedCallback`) and Reduce Motion support to Onboarding and `CheckPage` gauge, plus font-scale-aware buttons and custom-view text paints.
- **Performance & testing**
  - Precomputed and cached gradients in `PhoneArt` so `onDraw()` performs zero shader allocations per frame.
  - Updated `ScreensTest` for v1.0.1+ and expanded `A11yTest` (125/125 unit tests passing).

## [v1.0.1] - 2026-12-26

### Fixed & Changed
- **Update checker & catalogs now point exclusively to `zzxxzzxxzx/ZX-Hyper`**
  - Removed upstream `hyper120.aten-systems.site/version.json` check so the app never prompts to "update" to upstream Hyper120 v5.1.
  - Namespaced update cache keys (`upd_zx_*`) so any stale upstream `v5.1` cached on existing installs is ignored immediately.
  - Update checker now selects `ZX-Hyper.apk` directly from GitHub Releases and extracts release notes automatically.
  - Switched `Community`, `FaqData`, `GameCaps`, `Phones`, `AboutPage`, and `HomeActivity` links/catalogs to `github.com/zzxxzzxxzx/ZX-Hyper`.
  - Replaced upstream XDA/Reddit buttons on About with **Releases**, **Changelog**, and **Issues** links for our repo.
- **Removed upstream telemetry ping**
  - Disabled `pingActiveUser` (no background pings to `hyper120.aten-systems.site/api/ping`) and updated Privacy text across all 7 locales.
- **Removed all donate / coffee / beta UI**
  - Removed Buy Me a Coffee banners, sheets, About row, delayed post-check prompt, and upstream Google Play beta teasers.
  - Streamlined first-launch onboarding to 3 clean steps (removed the donate step and countdown timer).

## [v1.0.0] - 2026-12-26

Initial release of **ZX Hyper** (forked from Hyper120).

### Highlights
- **Full ZX Hyper rebrand**
  - Updated app name, Quick Settings tile label, home-screen widget, reports, logs, clipboard labels, User-Agent (`ZX-Hyper/<version>`), all 7 locales, bundled JSON catalogs (`res/raw/*.json`), Fastlane metadata, and Obtainium config.
  - Updated GitHub repository and update-checker endpoints to `zzxxzzxxzx/ZX-Hyper`.
  - Set initial version to `1.0.0` (`versionCode = 1`).
- **Material 3 & M3 Expressive motion system**
  - Added official Material 3 easing curves (`M3_EMPHASIZED`, `M3_EMPHASIZED_DECEL`, `M3_EMPHASIZED_ACCEL`, `M3_STANDARD`, `M3_STANDARD_DECEL`, `M3_STANDARD_ACCEL`) and M3 Expressive spring physics (`SPRING_FAST_SPATIAL`, `SPRING_DEFAULT_SPATIAL`, `SPRING_EXPRESSIVE_FAST`, `SPRING_EXPRESSIVE_DEFAULT`) in `Motion.java`.
  - Added M3 activity window animations (`res/anim/m3_open_*.xml`, `m3_close_*.xml`) and bottom sheet animations (`m3_sheet_enter.xml`, `m3_sheet_exit.xml`) via `Theme.ZXHyper`.
  - Applied M3 Shared-Axis X/Z transitions, real height-animated accordions, container transforms, button corner-radius shape morphs, Apply button gradient crossfades, animated onboarding dots, switch/chip/star spring feedback, and `LayoutTransition` across every screen and component (`HomeActivity`, `OnboardingActivity`, `Subpages`, `UiHelper`, `Tabs`, `DeviceTab`, `ToolsTab`, `AboutPage`, `CheckPage`, `HiddenPage`, `GamePages`, `Tour`, `OverlayService`, `GlassSlider`).
  - Full respect for Android's **Remove animations** accessibility setting.
- **CI/CD & Testing**
  - Added `Build ZX Hyper APK` GitHub Actions workflow with Robolectric SDK caching (APIs 36, 35, 27), unit testing, APK alignment/signing, and artifact uploads.
  - Upgraded `Release build` workflow to publish `ZX-Hyper.apk`, `ZX-Hyper-debug.apk`, and `SHA256SUMS.txt` directly from version tags.
  - Added `Material3MotionTest` covering rebrand assertions, M3 curves/springs, reduced-motion handling, and FAQ accordion behavior (118/118 tests passing).

### Core Features (from upstream Hyper120)
- Per-game 60 / 90 / 120 / 144 / 165 / 185 Hz refresh-rate override via Xiaomi PowerKeeper (no root, no PC, no ads).
- Liquid Glass UI (Lite / Simple / Max) and Light theme.
- Check override gauge, Device Check report, Game profiles, Live FPS overlay with Shizuku, hidden HyperOS settings, reversible debloater, ADB tweaks, feature flags, widget, Quick Settings tile, and Tasker/MacroDroid automation.
- 7 languages: English, Español, Português (Brasil), Bahasa Indonesia, हिन्दी, Tiếng Việt, Filipino.

### Credits
- Forked from [Hyper120](https://github.com/Rohan-Reyes/Hyper120) by Rohan Reyes under GPL-3.0.
