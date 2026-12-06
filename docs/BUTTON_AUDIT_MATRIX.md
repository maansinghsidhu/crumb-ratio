# CrumbRatio — Complete Button, Feature & Screen Audit Matrix

**App**: `CrumbRatio` (`io.appfactory.crumbratio` FOSS / `com.crumbratio` Play)
**Architecture**: Native Kotlin + Jetpack Compose + Material 3 + Room + DataStore + Glance Widget
**Audit Scope**: Every screen, navigation tab, subtab, button, stepper, filter chip, toggle switch, dialog, and native Android superpower.

---

## 1. Global Chrome & Navigation (`AppRoot.kt`)

| Screen / Component | Control / Element | `testTag` / Identifier | Expected Real Function | Code Status & Notes |
|---|---|---|---|---|
| Bottom Navigation Bar | Scale Tab | `nav_scale` | Switches active tab to `CrumbTab.SCALE` and persists in `SavedStateHandle` | **Real & Verified** |
| Bottom Navigation Bar | Formulas Tab | `nav_formulas` | Switches active tab to `CrumbTab.FORMULAS` | **Real & Verified** |
| Bottom Navigation Bar | Bake Tab | `nav_bake` | Switches active tab to `CrumbTab.BAKE` | **Real & Verified** |
| Bottom Navigation Bar | Journal Tab | `nav_journal` | Switches active tab to `CrumbTab.JOURNAL` | **Real & Verified** |
| Bottom Navigation Bar | Settings Tab | `nav_settings` | Switches active tab to `CrumbTab.SETTINGS` | **Real & Verified** |

---

## 2. Scale Formula Workbench (`ScaleFormulaScreen.kt`, `HydrationCompositionWheel.kt`)

