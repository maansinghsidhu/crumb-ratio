# CrumbRatio

> Offline sourdough & bread baker's percentage calculator, DDT water-temp math & fermentation fold scheduler.

[![Kotlin 2.1](https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Design-757575?style=flat&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](LICENSE)
[![F-Droid Ready](https://img.shields.io/badge/F-Droid-1976D2?style=flat&logo=f-droid&logoColor=white)](https://f-droid.org)

**CrumbRatio** is a high-craft open-source Android application engineered for artisan bakers, sourdough enthusiasts, and culinary math lovers. It provides precise baker's percentage decomposition across multi-flour blends, Desired Dough Temperature (DDT) water calculations, interactive bulk-fermentation timers, and a comprehensive offline formula journal.

---

## Key Features

### Free Tier (100% Offline, Zero Ads, Zero Trackers)
- **True Baker's Percentage Engine**: Calculate flour blends, active sourdough starter/levain hydration, salt, water, and inclusions with exact baker's math.
- **Instant Dough Scaling**: Scale recipes instantly by total weight, target loaf count, or baking pan/banneton capacity.
- **Desired Dough Temperature (DDT)**: Precise water temperature formulas taking ambient temp, flour temp, starter temp, and friction factor into account.
- **Bundled Formulas**: 25+ classic offline recipes (Country Boule, Ciabatta, Neapolitan Pizza, Brioche, Focaccia, 100% Rye).
- **Interactive Fold Scheduler**: Bulk-fermentation and stretch-and-fold step timer with local notifications.

### Pro Tier (`Free ↔ Pro Preview` Toggle in Settings)
- **Reverse-Time Bake Planner**: "I want bread out of the oven at 8:00 AM" — automatically computes starter feed, autolyse, folds, and cold retard timing.
- **Ambient Fermentation Estimator**: Real-time fermentation rate adjustment based on ambient kitchen temperature.
- **Crumb & Bake Journal**: Photo timeline, temperature/humidity notes, and side-by-side formula comparison.
- **Printable Recipe Cards**: Export beautiful PDF/PNG recipe cards and share JSON recipe packs.
- **AI Sourdough Troubleshooter**: Diagnosis of fermentation timing, hydration adjustments, and crumb structure (Gemini via Firebase AI Logic in `play` flavor, offline rule engine in `foss` flavor).

---

## Privacy & FOSS Guarantee

| Feature | FOSS Flavor (`foss`) | Play Store Flavor (`play`) |
| :--- | :--- | :--- |
| **Telemetry / Analytics** | None (0 trackers) | Optional Crashlytics (Opt-in) |
| **Network Requirement** | 100% Offline Capable | Optional Cloud Sync / AI |
| **Source Code** | Fully Open Source | Fully Open Source |
| **Account Required** | None | Optional Google Sign-In |

---

## Architecture & Dual Flavors

CrumbRatio uses product flavors to separate open-source builds from Play Store editions:
- **`foss`**: Zero proprietary binaries, zero Firebase, reproducible builds for F-Droid and GitHub Releases.
- **`play`**: Optional Google Sign-In (Credential Manager) and Firebase AI Logic integration.

---

## Building from Source

Prerequisites: Android Studio Ladybug+, JDK 17, Android SDK 35.

```bash
# Clone the repository
git clone https://github.com/app-factory/crumb-ratio.git
cd crumb-ratio

# Assemble FOSS debug APK
./gradlew assembleFossDebug

# Run unit tests
./gradlew testFossDebugUnitTest
```

---

## License

Distributed under the Apache-2.0 License. See [LICENSE](LICENSE) for details.
