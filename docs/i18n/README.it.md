# CrumbRatio

> Calcolatore offline per percentuali da panettiere, temperatura acqua DDT e timer pieghe per pane e lievito madre.

> **Lingue:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | **Italiano** | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![Kotlin 2.1](https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Design-757575?style=flat&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](../../LICENSE)
[![F-Droid Ready](https://img.shields.io/badge/F-Droid-1976D2?style=flat&logo=f-droid&logoColor=white)](https://f-droid.org)

**CrumbRatio** è un'app Android open source creata per panificatori artigianali e appassionati di lievito madre. Calcola le percentuali del panettiere su miscele multifarina, la temperatura dell'acqua (DDT), i timer per pieghe e puntatura e offre un diario di cottura offline.

---

## Funzionalità principali

### Livello Gratis (100% offline, zero pubblicità, zero tracciamento)
- **Motore percentuali panettiere**: Calcola miscele di farine, idratazione del lievito madre, sale, acqua e aggiunte.
- **Ruota interattiva delle farine**: Suddivisione visiva e regolazione dinamica.
- **Temperatura impasto desiderata (DDT)**: Calcolo acqua in base ad ambiente, farina, lievito madre e attrito.
- **26+ ricette incluse**: Formule artigianali classiche subito offline.
- **Timer pieghe e widget Glance**: Notifiche locali e widget per la schermata home.

### Strumenti Pro ed extra opzionali
- **Pianificatore inverso**: "Voglio il pane sfornato alle 8:00" — calcola rinfresco, autolisi, pieghe e freddo.
- **Registro rinfreschi**: Promemoria e stima del picco.
- **Diario mollica**: Note su temperatura/umidità e confronto affiancato.
- **Schede stampabili PDF/PNG**: Esporta schede da banco e pacchetti JSON.
- **Diagnostica IA mollica**: Analisi di fermentazione e idratazione (Gemini su `play`, motore locale su `foss`).
- **Backup cloud**: Sincronizzazione opzionale Google/E-mail su Play (`maani-apps`, tenant `crumb-ratio-6wozd`, Firestore `crumb-ratio`).

---

## Privacy e garanzia FOSS

| Funzione | Variante FOSS (`foss`) | Variante Play Store (`play`) |
| :--- | :--- | :--- |
| **Telemetria / Analisi** | Nessuna (0 tracker) | Opzionale |
| **Rete richiesta** | 100% offline | Cloud / IA opzionali |
| **Codice sorgente** | Totalmente Open Source | Totalmente Open Source |
| **Account richiesto** | Nessuno | Accesso opzionale |

---

## Compilazione e test

```bash
./gradlew assembleFossDebug
./gradlew testFossDebugUnitTest
```

Distribuito sotto licenza Apache-2.0. Vedi [LICENSE](../../LICENSE).