| Component / Card | Control / Element | `testTag` | Expected Real Function | Code Status & Notes |
|---|---|---|---|---|
| Quick-Start Banner | Dismiss Tip Button | `dismiss_onboarding_btn` | Persists `onboardingDismissed = true` in DataStore and hides banner | **Real & Verified** |
| Hero Formula Card | Save Custom Formula Icon | `save_formula_btn` | Opens `SaveFormulaDialog` | **Real & Verified** |
| Hydration Wheel | Canvas Outer Flour Ring | `hydration_composition_wheel` | Hit-tests tapped slice angle/radius and toggles center readout between true hydration and slice % / grams | **Real & Verified** |
| Hydration Wheel | Flour Legend Chips | `wheel_legend_chip_<idx>` | Selects/deselects flour slice readout with tactile haptic feedback | **Real & Verified** |
| Hero Formula Card | Start Bake & Fold Timer CTA | `start_bake_cta` | Creates `ActiveBakeSession` in Room, posts fold notification (if enabled/permitted), updates Glance widget, opens `Bake -> Fold Timer` | **Real & Verified** |
| Instant Dough Scaling | Total Weight Mode Chip | `scale_mode_total` | Switches scaling mode to `ScalingMode.TOTAL_WEIGHT` and recalculates ingredient weights | **Real & Verified** |
| Instant Dough Scaling | Loaf Count Mode Chip | `scale_mode_loaves` | Switches scaling mode to `ScalingMode.LOAF_COUNT` and reveals loaf count + per-loaf weight steppers | **Real & Verified** |
| Instant Dough Scaling | Pan / Banneton Mode Chip | `scale_mode_pan` | Switches scaling mode to `ScalingMode.PAN_BANNETON` and reveals pan count + 6 pan preset chips | **Real & Verified** |
| Total Weight Mode | Total Weight `-` / `+` Steppers | `weight_decrement_btn`, `weight_increment_btn` | Adjusts total dough weight by ±50g (clamped 200g..20,000g) and recalculates ledger | **Real & Verified** |
| Loaf Count Mode | Loaf Count `-` / `+` Steppers | `loaf_count_dec`, `loaf_count_inc` | Adjusts loaf count by ±1 (1..24) and recalculates total dough | **Real & Verified** |
| Loaf Count Mode | Weight per Loaf `-` / `+` | `weight_per_loaf_dec`, `weight_per_loaf_inc` | Adjusts weight per loaf by ±50g (100g..3,000g) and recalculates | **Real & Verified** |
| Pan / Banneton Mode | Pan Count `-` / `+` & 6 Pan Preset Chips | `pan_count_dec`, `pan_count_inc`, `pan_preset_<name>` | Adjusts pan count and selects 9" Round, 10" Oval, 9x5" Tin, 13x9" Focaccia, 12" Neapolitan, or 10x14" Detroit pan | **Real & Verified** |
| Hydration & Flour Card | True Hydration `-` / `+` | `hydration_decrement_btn`, `hydration_increment_btn` | Adjusts water % by ±1% (45%..110%), animating wheel & updating ledger | **Real & Verified** |
| Hydration & Flour Card | Sea Salt `-` / `+` | `salt_decrement_btn`, `salt_increment_btn` | Adjusts salt % by ±0.1% (0.0%..4.0%) | **Real & Verified** |
| Hydration & Flour Card | Preferment Type Chips (4) | `preferment_chip_<type>` | Switches between `None`, `Levain`, `Poolish`, `Biga` and sets default hydration & flour share | **Real & Verified** |
| Hydration & Flour Card | Preferment Flour Share `-` / `+` | `preferment_pct_dec`, `preferment_pct_inc` | Adjusts preferment flour share by ±2% (2%..45%) when preferment != None | **Real & Verified** |
| Flour Blend Editor | Add Flour Button | `add_flour_btn` | Opens `AddFlourDialog` | **Real & Verified** |
| Flour Blend Editor | Flour Share `-` / `+` & Remove | `flour_dec_<idx>`, `flour_inc_<idx>`, `remove_flour_<idx>` | Adjusts flour share ±5% (removes if ≤5% and >1 flour) or deletes flour from blend | **Real & Verified** |
| Add Flour Dialog | Flour Type Chips (7), Name Field, Confirm, Cancel | `add_flour_type_<type>`, `add_flour_name_input`, `add_flour_confirm_btn`, `add_flour_cancel_btn` | Adds flour to active blend and normalizes wheel slices (localized default flour names fixed in audit) | **Fixed & Verified** |
| Save Formula Dialog | Name, Notes, Category Chips (6), Save, Cancel | `save_formula_name_input`, `save_formula_notes_input`, `save_formula_cat_<cat>`, `save_formula_confirm_btn`, `save_formula_cancel_btn` | Persists custom `BreadFormula` to Room DB and displays localized snackbar | **Real & Verified** |

---

## 3. Formulas Library (`FormulasLibraryScreen.kt`)

| Component | Control / Element | `testTag` | Expected Real Function | Code Status & Notes |
|---|---|---|---|---|
| Search Bar | Search Input | `formula_search_input` | Live-filters 26+ bundled & custom formulas by name, description, English or localized category label | **Fixed & Verified** (added localized category matching) |
| Category Filter Row | `All` + 6 Category Chips | `category_filter_all`, `category_filter_<cat>` | Filters formulas by category; tapping active chip resets to All | **Real & Verified** |
| Empty State Card | Clear Filters Button | `clear_formula_filters_btn` | Clears search query and category filter | **Real & Verified** |
| Formula Card | Card Tap | `formula_card_<id>` | Loads formula into Scale Workbench, persists ID in DataStore, navigates to `Scale` | **Real & Verified** |
| Formula Card | Favorite Heart Toggle | `favorite_btn_<id>` | Toggles `isFavorite` in Room DB | **Real & Verified** |
| Formula Card (Custom) | Delete Trash Icon | `delete_formula_btn_<id>` | Deletes custom formula from Room DB (`isBundled == false` only) | **Real & Verified** |

---

## 4. Bake Tools (`BakeToolsScreen.kt`)

