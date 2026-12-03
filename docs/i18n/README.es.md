# CrumbRatio

> Calculadora sin conexión de porcentaje de panadero, temperatura del agua DDT y temporizador de pliegues para pan de masa madre.

> **Idiomas:** [English](../../README.md) | **Español** | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![Kotlin 2.1](https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Design-757575?style=flat&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](../../LICENSE)
[![F-Droid Ready](https://img.shields.io/badge/F-Droid-1976D2?style=flat&logo=f-droid&logoColor=white)](https://f-droid.org)

**CrumbRatio** es una aplicación Android de código abierto diseñada para panaderos artesanales y entusiastas de la masa madre. Ofrece desglose exacto de porcentaje de panadero en mezclas multiharina, cálculo de temperatura del agua (DDT), temporizadores de fermentación en bloque y un diario de fórmulas sin conexión.

---

## Características clave

### Nivel Gratis (100 % sin conexión, sin anuncios ni rastreadores)
- **Motor de porcentaje de panadero**: Calcula mezclas de harinas, hidratación de masa madre/levain, sal, agua e inclusiones con precisión panadera.
- **Rueda interactiva de harinas**: Desglose visual y ajuste dinámico de proporciones.
- **Temperatura deseada de masa (DDT)**: Fórmulas exactas considerando temperatura ambiente, harina, masa madre y fricción de amasado.
- **Más de 26 recetas incluidas**: Fórmulas artesanales clásicas listas sin conexión.
- **Temporizador de pliegues y widgets Glance**: Temporizador de fermentación y pliegues con notificaciones locales y widgets en pantalla de inicio.

### Herramientas Pro y extras opcionales
- **Planificador inverso**: «Quiero el pan fuera del horno a las 8:00 AM» — calcula refresco, autólisis, pliegues y retardo en frío.
- **Registro de masa madre**: Control de refrescos y pico estimado de actividad.
- **Diario de miga**: Historial con notas de temperatura/humedad y comparativa lado a lado.
- **Tarjetas imprimibles PDF/PNG**: Exporta tarjetas de cocina y comparte paquetes JSON.
- **Diagnosticador IA de miga**: Diagnóstico de fermentación e hidratación (Gemini vía Firebase AI Logic en `play`, motor de reglas offline en `foss`).
- **Respaldo en la nube**: Sincronización opcional con Google o correo en la edición Play (`maani-apps`, tenant `crumb-ratio-6wozd`, base Firestore `crumb-ratio`).

---

## Privacidad y garantía FOSS

| Función | Variante FOSS (`foss`) | Variante Play Store (`play`) |
| :--- | :--- | :--- |
| **Telemetría / Analíticas** | Ninguna (0 rastreadores) | Crashlytics opcional |
| **Requisito de red** | 100 % funcional offline | Sincronización / IA opcional |
| **Código fuente** | Totalmente código abierto | Totalmente código abierto |
| **Cuenta obligatoria** | Ninguna | Inicio de sesión opcional |

---

## Compilación y pruebas

```bash
./gradlew assembleFossDebug
./gradlew testFossDebugUnitTest
```

Distribuido bajo licencia Apache-2.0. Consulta [LICENSE](../../LICENSE).
