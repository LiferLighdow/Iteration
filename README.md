<p align="center">
  <img src="app/src/main/ic_launcher-playstore.png" width="96" height="96" alt="Iteration Launcher Icon">
</p>

<h1 align="center">Iteration Launcher</h1>

<p align="center">
  <strong>Born for Performance, Built for Freedom.</strong><br>
  A high-density, minimalist Android launcher (<5 MB) built 100% with Jetpack Compose.<br>
  iOS-inspired fluid physics meets Android-native power.
</p>

<p align="center">
  <a href="https://github.com/LiferLighdow/Iteration/releases/latest">
    <img src="https://img.shields.io/github/v/release/LiferLighdow/Iteration?color=3DDC84&label=Download&logo=android&logoColor=white" alt="Latest Release">
  </a>
  <img src="https://img.shields.io/badge/APK_Size-%3C_5_MB-0061A4" alt="APK Size">
  <img src="https://img.shields.io/badge/Kotlin-2.4+-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/UI-Jetpack_Compose-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/License-MIT-green.svg" alt="License">
</p>

<p align="center">
  <a href="https://github.com/LiferLighdow/Iteration/releases/latest"><strong>Download APK</strong></a> •
  <a href="#-screenshots">Screenshots</a> •
  <a href="#-core-pillars">Features</a> •
  <a href="#-why-so-small">Architecture</a> •
  <a href="https://crowdin.com/project/iteration-launcher">Translate</a>
</p>

---

**Iteration** packs desktop customization, real-time glassmorphism, a scientific global search, built-in widgets, PWA creation, and Shizuku/Root app freezing into a **< 5 MB APK**—with **zero** legacy XML layouts.
> Supports **Android 7.1 (API 25)** to **Android 17 (API 37)**. Optimized for modern devices.

---

## 📸 Screenshots

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/1.png" width="23%" alt="Home Screen" />
  <img src="fastlane/metadata/android/en-US/images/2.png" width="23%" alt="Folder View" />
  <img src="fastlane/metadata/android/en-US/images/3.png" width="23%" alt="Widgets Page" />
  <img src="fastlane/metadata/android/en-US/images/4.png" width="23%" alt="App Library" />
</p>
<p align="center">
  <img src="fastlane/metadata/android/en-US/images/5.png" width="23%" alt="Settings" />
  <img src="fastlane/metadata/android/en-US/images/6.png" width="23%" alt="Security & App Ops" />
  <img src="fastlane/metadata/android/en-US/images/7.png" width="23%" alt="Wallpaper" />
  <img src="fastlane/metadata/android/en-US/images/8.png" width="23%" alt="Icon Theme" />
</p>

---

## ✨ Core Pillars

| Pillar | What's Inside |
| :--- | :--- |
| **🎨 Liquid Glass & Physics** | Real-time glassmorphism (blur, refraction, chromatic aberration), iOS 6-inspired **3D Platform Dock** with dynamic reflections, bouncy spring paging, and Jiggle Mode. |
| **🔍 Powerhouse Global Search** | Unified search for apps, contacts, files, and calendar events—plus an offline **Scientific Calculator**, **Unit Converter**, **Translator**, **WolframAlpha** equation solver, and system commands (`wifi`, `bt`, `alarm`). |
| **🌤️ Widgets & PWA Suite** | Built-in **Widget Workshop** (layer-based visual editor), Info Hub (RAM/CPU/Net), RSS reader, privacy-friendly weather (no GPS required), and a 1-tap **PWA Maker**. |
| **🛡️ Industrial-Grade Control** | Native **Android 15 Private Space**, Work Profiles & Dual Apps, **Shizuku/Root App Freezer** (Hail Engine), IPS icon pack parsing, and password-locked hidden apps. |

---

## 🧩 Full Feature Breakdown

<details>
<summary><b>🎨 Design, Liquid Glass & Customization</b></summary>

- **Immersive Edge-to-Edge**: Treats your wallpaper as the primary canvas with full transparency support.
- **Bouncy Paging & Jiggle Mode**: Custom spring physics (`DampingRatioLowBouncy`) and iOS-style edit mode with context-aware removal/uninstall badges.
- **Liquid Glass Engine**: Powered by the **PrismalAGSL** library across Dock, Folders, App Library, Search Bars, and Widgets, with automatic 3-tier rendering pipelines (Legacy API 25–30 / RenderEffect API 31–32 / AGSL Liquid Glass API 33+). Adjustable blur radius (0–50), refraction height/amount, and chromatic aberration.
- **3 Dock Styles**: Modern (Floating), Classic (Full Width), and **3D Platform Dock** with trapezoidal perspective, dynamic icon reflections matching your icon shape, and glass edge highlights.
- **Flexible Layouts**: 4x5, 4x6, or Auto (Adaptive). Toggleable Minus One (Widget) page and App Library.
- **Icon Customization**: Built-in presets (Standard, Black, White, Glass), full HSV + Alpha color picker, hybrid original/custom toggles, and **Icon Pack Studio (IPS)** dynamic parsing.