| Subtab / Component | Control / Element | `testTag` | Expected Real Function | Code Status & Notes |
|---|---|---|---|---|
| Subtab Selector | DDT Temp / Fold Timer / Reverse Plan | `bake_subtab_ddt`, `bake_subtab_timer`, `bake_subtab_reverse` | Switches active subtab and persists in `SavedStateHandle` | **Real & Verified** |
| DDT Calculator | Desired Dough Temp `-` / `+` | `ddt_target_dec`, `ddt_target_inc` | Adjusts DDT ±0.5°C and recalculates required water temp & status badge | **Real & Verified** |
| DDT Calculator | Ambient Room Temp `-` / `+` | `ddt_ambient_dec`, `ddt_ambient_inc` | Adjusts ambient temp ±1°C and recalculates | **Real & Verified** |
| DDT Calculator | Flour Temp `-` / `+` | `ddt_flour_dec`, `ddt_flour_inc` | Adjusts flour temp ±1°C and recalculates | **Real & Verified** |
| DDT Calculator | Include Levain / Starter Switch | `ddt_include_starter_switch` | Toggles 4-factor vs 3-factor DDT math and shows/hides starter temp stepper | **Fixed & Verified** (added `weight(1f)` on label for RTL/long locales) |
| DDT Calculator | Starter / Levain Temp `-` / `+` | `ddt_starter_dec`, `ddt_starter_inc` | Adjusts starter temp ±1°C when starter included | **Real & Verified** |
| DDT Calculator | Mixer Friction Preset Chips (4) | `mixer_preset_<preset>` | Applies Hand/Spiral/Stand/Intensive friction factor (°C) and recalculates | **Real & Verified** |
| Fold Timer (Empty) | Start Formula Button | `start_fold_timer_btn` | Starts `ActiveBakeSession` in Room DB, posts notification, updates widget | **Real & Verified** |
| Fold Timer (Active) | Mark Fold Done Button | `mark_fold_done_btn` | Advances `currentStageIndex`, marks stage DONE, updates notification & widget | **Real & Verified** |
| Fold Timer (Active) | +15m Snooze Button | `snooze_15_min_btn` | Extends `nextStageTriggerMs` by +15 min in Room, updates notification & widget, shows snackbar | **Real & Verified** |
| Fold Timer (Active) | Pause / Resume Button | `toggle_pause_bake_btn` | Toggles `isPaused` in Room, preserves remaining seconds, updates widget | **Real & Verified** |
| Fold Timer (Active) | End Bake / Finish & Clear | `end_bake_btn`, `finish_clear_bake_btn` | Clears active bake from Room, cancels notification, updates widget | **Real & Verified** |
| Reverse Plan (Free) | Pro Preview Gate CTA | `unlock_pro_preview_button` | Unlocks Pro Preview locally (or opens SubscriptionScreen if live billing) | **Real & Verified** |
| Reverse Plan (Pro) | Target Oven-Out Hour `-` / `+` | `reverse_oven_hour_dec`, `reverse_oven_hour_inc` | Cycles target oven-out hour (0..23) and recomputes full backward timeline | **Real & Verified** |
| Reverse Plan (Pro) | Kitchen Ambient Temp `-` / `+` | `reverse_ambient_dec`, `reverse_ambient_inc` | Adjusts temp ±1°C and recomputes Q10 fermentation rate & timeline | **Real & Verified** |
| Reverse Plan (Pro) | Cold Retard (Fridge) `-` / `+` | `reverse_retard_dec`, `reverse_retard_inc` | Adjusts cold retard ±2h (0..36h) and updates timeline | **Real & Verified** |
| Starter Tracker (Pro) | Starter Ratio Chips (5) & Log Feed CTA | `starter_ratio_<preset>`, `log_starter_feed_btn` | Selects 1:1:1..1:5:5 and logs starter feed entry to Room DB with snackbar | **Real & Verified** |

---

## 5. Journal & AI Crumb Lab (`JournalAdvisorScreen.kt`)

