# CrumbRatio

![CrumbRatio Feature Graphic](fastlane/metadata/android/en-US/images/featureGraphic.png)

<!-- SCREENSHOTS:START -->
## Screenshots

| Screen 1 | Screen 2 | Screen 3 | Screen 4 |
| :---: | :---: | :---: | :---: |
| <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="210" alt="crumb-ratio screenshot 1" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="210" alt="crumb-ratio screenshot 2" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="210" alt="crumb-ratio screenshot 3" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="210" alt="crumb-ratio screenshot 4" /> |
<!-- SCREENSHOTS:END -->

> Offline sourdough & bread baker's percentage calculator, DDT water-temp math & fermentation fold scheduler.

**[App Website](https://maansinghsidhu.github.io/northfield-software-ltd/apps/crumb-ratio.html)** · **[GitHub Releases](https://github.com/maansinghsidhu/crumb-ratio/releases)**

> **Languages:** English | [Español](docs/i18n/README.es.md) | [Português (Brasil)](docs/i18n/README.pt-BR.md) | [Français](docs/i18n/README.fr.md) | [Deutsch](docs/i18n/README.de.md) | [Italiano](docs/i18n/README.it.md) | [日本語](docs/i18n/README.ja.md) | [한국어](docs/i18n/README.ko.md) | [简体中文](docs/i18n/README.zh-CN.md) | [हिन्दी](docs/i18n/README.hi.md) | [Bahasa Indonesia](docs/i18n/README.id.md) | [Türkçe](docs/i18n/README.tr.md) | [العربية](docs/i18n/README.ar.md)

[![Kotlin 2.1](https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Design-757575?style=flat&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](LICENSE)
[![F-Droid Ready](https://img.shields.io/badge/F-Droid-1976D2?style=flat&logo=f-droid&logoColor=white)](https://f-droid.org)
[![GitHub Releases](https://img.shields.io/github/v/release/maansinghsidhu/crumb-ratio?style=flat&logo=github)](https://github.com/maansinghsidhu/crumb-ratio/releases)

**CrumbRatio** is a high-craft open-source Android application engineered for artisan bakers, sourdough enthusiasts, and culinary math lovers. It provides precise baker's percentage decomposition across multi-flour blends, Desired Dough Temperature (DDT) water calculations, interactive bulk-fermentation timers, and a comprehensive offline formula journal.

---

## Key Features

### Free Tier (100% Offline, Zero Ads, Zero Trackers)
- **Baker's Percentage Engine**: Calculate flour blends, active sourdough starter/levain hydration, salt, water, and inclusions with exact baker's math.
- **Interactive Flour-Blend Wheel**: Visual breakdown and dynamic ratio adjustments across grain profiles.
- **Desired Dough Temperature (DDT)**: Precise water temperature formulas taking ambient temp, flour temp, starter temp, and friction factor into account.
- **26+ Bundled Recipes**: Classic offline artisan formulas.
- **Fold Timer & Glance Widgets**: Bulk-fermentation and stretch-and-fold step timer with local notifications and home screen Glance widgets.

### Pro Tools & Optional Extras
- **Reverse-Time Bake Planner**: "I want bread out of the oven at 8:00 AM" — automatically computes starter feed, autolyse, folds, and cold retard timing.
- **Starter Feeding Tracker**: Maintenance reminders and peak activity tracking.
- **Crumb Journal**: Photo timeline, temperature/humidity notes, and side-by-side formula comparison.
- **Printable PDF/PNG Cards**: Export beautiful recipe cards and share JSON packs.
- **AI Crumb Troubleshooter**: Diagnosis of fermentation timing and hydration adjustments (Gemini via Firebase AI Logic in `play` flavor, offline rule engine in `foss` flavor).
- **Cloud Backup**: Optional Google/Email secure cloud backup in Play edition (`maani-apps`, Auth Tenant `crumb-ratio-6wozd`, Named Firestore DB `crumb-ratio`).

---

## Privacy & FOSS Guarantee

| Feature | FOSS Flavor (`foss`) | Play Store Flavor (`play`) |
| :--- | :--- | :--- |
| **Telemetry / Analytics** | None (0 trackers) | None (0 trackers / 0 ad SDKs) |
| **Network Requirement** | 100% Offline Capable | Optional Cloud Sync / AI |
| **Source Code** | Fully Open Source | Fully Open Source |
| **Account Required** | None | Optional Google Sign-In |

---

## Architecture & Dual Flavors

CrumbRatio uses product flavors to separate open-source builds from Play Store editions:
- **`foss`**: Zero proprietary binaries, zero Firebase, reproducible builds for F-Droid and GitHub Releases.
- **`play`**: Optional Google Sign-In (Credential Manager), Firebase AI Logic, and isolated Firebase multi-tenant config (`maani-apps`, Auth Tenant `crumb-ratio-6wozd`, Named Firestore DB `crumb-ratio`, `src/play/google-services.json` gitignored).

---

## Building & Testing

Prerequisites: Android Studio Ladybug+, JDK 17, Android SDK 35.

```bash
# Clone the repository
git clone https://github.com/maansinghsidhu/crumb-ratio.git
cd crumb-ratio

# Assemble FOSS debug APK
./gradlew assembleFossDebug

# Run unit tests
./gradlew testFossDebugUnitTest
```

---

## License

Distributed under the Apache-2.0 License. See [LICENSE](LICENSE) for details.
