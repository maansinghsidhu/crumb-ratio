# CrumbRatio

> Calculadora offline de porcentagem de padeiro, temperatura de água DDT e timer de dobras para pão artesanal e levain.

> **Idiomas:** [English](../../README.md) | [Español](README.es.md) | **Português (Brasil)** | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![Kotlin 2.1](https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Design-757575?style=flat&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](../../LICENSE)
[![F-Droid Ready](https://img.shields.io/badge/F-Droid-1976D2?style=flat&logo=f-droid&logoColor=white)](https://f-droid.org)

**CrumbRatio** é um aplicativo Android de código aberto criado para padeiros artesanais e entusiastas de fermentação natural. Ele calcula porcentagem de padeiro em blends multifarinha, Temperatura Desejada da Massa (DDT), timers de fermentação e mantém um diário completo offline.

---

## Recursos principais

### Plano Grátis (100% offline, zero anúncios, zero rastreadores)
- **Motor de porcentagem de padeiro**: Calcule farinhas, hidratação do levain/pré-fermento, sal, água e inclusões com exatidão.
- **Roda interativa de farinhas**: Visualização clara e ajuste dinâmico de proporções.
- **Temperatura Desejada da Massa (DDT)**: Fórmulas de água considerando ambiente, farinha, levain e fator de atrito.
- **Mais de 26 receitas incluídas**: Fórmulas artesanais clássicas offline.
- **Timer de dobras e widgets Glance**: Temporizador com notificações locais e widgets na tela inicial.

### Ferramentas Pro e extras opcionais
- **Planejador reverso**: "Quero pão saindo do forno às 8:00" — calcula alimentação do levain, autólise, dobras e fermentação a frio.
- **Rastreador do levain**: Registro de refrescos e estimativa de pico.
- **Diário de miolo**: Notas de temperatura/umidade e comparação lado a lado.
- **Cartões PDF/PNG imprimíveis**: Exporte cartões de bancada e pacotes JSON.
- **Diagnosticador IA de miolo**: Análise de fermentação e hidratação (Gemini no `play`, motor de regras offline no `foss`).
- **Backup na nuvem**: Sincronização opcional com Google/E-mail na edição Play (`maani-apps`, tenant `crumb-ratio-6wozd`, Firestore `crumb-ratio`).

---

## Privacidade e garantia FOSS

| Recurso | Variante FOSS (`foss`) | Variante Play Store (`play`) |
| :--- | :--- | :--- |
| **Telemetria / Análises** | Nenhuma (0 rastreadores) | Opcional |
| **Uso offline** | 100% offline | Nuvem / IA opcionais |
| **Código-fonte** | Totalmente aberto | Totalmente aberto |
| **Conta obrigatória** | Nenhuma | Login opcional |

---

## Compilação e testes

```bash
./gradlew assembleFossDebug
./gradlew testFossDebugUnitTest
```

Distribuído sob a licença Apache-2.0. Veja [LICENSE](../../LICENSE).