| Subtab / Component | Control / Element | `testTag` | Expected Real Function | Code Status & Notes |
|---|---|---|---|---|
| Subtab Selector | Bake Journal / AI Crumb Lab | `journal_subtab_log`, `journal_subtab_ai` | Switches active journal subtab | **Fixed & Verified** (changed label `maxLines = 2` to prevent clipping) |
| Free Gate | Pro Preview Gate CTA | `unlock_pro_preview_button` | Unlocks Pro Preview (or opens SubscriptionScreen) | **Real & Verified** |
| Bake Journal (Pro) | Log Bake CTA | `add_journal_entry_btn` | Opens `AddJournalEntryDialog` | **Real & Verified** |
| Add Journal Dialog | Rating `-`/`+`, Humidity `-`/`+`, Notes, Photo Picker, Save, Cancel | `journal_rating_dec/inc`, `journal_humidity_dec/inc`, `journal_crust_input`, `journal_crumb_input`, `pick_crumb_photo_button`, `journal_photo_input`, `save_journal_entry_btn`, `cancel_journal_entry_btn` | Launches Android Photo Picker (`PickVisualMedia`) or accepts tag, saves `BakeJournalEntry` to Room DB | **Real & Verified** |
| Journal Entry Card | Delete Entry Button | `delete_journal_entry_<id>` | Deletes journal entry from Room DB | **Real & Verified** |
| Formula Comparison | Formula A & B Cycle Chips | `compare_chip_a`, `compare_chip_b` | Cycles formulas A/B and updates Hydration, Salt, Bulk Time, Cold Retard, Bake Temp rows | **Real & Verified** |
| AI Crumb Lab (Pro) | Observed Symptom Chips (7) | `symptom_chip_<symptom>` | Selects crumb diagnostic symptom | **Real & Verified** |
| AI Crumb Lab (Pro) | Actual Bulk Fermentation `-` / `+` | `ai_bulk_dec`, `ai_bulk_inc` | Adjusts bulk hours ±0.5h (1.0..18.0h) | **Real & Verified** |
| AI Crumb Lab (Pro) | Notes Field & Diagnose CTA | `ai_notes_input`, `run_ai_diagnosis_btn` | Executes `CrumbHeuristicAdvisorEngine` (FOSS) or Firebase AI Gemini with heuristic fallback (Play) and displays `ai_diagnosis_report_card` | **Real & Verified** |

---

## 6. Settings, Account, Subscription & Legal (`SettingsScreen.kt`, `SettingsAccountDialogs.kt`, `SubscriptionScreen.kt`, `AuthScreen.kt`, `LegalDocumentType.kt`)

