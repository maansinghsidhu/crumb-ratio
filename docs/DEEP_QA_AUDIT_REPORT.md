# CrumbRatio — Deep QA, Button & 13-Language Visual Audit Report

- **Repository**: https://github.com/maansinghsidhu/crumb-ratio (`feat/deep-qa-button-i18n-audit`, PR `#5`)
- **Application ID**: `io.appfactory.crumbratio` (`foss`), `com.crumbratio` (`play`)
- **Final Verified CI Run**: https://github.com/maansinghsidhu/crumb-ratio/actions/runs/47616109871
  - **Stage 1** (`spotlessCheck`, `detekt`, `lintFossDebug`, `testFossDebugUnitTest`, `testPlayDebugUnitTest`, i18n validation): **PASSED** (`2m40s`)
  - **Stage 2** (R8 Release APKs `fossRelease` & `playRelease`, FOSS Binary Purity Check, 16 KB Page-Size Alignment Check, API 33 KVM Emulator Maestro E2E + 13-Locale Sweep + Logcat 0-Crash Gate): **PASSED** (`20m1s`, `0` Maestro failures out of `5` flows in `416.394s`, `0` crashes in `logcat.txt`)

---

## 1. Defects Found & Fixed in Source Code During Audit

1. **Hydration Wheel Accessibility & Live Readout Semantics Masked (`HydrationCompositionWheel.kt`)**
   - `.clearAndSetSemantics { contentDescription = wheelDescription }` was attached to the wheel's outer `Box`, stripping `WheelCenterReadout` child text nodes (`"80.0%"`, flour name, total grams) from TalkBack and UIAutomator.
   - **Fix**: Moved `clearAndSetSemantics` exclusively onto `WheelCanvas`, leaving `WheelCenterReadout` text live and inspectable in Accessibility / Maestro.
2. **Icon Button Labels Contained Leading Whitespace (`BakeToolsScreen.kt`, `JournalAdvisorScreen.kt`)**
   - `toggle_pause_bake_btn` (`" Pause"` / `" Resume"`) and `add_journal_entry_btn` (`" Log Bake..."`) prefixed string resources with `" "`, polluting screen-reader announcements and breaking exact text selectors.
   - **Fix**: Replaced string-concatenated spaces with `Spacer(modifier = Modifier.width(6.dp))`.
3. **Subscription Screen Primary CTA Edge Proximity (`SubscriptionScreen.kt`)**
   - Scrollable column ended tightly against the bottom system navigation gesture pill (`y = 2360..2400` in Maestro logs on `1080x2400`), allowing OS gesture interception over the lower edge of `subscription_primary_cta`.
   - **Fix**: Added `Spacer(modifier = Modifier.height(24.dp))` below the legal links row in `SubscriptionActionsSection` and `centerElement: true` on scrollable Maestro assertions.
4. **FOSS Backup Button Wrapping in Japanese & European Locales (`SettingsScreen.kt`)**
   - Visual inspection of `ja_02_settings.png` revealed trailing single-kana wrapping (`し` / `み`) on `"バックアップ書き出し"` / `"バックアップ読み込み"` caused by default `24.dp` horizontal `OutlinedButton` padding.
   - **Fix**: Set `contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)` and centered alignment; re-verified visually in `ja_02_settings.png` and `de_02_settings.png` / `fr_02_settings.png` that both buttons fit cleanly.
5. **Hardcoded UI Strings & Incomplete Localization Coverage (`CrumbRatioViewModel.kt`, `ScaleFormulaScreen.kt`, `FormulasLibraryScreen.kt`, `values*/strings.xml`)**
   - Moved `"JSON pack exceeds 512 KB limit."` (`status_import_too_large`) and `"Unable to complete purchase."` (`status_generic_error`), plus preferment ledger rows (`ledger_preferment_summary_format`), into all 13 `strings.xml` files.
   - Added localized default flour names in `HydrationCompositionWheel.kt` and `ScaleFormulaScreen.kt`, localized category filter matching in `FormulasLibraryScreen.kt`, and `maxLines = 2` / column weight adjustments in `JournalAdvisorScreen.kt`, `BakeToolsScreen.kt`, and `SubscriptionScreen.kt` to prevent long-translation clipping.
   - Verified with `scripts/validate_i18n.py crumb-ratio` and expanded `LocalizationTest.kt`.
