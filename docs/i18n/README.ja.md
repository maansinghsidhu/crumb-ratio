# CrumbRatio（クラムレシオ）

> サワードウ＆パン作り向け オフライン・ベーカーズパーセンテージ計算・DDT仕込水温計算・発酵パンチタイマー。

> **言語:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | **日本語** | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![Kotlin 2.1](https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Design-757575?style=flat&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](../../LICENSE)
[![F-Droid Ready](https://img.shields.io/badge/F-Droid-1976D2?style=flat&logo=f-droid&logoColor=white)](https://f-droid.org)

**CrumbRatio** は、アルチザンパン職人や自家製サワードウ愛好家のために設計されたオープンソースのAndroidアプリです。複数粉ブレンドのベーカーズ％分解計算、目標捏上温度（DDT）の水温計算、発酵タイマー、オフラインの配合日誌を提供します。

---

## 主な機能

### 無料プラン（100% オフライン・広告なし・トラッカーなし）
- **ベーカーズ％エンジン**：粉ブレンド、ルヴァン／中種の加水率、塩、水、副材料を正確に計算。
- **粉ブレンドホイール**：比率の視覚化とリアルタイム調整。
- **目標捏上温度（DDT）**：室温・粉温・元種温度・ミキサー摩擦熱から仕込水温を算出。
- **26種以上の内蔵レシピ**：定番の本格パン配合をオフライン収録。
- **パンチタイマー＆Glanceウィジェット**：ローカル通知とホーム画面ウィジェット。

### Proツール＆任意機能
- **逆算焼成プランナー**：「朝8:00に焼き上げたい」から元種・オートリーズ・パンチ・冷蔵時間を逆算。
- **元種リフレッシュ記録**：継ぎ比率とピーク予測時間の管理。
- **クラム焼成日誌**：温湿度メモとレシピの並列比較。
- **印刷用PDF/PNGカード**：レシピカードやJSONパックを書き出し。
- **AIクラム診断**：発酵時間や加水率の診断（`play` 版はGemini、`foss` 版はオフラインルールエンジン）。
- **クラウドバックアップ**：Play版でGoogle／メールによる任意バックアップに対応。

---

## プライバシーとFOSS保証

| 機能 | FOSS版 (`foss`) | Playストア版 (`play`) |
| :--- | :--- | :--- |
| **解析・トラッキング** | なし（トラッカー0） | 任意 |
| **ネットワーク** | 100% オフライン | クラウド同期・AIは任意 |
| **ソースコード** | 完全オープンソース | 完全オープンソース |
| **アカウント登録** | 不要 | 任意ログイン |

---

## ビルドとテスト

```bash
./gradlew assembleFossDebug
./gradlew testFossDebugUnitTest
```

Apache-2.0ライセンスで配布されています。詳細は [LICENSE](../../LICENSE) をご覧ください。
