# CrumbRatio (كرمب ريشيو)

> حاسبة نسب الخباز للخبز والخميرة الطبيعية دون اتصال، وحساب حرارة ماء DDT ومجدول طي التخمير.

> **اللغات:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | **العربية**

[![Kotlin 2.1](https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Design-757575?style=flat&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](../../LICENSE)
[![F-Droid Ready](https://img.shields.io/badge/F-Droid-1976D2?style=flat&logo=f-droid&logoColor=white)](https://f-droid.org)

**CrumbRatio** هو تطبيق أندرويد مفتوح المصدر مصمم للخبازين الحرفيين وعشاق الخميرة الطبيعية. يوفر تفصيلاً دقيقًا لنسب الخباز عبر خلطات الدقيق المتعددة، وحسابات حرارة الماء (DDT)، ومؤقتات التخمير الكلي التفاعلية، وسجل وصفات متكامل دون اتصال.

---

## المزايا الرئيسية

### الخطة المجانية (100% دون اتصال، صفر إعلانات، صفر متتبعات)
- **محرك نسبة الخباز**: حساب خلطات الدقيق وترطيب الخميرة الطبيعية/الليفان والملح والماء والإضافات بدقة.
- **عجلة الدقيق التفاعلية**: عرض بصري وتعديل فوري للنسب بين أنواع الحبوب.
- **درجة حرارة العجين المطلوبة (DDT)**: معادلات دقيقة لحرارة الماء تأخذ بالاعتبار حرارة المطبخ والدقيق والبادئ والاحتكاك.
- **أكثر من 26 وصفة مدمجة**: وصفات حرفية كلاسيكية جاهزة دون اتصال.
- **مؤقت الطي وأدوات Glance**: عداد للتخمير والطي مع تنبيهات محلية وأدوات الشاشة الرئيسية.

### أدوات Pro والإضافات الاختيارية
- **مخطط الخَبز العكسي**: «أريد الخبز جاهزًا من الفرن الساعة 8:00 صباحًا» — يحسب تغذية البادئ والأوتوليز والطي والتبريد تلقائيًا.
- **متتبع تغذية البادئ**: سجلات التغذية وتقدير وقت الذروة.
- **سجل اللُّب**: ملاحظات الحرارة والرطوبة ومقارنة الوصفات جنبًا إلى جنب.
- **بطاقات PDF/PNG للطباعة**: تصدير بطاقات الوصفات ومشاركة حزم JSON.
- **مشخص اللُّب بالذكاء الاصطناعي**: تشخيص التخمير والترطيب (Gemini في نسخة `play`، ومحرك قواعد محلي في `foss`).
- **النسخ السحابي**: نسخ احتياطي اختياري عبر Google أو البريد في نسخة Play (`maani-apps`).

---

## الخصوصية وضمان FOSS

| الميزة | نسخة FOSS (`foss`) | نسخة Play Store (`play`) |
| :--- | :--- | :--- |
| **التحليلات / القياس** | لا شيء (0 متتبعات) | اختياري |
| **متطلبات الشبكة** | يعمل 100% دون اتصال | مزامنة سحابية / AI اختيارية |
| **الكود المصدري** | مفتوح المصدر بالكامل | مفتوح المصدر بالكامل |
| **حساب مطلوب** | لا يوجد | تسجيل دخول اختياري |

---

## البناء والاختبار

```bash
./gradlew assembleFossDebug
./gradlew testFossDebugUnitTest
```

يُوزّع بموجب رخصة Apache-2.0. راجع [LICENSE](../../LICENSE) للتفاصيل.
