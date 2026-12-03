# CrumbRatio（面团比率）

> 离线酸面包与面包烘焙百分比计算器、DDT 水温计算与发酵折叠计时器。

> **语言:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | **简体中文** | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![Kotlin 2.1](https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Design-757575?style=flat&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](../../LICENSE)
[![F-Droid Ready](https://img.shields.io/badge/F-Droid-1976D2?style=flat&logo=f-droid&logoColor=white)](https://f-droid.org)

**CrumbRatio** 是一款专为手工面包师、酸面包爱好者和烘焙数学控打造的开源 Android 应用。它支持多粉配比的精准烘焙百分比拆解、目标面团温度（DDT）水温计算、交互式主发酵折叠计时器以及全面的离线配方日志。

---

## 核心功能

### 免费版（100% 离线、零广告、零追踪）
- **烘焙百分比引擎**：精确计算多种面粉配比、天然酵种/液种含水量、盐、水及辅料。
- **交互式粉类配比轮盘**：直观分解并动态调整各类面粉占比。
- **目标面团温度（DDT）**：综合室温、粉温、酵种温度及摩擦升温计算所需水温。
- **26+ 内置配方**：经典手工欧包与披萨配方，离线即用。
- **折叠计时器与 Glance 微件**：本地通知提醒与桌面小组件。

### Pro 工具与可选扩展
- **倒推烘焙计划**：“早上 8:00 出炉”——自动推算续养、水合、折叠与冷藏时间。
- **酵种喂养记录**：维护提醒与峰值时间估算。
- **组织日志**：温湿度记录与双配方并排对比。
- **可打印 PDF/PNG 卡片**：导出精致配方卡与 JSON 配方包。
- **AI 组织诊断**：诊断发酵时机与含水量调整（`play` 版支持 Gemini，`foss` 版使用离线规则引擎）。
- **云端备份**：Play 版支持可选 Google / 邮箱安全云备份（`maani-apps`）。

---

## 隐私与 FOSS 承诺

| 功能 | FOSS 版本 (`foss`) | Play 商店版本 (`play`) |
| :--- | :--- | :--- |
| **遥测 / 统计分析** | 无（0 追踪器） | 可选 |
| **网络需求** | 100% 离线可用 | 可选云同步 / AI |
| **源代码** | 完全开源 | 完全开源 |
| **强制账号** | 无 | 可选 Google 登录 |

---

## 构建与测试

```bash
./gradlew assembleFossDebug
./gradlew testFossDebugUnitTest
```

基于 Apache-2.0 协议分发，详见 [LICENSE](../../LICENSE)。