| Card / Modal | Control / Element | `testTag` | Expected Real Function | Code Status & Notes |
|---|---|---|---|---|
| FOSS Offline Card | Export Backup / Import Backup | `foss_export_backup_btn`, `foss_import_backup_btn` | Exports JSON recipe pack via `FileProvider` share sheet; opens `ImportJsonDialog` | **Real & Verified** |
| Play Account Card | Sign In / Sync Now / Log Out / Delete Account | `open_auth_btn`, `sync_now_btn`, `logout_btn`, `delete_account_btn` | Opens `AuthScreen`, runs Cloud Sync, opens Logout confirmation, or runs 2-step Delete + Reauth flow | **Real & Verified** |
| Subscription Card | View / Manage Pro Plans | `open_subscription_btn` | Opens full-screen `SubscriptionScreen` | **Real & Verified** |
| Bench Preferences | Celsius, Notifications, Haptics, Dynamic Color Switches | `temp_unit_switch`, `notifications_switch`, `haptics_switch`, `dynamic_color_switch` | Persists each preference in DataStore and updates live UI/theme/unit formatting | **Real & Verified** |
| Bench Preferences | Theme Mode Chips (System, Light, Dark) | `theme_chip_system`, `theme_chip_light`, `theme_chip_dark` | Persists `ThemeMode` in DataStore and updates `CrumbRatioTheme` + edge-to-edge bars | **Real & Verified** |
| Language Card | Language Row & Picker Dialog (System + 13 Locales) | `settings_language_card`, `language_picker_dialog`, `language_option_<tag>`, `language_cancel_btn` | Applies per-app locale via `LocaleManager` (API 33+) or SharedPreferences + `recreate()` | **Real & Verified** |
| Data, Exports & Privacy | Export JSON, Import JSON, Export PDF (Pro), Export PNG (Pro), PDF/PNG Pro Gate (Free) | `export_json_btn`, `import_json_btn`, `export_pdf_btn`, `export_png_btn`, `export_pro_gate_btn` | Generates real JSON/PDF/PNG via `PdfDocument`/`Bitmap` + `FileProvider` chooser or opens Subscription screen | **Real & Verified** |
| Data, Exports & Privacy | Clear Export Cache, Privacy Policy, Terms of Service | `clear_cache_btn`, `confirm_clear_cache_btn`, `privacy_policy_btn`, `terms_of_service_btn` | Opens confirmation dialog to delete cached files; opens `LegalDocumentDialog` | **Real & Verified** |
| Import JSON Dialog | JSON Input, Import, Cancel | `import_json_dialog`, `import_json_input`, `confirm_import_json_btn`, `cancel_import_json_btn` | Parses JSON via `RecipePackCodec`, sanitizes & imports into Room DB (enforcing 512 KB limit) | **Real & Verified** |
| About CrumbRatio | Rate App, Share, Feedback, OSS Licenses | `rate_app_btn`, `share_app_btn`, `feedback_btn`, `oss_licenses_btn` | Launches Store/GitHub URL, Share chooser, `mailto:` chooser, or `LegalDocumentDialog(LICENSES)` | **Real & Verified** |
| Developer / Preview | Expand Header & Pro Preview Switch | `developer_preview_header`, `pro_preview_toggle_switch` | Expands card and toggles `AppTier.FREE` ↔ `AppTier.PRO` persisted in DataStore | **Real & Verified** |
| Subscription Screen | Back, Monthly/Yearly Plan Cards, Primary CTA, Restore, Manage, Terms, Privacy | `subscription_back_btn`, `plan_card_monthly`, `plan_card_yearly`, `subscription_primary_cta`, `restore_purchases_btn`, `manage_subscription_btn`, `subscription_terms_btn`, `subscription_privacy_btn` | Selects plan, toggles Free/Pro preview or launches Play Billing, restores purchases, opens Play Subscriptions URL, opens legal dialogs | **Fixed & Verified** (table column weights adjusted for long translations) |
| Legal Document Dialog | Close Button | `legal_dialog_close_btn` | Dismisses legal dialog cleanly in any locale | **Fixed & Verified** |

---

## 7. Native Android Superpowers

| Superpower | Implementation | Verification |
|---|---|---|
| Glance Home-Screen Widget | `ActiveBakeGlanceWidget` (`active_bake_widget_info.xml`) | Reads live `ActiveBakeSession` from Room DB, localizes via `AppLocaleManager.wrapContext`, launches `MainActivity` directly to Fold Timer tab (`extra_start_tab = "timer"`) |
| Static App Shortcuts | `shortcuts.xml` (`main` & `play`) | `quick_scale`, `ddt_water_temp`, `start_bake` deep-link directly to Scale, DDT, and Timer tabs |
| Fold Timer Notification Actions | `BakeTimerNotificationManager` + `BakeNotificationActionReceiver` | Posts `POST_NOTIFICATIONS` reminder with inline `"Mark Fold Done"` and `"+15 min"` `BroadcastReceiver` actions updating Room + Widget |
| Kitchen Bench Card PDF/PNG Exporter | `RecipeCardExporter` + `FileProvider` | Renders vector `PdfDocument` (595x842) and high-res `Bitmap` PNG (1080x1520) and shares via Android chooser |