6. **Robolectric Unit Test & CI Configuration (`CrumbRatioFullInteractionTest.kt`, `app/build.gradle.kts`, `.github/scripts/run-maestro-e2e.sh`)**
   - Added `CrumbRatioFullInteractionTest` covering Scale UI scaling, Formulas search/selection, Pro Preview unlocking AI Crumb Lab, and real Room DB lifecycle persistence.
   - Added `maxHeapSize = "1024m"` and `TestExceptionFormat.FULL` in `app/build.gradle.kts` to eliminate Robolectric Arsc OOM errors and surface full JUnit stack traces.
   - Updated `.github/scripts/run-maestro-e2e.sh` with `APP_ID="io.appfactory.crumbratio"`, 5 full button E2E flows, 13-locale emulator screenshot sweep via `adb shell cmd locale set-app-locales`, Pillow contact sheet generation, and logcat 0-crash assertion.

---

## 2. Maestro Real-Emulator Button E2E Verification (`35 / 35` Captures)

All 5 flows in `.maestro/` ran against the compiled `app-foss-debug.apk` on API 33 KVM emulator (`pixel_6`, `1080x2400`) and passed with `0` crashes in `logcat.txt`:

| Flow | Duration | Screenshots Verified (`maestro-artifacts/buttons/`) | Functional Results Observed |
|---|---:|---|---|
| `01-scale-workbench-buttons` | `71.8s` | `01_scale_onboarding_dismissed.png` .. `09_scale_custom_formula_saved.png` | Dismissed onboarding banner; tapped wheel slice (`80.0%`, `406.8 g`); scaled to `1000 g`; switched to Loaf Count (`2` loaves, `950 g` each); selected `10" Oval Batard`; adjusted hydration `76%` & salt `2.1%`; enabled `Biga` preferment (`10%`); added `Spelt / Einkorn` flour (`15%`); saved `"Country Sourdough Boule (Custom)"` to Room and verified card + snackbar in Formulas (`Formula Ledger (27)`). |
| `02-formulas-library-buttons` | `64.2s` | `10_formulas_library_list.png` .. `14_formulas_selected_ciabatta.png` | Verified custom formula card at top of ledger; filtered `Rustic`; tested search empty state + `Clear filters`; deleted custom formula; toggled favorite on `High-Hydration Country Batard`; selected `Artisan Ciabatta (82% Biga)` and verified `82.0%` hydration on Scale workbench. |
| `03-bake-tools-ddt-timer-buttons` | `63.5s` | `15_bake_ddt_adjusted.png` .. `20_bake_fold_timer_ended.png` | Adjusted DDT/Ambient/Flour temps (`37.0°C`); switched `Spiral Mixer` & toggled 3-factor DDT (`30.5°C`); started fold timer (`39:57`); snoozed `+15m` (`54:44`), paused (`Resume`), resumed & marked fold done (`Incorporate Levain & Salt` `19:59`), and ended active bake cleanly. |
| `04-pro-reverse-journal-ai-buttons` | `78.5s` | `21_reverse_free_gate.png` .. `28_ai_crumb_lab_diagnosed.png` | Verified Free Pro gate on `Reverse Plan`; unlocked Pro Preview; updated oven-out hour (`09:00`), ambient temp (`23.0°C`), cold retard (`16h`) & verified recomputed schedule; logged `1:3:3` starter feed (`1:3:3 · 25g / 75g`); compared formulas in Journal; saved journal entry (`60% RH`); ran `AI Crumb Lab` (`Overly Sour` / `Too Sticky`) and verified full diagnosis card (`Low Gas Retention & Weak Lift`). |
| `05-settings-preferences-subscription-legal-buttons` | `138.3s` | `29_settings_top.png` .. `35_settings_dev_preview_toggled.png` | Opened `SubscriptionScreen`, selected Monthly plan, switched to `ACTIVE PLAN: PRO`, restored purchases, opened & closed `Privacy Policy` dialog; toggled Fahrenheit, Dynamic Color, Dark theme; opened 13-locale App Language picker, Import JSON dialog, cleared export cache (`0 B freed`), opened `Open-Source Licenses`, and toggled Dev Preview back to `Active Tier: FREE`. |

