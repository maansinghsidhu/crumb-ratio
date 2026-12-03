# CrumbRatio — プライバシーポリシー

**最終更新日:** 2026-12-03 · **パッケージID:** `io.appfactory.crumbratio`

> **言語:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | **日本語** | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. オフライン優先のローカル保存
パン配合データ、目標捏上温度（DDT）入力、パンチタイマー、元種リフレッシュ記録、焼成日誌は、お使いの端末内の Android Room データベースにローカル保存されます。

## 2. 広告ゼロ・トラッカーゼロ
CrumbRatio には**広告SDK**、**行動解析**、**サードパーティ製トラッキングライブラリ**は一切含まれていません。

## 3. オープンソース・オフラインモード（`foss` 版）
F-Droid、IzzyOnDroid、GitHub Releases 向けの `foss` ビルドには **Google Play 開発者サービス**も **Firebase** も含まれず、**バックグラウンド通信を一切行いません**。レシピやJSONバックアップはお使いの端末内にのみ保存されます。

## 4. 任意クラウド同期＆AI診断（`play` 版）
サインインは完全に任意です。Google Play 版で Google またはメールでサインインした場合のみ、カスタム配合・元種記録・焼成日誌・設定が CrumbRatio 専用の隔離領域（Firestore データベース `crumb-ratio`）に同期されます。**設定**からいつでもワンタップでログアウト、またはクラウドアカウントと同期データを完全削除できます。

## 5. ローカルストレージ管理とデータポータビリティ
ユーザーは常に自分のデータを完全に管理できます：
- **設定**からレシピを JSON パックや印刷用 PDF/PNG カードとしてエクスポート可能。
- 一時的な書き出しキャッシュファイルをワンタップで消去可能。
- ローカルのレシピを保持したまま、アプリ内からクラウドアカウントを完全削除可能。

## 6. 調理および食品安全に関する免責事項
CrumbRatio は情報提供および調理支援を目的として製パン計算・加水率・発酵スケジュール・任意のAI診断を提供します。焼成時のパン中心温度および食品衛生管理は必ずご自身で確認してください。
