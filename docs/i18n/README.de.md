# CrumbRatio

> Offline-Rechner für Bäckerprozente, DDT-Wassertemperatur und Gär-Falt-Timer für Sauerteig und Brot.

> **Sprachen:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | **Deutsch** | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![Kotlin 2.1](https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Design-757575?style=flat&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](../../LICENSE)
[![F-Droid Ready](https://img.shields.io/badge/F-Droid-1976D2?style=flat&logo=f-droid&logoColor=white)](https://f-droid.org)

**CrumbRatio** ist eine Open-Source-Android-App für Hobby- und Profibäcker. Sie berechnet präzise Bäckerprozente über Mehlmischungen hinweg, die Schüttwassertemperatur (DDT), Gär- und Falt-Intervalle sowie ein vollständiges Offline-Backjournal.

---

## Hauptfunktionen

### Free-Stufe (100 % Offline, ohne Werbung, ohne Tracker)
- **Bäckerprozent-Engine**: Berechnet Mehlmischungen, Sauerteig-/Levain-Hydration, Salz, Wasser und Einlagen exakt.
- **Interaktives Mehl-Rad**: Visuelle Übersicht und dynamische Anpassung.
- **Ziel-Teigtemperatur (DDT)**: Exakte Wassertemperatur aus Raum-, Mehl-, Startertemperatur und Kneterwärmung.
- **26+ integrierte Rezepte**: Klassische Artisan-Formeln sofort offline nutzbar.
- **Falt-Timer & Glance-Widgets**: Lokale Benachrichtigungen und Startbildschirm-Widgets.

### Pro-Werkzeuge & optionale Extras
- **Rückwärts-Backplaner**: „Frisches Brot um 8:00 Uhr“ — berechnet Anstellgut, Autolyse, Falten und kalte Gare.
- **Starter-Tracker**: Fütterungsprotokoll und geschätzter Peak.
- **Krumenjournal**: Temperatur-/Feuchtigkeitsnotizen und direkter Rezeptvergleich.
- **Druckbare PDF-/PNG-Karten**: Export von Rezeptkarten und JSON-Paketen.
- **KI-Krumendiagnose**: Analyse von Gärzeit und Hydration (Gemini via Firebase AI Logic in `play`, Offline-Regelwerk in `foss`).
- **Cloud-Backup**: Optionale Google-/E-Mail-Sicherung in der Play-Edition (`maani-apps`, Tenant `crumb-ratio-6wozd`, Firestore `crumb-ratio`).

---

## Datenschutz & FOSS-Garantie

| Merkmal | FOSS-Flavor (`foss`) | Play-Store-Flavor (`play`) |
| :--- | :--- | :--- |
| **Telemetrie / Analyse** | Keine (0 Tracker) | Optional |
| **Netzwerkbedarf** | 100 % Offline | Cloud-Sync / KI optional |
| **Quellcode** | Vollständig Open Source | Vollständig Open Source |
| **Konto erforderlich** | Nein | Optionales Google-Login |

---

## Bauen & Testen

```bash
./gradlew assembleFossDebug
./gradlew testFossDebugUnitTest
```

Veröffentlicht unter der Apache-2.0-Lizenz. Siehe [LICENSE](../../LICENSE).