---

## 3. 13-Language Visual, RTL & Overflow Inspection (`26 / 26` Captures)

Inspected both `i18n_contact_sheet.png` and individual full-resolution captures under `maestro-artifacts/i18n/`:

| Locale | Home (`*_01_home.png`) & Settings (`*_02_settings.png`) | Visual, Layout, Font & Overflow Verdict |
|---|---|---|
| `en` | `en_01_home.png`, `en_02_settings.png` | Clean Hearth Bakery palette, zero clipping, single-line nav labels. |
| `es` | `es_01_home.png`, `es_02_settings.png` | All UI controls localized; `Exportar respaldo` / `Importar respaldo` & `Preferencias del obrador` wrap cleanly with zero overflow. |
| `pt-BR` | `pt-BR_01_home.png`, `pt-BR_02_settings.png` | All UI controls localized; accented Portuguese renders crisply; buttons & toggles well spaced. |
| `fr` | `fr_01_home.png`, `fr_02_settings.png` | `Exporter sauvegarde` / `Importer sauvegarde` and switch descriptions fit cleanly without truncation. |
| `de` | `de_01_home.png`, `de_02_settings.png` | Long compound labels (`Backup exportieren`, `Lokale Falt-Benachrichtigungen`, `Backgang & Falt-Timer starten`) wrap without clipping or overlap. |
| `it` | `it_01_home.png`, `it_02_settings.png` | Clean rendering across wheel card, bottom bar (`Scala`, `Ricette`, `Cottura`, `Diario`, `Opzioni`), and settings rows. |
| `ja` | `ja_01_home.png`, `ja_02_settings.png` | CJK glyphs crisp; post-fix `バックアップ書き出し` & `バックアップ読み込み` fit on one clean line without trailing-kana wrap. |
| `ko` | `ko_01_home.png`, `ko_02_settings.png` | Hangul renders cleanly with zero clipping across buttons, nav labels, and descriptions. |
| `zh-CN` | `zh-CN_01_home.png`, `zh-CN_02_settings.png` | Simplified Chinese fits comfortably inside pills, buttons, and bottom bar with ample margins. |
| `hi` | `hi_01_home.png`, `hi_02_settings.png` | Devanagari ligatures and matras render cleanly with zero top/bottom glyph clipping. |
| `id` | `id_01_home.png`, `id_02_settings.png` | Indonesian UI copy fits within all pills, switches, and navigation tabs. |
| `tr` | `tr_01_home.png`, `tr_02_settings.png` | Turkish diacritics (`Ö`, `Ü`, `Ş`, `İ`, `Ğ`, `Ç`) render cleanly with zero overflow. |
| `ar` | `ar_01_home.png`, `ar_02_settings.png` | **Verified Full RTL**: `NavigationBar` mirrored right-to-left, `Switch` controls placed left of RTL labels, segmented theme chips (`النظام` / `فاتح` / `داكن`) and backup buttons mirrored cleanly with zero overlap. |

*(Note: Catalog proper formula titles such as `"Country Sourdough Boule"` and artisanal descriptor names such as `"High-Protein Bread Flour"` in bundled recipe data remain canonical across locales by design while all UI controls, chrome, categories, units, dark rye fallback labels, and dialogs are localized.)*
