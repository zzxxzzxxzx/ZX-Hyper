<div align="center">

<img src="docs/images/icon-512.png" width="88" alt="ZX Hyper">

# ZX Hyper

**Your games at 90, 120, 144, 165 or 185 Hz on Xiaomi, Redmi and POCO.**<br>
Material 3 &amp; M3 Expressive motion. Free and open source. No root, no PC, no ads.

[![Latest release](https://img.shields.io/github/v/release/zzxxzzxxzx/ZX-Hyper?label=download&color=38BDF8)](https://github.com/zzxxzzxxzx/ZX-Hyper/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/zzxxzzxxzx/ZX-Hyper/total?color=818CF8)](https://github.com/zzxxzzxxzx/ZX-Hyper/releases)
[![Build APK](https://github.com/zzxxzzxxzx/ZX-Hyper/actions/workflows/build-apk.yml/badge.svg)](https://github.com/zzxxzzxxzx/ZX-Hyper/actions/workflows/build-apk.yml)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](#install)
[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE)

### [Download ZX-Hyper.apk](https://github.com/zzxxzzxxzx/ZX-Hyper/releases/latest)

[Changelog](CHANGELOG.md) · [Add to Obtainium](https://apps.obtainium.imranr.dev/redirect.html?r=obtainium://app/%7B%22id%22%3A%22com.custom.game120hz%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fzzxxzzxxzx%2FZX-Hyper%22%2C%22author%22%3A%22zzxxzzxxzx%22%2C%22name%22%3A%22ZX%20Hyper%22%7D) · [Report a bug or device](https://github.com/zzxxzzxxzx/ZX-Hyper/issues/new/choose)

<img src="docs/images/banner.png" alt="ZX Hyper preview: the game list, the home screen at 120 Hz and the light theme">

</div>

## What's New in v1.0.0

- **Full ZX Hyper rebrand** across the app, Quick Settings tile, widget, all 7 locales, bundled catalogs, reports and metadata.
- **Complete Material 3 &amp; M3 Expressive motion system:**
  - Official M3 easing curves (`Emphasized`, `Emphasized Decelerate/Accelerate`, `Standard`) and spring physics (`Fast/Default Spatial`, `Expressive Fast/Default`).
  - Shared-Axis X tab/page/onboarding transitions with subtle depth scaling.
  - Real height-animated FAQ &amp; changelog accordions, M3 bottom sheet rises, corner-radius shape morph on filled buttons, animated gradient transitions on the Apply button, persistent spring-expanding onboarding dots, and smooth chip/switch/star micro-interactions.
  - Full respect for system **Remove animations** (`ValueAnimator.areAnimatorsEnabled()`).
- **Automated GitHub Actions CI &amp; Releases:** every push builds and tests APKs, and version tags publish signed `ZX-Hyper.apk`, `ZX-Hyper-debug.apk`, and `SHA256SUMS.txt`.
- **Full HyperOS/MIUI toolkit included:** Liquid Glass (Lite/Simple/Max), Light theme, Check override gauge, Live FPS overlay (with Shizuku), Game profiles, hidden settings, reversible debloater, ADB tweaks, feature flags, and Device Check.

See [CHANGELOG.md](CHANGELOG.md) for full details.

## The problem, and the fix

Your screen can do 120 Hz (or higher), but HyperOS and MIUI hold many games at **60**, even when the phone is set to high refresh rate.

ZX Hyper asks PowerKeeper, the system service that sets this limit, to lift it **only for the games you pick**. PowerKeeper stays on, and everything else on your phone works as before.

1. **Pick your games.** They are found and ticked for you.
2. **Tap Apply.** The request is re-sent every 15 seconds while the screen is on, and after a restart.
3. **See it work.** Check measures the real rate of your screen.

<table>
  <tr>
    <td align="center"><img src="docs/images/home.png" width="240" alt="Home screen"><br><b>Home</b><br><sub>Pick a rate, tap Apply</sub></td>
    <td align="center"><img src="docs/images/apps.png" width="240" alt="Game list"><br><b>Games</b><br><sub>Each game shows its own limit</sub></td>
    <td align="center"><img src="docs/images/check.png" width="240" alt="Check override screen"><br><b>Check</b><br><sub>Measured, not guessed</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/images/features.png" width="240" alt="Features tab"><br><b>Features</b><br><sub>Overlay, profiles, HyperOS tools</sub></td>
    <td align="center"><img src="docs/images/device.png" width="240" alt="Device tab"><br><b>Device</b><br><sub>Screen, battery and heat</sub></td>
    <td align="center"><img src="docs/images/light.png" width="240" alt="Light theme"><br><b>Light theme</b><br><sub>Free for everyone</sub></td>
  </tr>
</table>

<details>
<summary><b>In-game screenshots</b> (Xiaomi 14, HyperOS, PowerKeeper on)</summary>
<br>

| Mobile Legends: Bang Bang | Call of Duty: Mobile |
| :---: | :---: |
| <img src="assets/game-mlbb.jpg" width="420" alt="Mobile Legends"> | <img src="assets/game-codm.jpg" width="420" alt="Call of Duty Mobile"> |
| **Minecraft** | **Archero 2** |
| <img src="assets/game-minecraft.jpg" width="420" alt="Minecraft"> | <img src="assets/game-archero2.jpg" width="420" alt="Archero 2"> |

</details>

## Install

1. On your phone, download **ZX-Hyper.apk** from the [latest release](https://github.com/zzxxzzxxzx/ZX-Hyper/releases/latest) and open it. For automatic updates, use [Obtainium](https://apps.obtainium.imranr.dev/redirect.html?r=obtainium://app/%7B%22id%22%3A%22com.custom.game120hz%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fzzxxzzxxzx%2FZX-Hyper%22%2C%22author%22%3A%22zzxxzzxxzx%22%2C%22name%22%3A%22ZX%20Hyper%22%7D).
2. Set your screen to its top rate: **Settings → Display → Refresh rate**. ZX Hyper can't go above this setting.
3. Open **ZX Hyper** and tap **Apply**. Your games are already ticked.
4. **Keep it running:** in ZX Hyper, open **About → App info · Autostart**. Turn on **Autostart** and set **Battery saver** to **No restrictions**. Without this, HyperOS may stop it.

<details>
<summary><b>Your phone shows a warning?</b> That is normal for apps outside the Play Store</summary>
<br>

- **Google Play Protect:** tap **More details → Install anyway**. Newer Android asks for your fingerprint or PIN.
- **Xiaomi security scan:** tap **Continue installation** or **Install anyway**. Some phones make you wait a few seconds.
- **"App not installed":** you probably have a copy signed with a different key (for example, upstream Hyper120). Uninstall it first, then install ZX Hyper.

Verify your download against `SHA256SUMS.txt` attached to every [release](https://github.com/zzxxzzxxzx/ZX-Hyper/releases/latest).
</details>

<details>
<summary>Optional: install and whitelist with ADB</summary>

```bash
adb install -r ZX-Hyper.apk
adb shell dumpsys deviceidle whitelist +com.custom.game120hz
adb shell appops set com.custom.game120hz RUN_ANY_IN_BACKGROUND allow
```
</details>

## Compatibility

You need a **Xiaomi, Redmi or POCO** phone with HyperOS or MIUI, a screen **above 60 Hz**, and a **game that allows it**.

- ZX Hyper removes the **phone's** limit. A game can also have **its own** limit (e.g. Roblox and Genshin Impact cap themselves at 60 FPS on Android).
- Known games are tagged `UP TO 120`, `90 MAX`, `60 MAX` or `MAY STAY AT 60`.
- Full support table and device reports: [open an issue](https://github.com/zzxxzzxxzx/ZX-Hyper/issues/new/choose).

## Features

**For your games**

| | |
|---|---|
| **Rate per game** | Long-press a game to give it its own rate (60 / 90 / 120 / 144 / 165 / 185 Hz) |
| **Auto-add games** | New games are ticked when you install them. Untick one and it stays unticked |
| **Smart-add apps** | Optional: also adds browsers, social, video and music apps |
| **Game profiles** | When a game opens, its rate is sent again and the overlay can show, hide or change style |
| **Live FPS overlay** | Real game FPS, frame time and 1% low with [Shizuku](https://shizuku.rikka.app). Without it, the overlay shows the screen rate |
| **Widget and tile** | Switch rates from your home screen or Control Center |

**For your phone**

| | |
|---|---|
| **Check** | Measures the rate your screen really reaches at each target rate |
| **Device Check** | Screen, battery and heat in one report, with a measured sweep test |
| **HyperOS tools** | Hidden settings, activity explorer, reversible debloater, ADB tweaks with reset, and feature flags |
| **Material 3 Motion** | Smooth M3 &amp; M3 Expressive transitions, springs, accordions and shape morphs everywhere |
| **Tasker and MacroDroid** | Turn on **About → Automation**, then broadcast `com.custom.game120hz.SET` |

Languages: English, Español, Português (Brasil), Bahasa Indonesia, हिन्दी, Tiếng Việt, Filipino.

## How it works

On HyperOS and MIUI, `com.miui.powerkeeper` (`DisplayFrameSetting`) decides each app's refresh rate when it comes to the foreground. Games it doesn't know are put in `mDefaultGameApp(60)` and capped at 60 Hz.

ZX Hyper sends the same per-game override broadcast that Xiaomi's own Joyose service uses:

```text
action   com.xiaomi.joyose.OVERRIDE_GAME_FRESHRATE
package  com.miui.powerkeeper
extras   override_pkg_name = com.mobile.legends
         override_freshrate = 120
```

PowerKeeper adds the app to `mPrivGames` and lifts the cap. PowerKeeper itself and adaptive refresh (`is_smart_fps=1`) stay on.

**Privacy:** no account, no ads, no third-party analytics SDKs. Anonymous active-user ping uses `hyper120.aten-systems.site/api/ping` (disclosed during setup and in **About**): random install ID and app version only, at most once every 12 hours.

## Build from source

Built with Gradle (JDK 17+, build-tools 36.0.0, `platforms;android-36.1`). Without a release key the APK is signed with a local debug key.

```bash
git clone https://github.com/zzxxzzxxzx/ZX-Hyper.git
cd ZX-Hyper
export ANDROID_HOME=/path/to/Android/Sdk   # defaults to %LOCALAPPDATA%\Android\Sdk on Windows
tools/build.sh             # build/ZX-Hyper.apk
tools/build.sh --install   # build and adb install
```

## Project layout

```text
src/        App source (plain Java, no AndroidX)
src-github/ Parts used only by the GitHub build
test/       Unit & Robolectric tests (including Material3MotionTest)
res/        Strings (7 locales), icons, drawables, M3 anims and theme styles
tools/      Build script, icon and image generators
docs/       README images
assets/     In-game screenshots
```

## Credits &amp; License

**ZX Hyper** is maintained by [zzxxzzxxzx](https://github.com/zzxxzzxxzx) and licensed under [GPL-3.0](LICENSE).

Forked with appreciation from [Hyper120](https://github.com/Rohan-Reyes/Hyper120) by Rohan Reyes. Not affiliated with Xiaomi.
