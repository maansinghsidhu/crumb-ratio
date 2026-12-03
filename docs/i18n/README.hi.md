# CrumbRatio (क्रम्रेशियो)

> ऑफ़लाइन सार्डो और ब्रेड बेकर प्रतिशत कैलकुलेटर, DDT पानी तापमान गणित और किण्वन फ़ोल्ड शेड्यूलर।

> **भाषाएँ:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | **हिन्दी** | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![Kotlin 2.1](https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Design-757575?style=flat&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](../../LICENSE)
[![F-Droid Ready](https://img.shields.io/badge/F-Droid-1976D2?style=flat&logo=f-droid&logoColor=white)](https://f-droid.org)

**CrumbRatio** कारीगर बेकरों और सार्डो प्रेमियों के लिए एक उच्च-गुणवत्ता वाला ओपन-सोर्स Android ऐप है। यह मल्टी-आटा मिश्रण में सटीक बेकर प्रतिशत, वांछित आटा तापमान (DDT) पानी की गणना, बल्क-किण्वन टाइमर और ऑफ़लाइन फ़ॉर्मूला जर्नल प्रदान करता है।

---

## मुख्य विशेषताएँ

### निःशुल्क स्तर (100% ऑफ़लाइन, शून्य विज्ञापन, शून्य ट्रैकर)
- **बेकर प्रतिशत इंजन**: आटा मिश्रण, सार्डो लेवैन हाइड्रेशन, नमक, पानी और अन्य सामग्री की सटीक गणना।
- **इंटरैक्टिव आटा-मिश्रण व्हील**: अनाज प्रोफ़ाइल का दृश्य विवरण और अनुपात समायोजन।
- **वांछित आटा तापमान (DDT)**: कमरे, आटे, स्टार्टर और घर्षण कारक के आधार पर सटीक पानी तापमान।
- **26+ अंतर्निर्मित रेसिपी**: क्लासिक ऑफ़लाइन आर्टिसन फ़ॉर्मूले।
- **फ़ोल्ड टाइमर और Glance विजेट**: स्थानीय नोटिफ़िकेशन और होम स्क्रीन विजेट।

### Pro उपकरण और वैकल्पिक सुविधाएँ
- **रिवर्स-टाइम बेक प्लानर**: "सुबह 8:00 बजे ओवन से ब्रेड चाहिए" — स्टार्टर फ़ीड, ऑटोलिज़, फ़ोल्ड और कोल्ड रिटार्ड की गणना।
- **स्टार्टर फ़ीडिंग ट्रैकर**: अनुपात लॉग और पीक गतिविधि अनुमान।
- **क्रम्ब जर्नल**: तापमान/नमी नोट्स और फ़ॉर्मूला तुलना।
- **प्रिंट करने योग्य PDF/PNG कार्ड**: रेसिपी कार्ड और JSON पैक साझा करें।
- **AI क्रम्ब ट्रबलशूटर**: किण्वन और हाइड्रेशन निदान (`play` में Gemini, `foss` में ऑफ़लाइन नियम इंजन)।
- **क्लाउड बैकअप**: Play संस्करण में वैकल्पिक Google/ईमेल बैकअप।

---

## गोपनीयता और FOSS गारंटी

| सुविधा | FOSS संस्करण (`foss`) | Play Store संस्करण (`play`) |
| :--- | :--- | :--- |
| **टेलीमेट्री / एनालिटिक्स** | कोई नहीं (0 ट्रैकर) | वैकल्पिक |
| **नेटवर्क आवश्यकता** | 100% ऑफ़लाइन | वैकल्पिक क्लाउड / AI |
| **स्रोत कोड** | पूर्णतः ओपन सोर्स | पूर्णतः ओपन सोर्स |
| **खाता आवश्यक** | कोई नहीं | वैकल्पिक साइन-इन |

---

## बिल्ड और परीक्षण

```bash
./gradlew assembleFossDebug
./gradlew testFossDebugUnitTest
```

Apache-2.0 लाइसेंस के तहत वितरित। विवरण के लिए [LICENSE](../../LICENSE) देखें।
