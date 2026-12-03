# CrumbRatio

> Calculateur hors ligne de pourcentage boulanger, température d'eau DDT et minuteur de rabats pour pain au levain.

> **Langues:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | **Français** | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![Kotlin 2.1](https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Design-757575?style=flat&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](../../LICENSE)
[![F-Droid Ready](https://img.shields.io/badge/F-Droid-1976D2?style=flat&logo=f-droid&logoColor=white)](https://f-droid.org)

**CrumbRatio** est une application Android open source conçue pour les boulangers artisans et passionnés de levain. Elle fournit les calculs précis de pourcentage boulanger multi-farines, la température de base (DDT), le suivi des rabats et un journal hors ligne complet.

---

## Fonctionnalités clés

### Offre Gratuite (100 % hors ligne, zéro pub, zéro traceur)
- **Moteur pourcentage boulanger** : Calcul des mélanges de farines, hydratation du levain, sel, eau et ajouts.
- **Roue interactive des farines** : Répartition visuelle et ajustement dynamique.
- **Température de pâte (DDT)** : Calcul de la température d'eau selon pièce, farine, levain et échauffement.
- **26+ recettes intégrées** : Formules artisanales prêtes hors ligne.
- **Minuteur de rabats et widgets Glance** : Notifications locales et widget d'écran d'accueil.

### Outils Pro & options
- **Planificateur inversé** : « Pain sorti du four à 8h00 » — calcule rafraîchi, autolyse, rabats et pointage retardé.
- **Suivi du levain** : Historique des rafraîchis et pic estimé.
- **Journal de mie** : Notes de température/humidité et comparaison côte à côte.
- **Fiches imprimables PDF/PNG** : Export de fiches cuisine et packs JSON.
- **Diagnostic IA de mie** : Analyse de fermentation et d'hydratation (Gemini sur `play`, moteur local sur `foss`).
- **Sauvegarde cloud** : Synchronisation optionnelle Google/E-mail sur Play (`maani-apps`, tenant `crumb-ratio-6wozd`, Firestore `crumb-ratio`).

---

## Confidentialité & garantie FOSS

| Fonctionnalité | Variante FOSS (`foss`) | Variante Play Store (`play`) |
| :--- | :--- | :--- |
| **Télémétrie / Analytique** | Aucune (0 traceur) | Optionnelle |
| **Réseau requis** | 100 % hors ligne | Cloud / IA optionnels |
| **Code source** | Entièrement open source | Entièrement open source |
| **Compte requis** | Aucun | Connexion optionnelle |

---

## Compilation et tests

```bash
./gradlew assembleFossDebug
./gradlew testFossDebugUnitTest
```

Distribué sous licence Apache-2.0. Voir [LICENSE](../../LICENSE).