</details>

<details>
<summary><b>🔍 Global Search & Intelligence</b></summary>

- **Universal Discovery**: Search Apps, Contacts (with quick-dial), Calendar Events, and Local Files/Folders with a clean "View All" view.
- **Scientific Calculator**: Fast recursive descent parser supporting `+ - * / ^ %`, `sqrt`, `abs`, trig (degree-based), `log`, `ln`, `pi`, `e`, and implicit multiplication (`2π`, `2(3+4)`).
- **Offline Unit Converter**: Instant conversion for Length, Weight, and Temperature.
- **Real-time Translator**: Use `[text] to [lang]` (e.g., `Hello to ja`) or `tr [text]` to translate into your system language.
- **Smart Helpers**: Equation detection with direct **WolframAlpha** links, empty-bar clipboard suggestion, customizable search engines (Google, DuckDuckGo, Perplexity, etc.), and quick system commands (`wifi`, `bt`, `alarm [time]`, `timer [sec]`, `battery`, `settings`).

</details>

<details>
<summary><b>🌤️ Weather, Widgets & PWA Ecosystem</b></summary>

- **Widget Workshop**: Built-in layer-based visual editor (internal KWGT alternative) for text, icons, shapes, and dynamic data.
- **Built-in Widgets**: Info Hub & Info Hub 2 (RAM, CPU, Network, Storage), RSS Feed Reader, Notes, ToDo, Calendar, Battery, Music Control, Clocks, and Photo Stacks.
- **Privacy-First Weather**: IP-based discovery (**no GPS permission required**) or manual city search via Geocoding API. Supports **MET Norway** & **Open-Meteo** with offline caching.
- **PWA Maker & Manager**: Turn any URL into a standalone desktop app with custom labels, colors, and cropped icons.

</details>

<details>
<summary><b>🎭 Profiles, Privacy & App Freezer</b></summary>

- **Multi-User & Work Profile**: Native compatibility with Work Profiles, Parallel Spaces (Xiaomi Dual Apps, Samsung Secure Folder), and `activity-alias` multi-entry clones.
- **Zero-Loss Updates**: Persistent ID mechanism prevents app updates from resetting desktop placement or custom labels.
- **Privacy & Security**: Password-protected Hide Apps, native **Android 15 Private Space** detection, and a centralized Permission Center.
- **App Freezer (Hail Engine)**: Freeze/Unfreeze apps via **Shizuku** or **Root (SU)** directly from the context menu.
- **Extras**: Built-in User Manual, automated GitHub release checker (0–36h interval), and 100% JSON configuration backup & restore.

</details>

---

## 🚀 Why So Small? (`< 5 MB` Architecture)

Iteration is engineered for maximum **feature density per megabyte**:

- **100% Jetpack Compose**: Zero traditional XML layouts (`res/layout`). Legacy `com.google.android.material:material` has been completely removed in favor of lightweight **MaterialKolor** utilities.
- **Decoupled & Reactive**: Atomic UI components, `StateFlow`-driven overlays, and an Action Proxy Pattern (`LauncherActions.kt`).
- **Enhanced V13 Icon Engine**: LruCache + Disk caching with `packageName/activity@userId` composite keys and self-healing cache regeneration.
- **Aggressive Optimization**: R8 shrinking, linear animation interpolation based on Pager scroll fractions, and split ABI builds in CI/CD.

---

## 🌍 Localization

100% of UI strings are externalized into `strings.xml` with real-time, restart-free language switching across **8 languages**:
English (`en`), 繁體中文 (`zh-TW`, `zh-HK`), 简体中文 (`zh-CN`), Deutsch (`de`), Русский (`ru`), Português (`pt-BR`), Español (`es`), and Français (`fr`).

Want to help translate Iteration into your language? Join us on **[Crowdin](https://crowdin.com/project/iteration-launcher)**!

---

## 📜 License

Licensed under the **MIT License**. Keep it light, keep it fast. Stay in control.

**Developed with ❤️ by Lifer_Lighdow**