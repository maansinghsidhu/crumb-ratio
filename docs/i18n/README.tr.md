# CrumbRatio

> Çevrimdışı ekşi maya ve ekmek fırıncı yüzdesi hesaplayıcı, DDT su sıcaklığı ve fermantasyon katlama zamanlayıcı.

> **Diller:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | **Türkçe** | [العربية](README.ar.md)

[![Kotlin 2.1](https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Design-757575?style=flat&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](../../LICENSE)
[![F-Droid Ready](https://img.shields.io/badge/F-Droid-1976D2?style=flat&logo=f-droid&logoColor=white)](https://f-droid.org)

**CrumbRatio**, artizan fırıncılar ve ekşi maya tutkunları için geliştirilmiş açık kaynaklı bir Android uygulamasıdır. Çoklu un karışımlarında hassas fırıncı yüzdesi hesabı, Hedef Hamur Sıcaklığı (DDT) su matematiği, etkileşimli fermantasyon zamanlayıcıları ve kapsamlı bir çevrimdışı formül günlüğü sunar.

---

## Temel Özellikler

### Ücretsiz Katman (%100 Çevrimdışı, Sıfır Reklam, Sıfır İzleyici)
- **Fırıncı Yüzdesi Motoru**: Un karışımları, aktif ekşi maya/levain hidrasyonu, tuz, su ve katkıları hassas hesaplar.
- **Etkileşimli Un Karışım Çarkı**: Tahıl profilleri arasında görsel dağılım ve anlık oran ayarı.
- **Hedef Hamur Sıcaklığı (DDT)**: Ortam, un, maya sıcaklığı ve sürtünme faktörüne göre su sıcaklığı.
- **26+ Hazır Tarif**: Çevrimdışı kullanıma hazır klasik artizan formüller.
- **Katlama Zamanlayıcı ve Glance Widget**: Yerel bildirimler ve ana ekran widget'ı.

### Pro Araçlar ve İsteğe Bağlı Ekstralar
- **Ters Zamanlı Pişirme Planlayıcı**: "Ekmeği saat 08:00'de fırından çıkarmak istiyorum" — maya besleme, otoliz, katlama ve soğuk mayalanmayı otomatik hesaplar.
- **Maya Besleme Takibi**: Bakım kayıtları ve tahmini zirve süresi.
- **İç Doku Günlüğü**: Sıcaklık/nem notları ve yan yana formül karşılaştırması.
- **Yazdırılabilir PDF/PNG Kartlar**: Tarif kartları ve JSON paketleri dışa aktarın.
- **AI İç Doku Sorun Giderici**: Fermantasyon ve hidrasyon teşhisi (`play` sürümünde Gemini, `foss` sürümünde çevrimdışı kural motoru).
- **Bulut Yedekleme**: Play sürümünde isteğe bağlı Google/E-posta yedeklemesi (`maani-apps`).

---

## Gizlilik ve FOSS Garantisi

| Özellik | FOSS Sürümü (`foss`) | Play Store Sürümü (`play`) |
| :--- | :--- | :--- |
| **Telemetri / Analiz** | Yok (0 izleyici) | İsteğe bağlı |
| **Ağ Gereksinimi** | %100 Çevrimdışı | İsteğe bağlı Bulut / AI |
| **Kaynak Kodu** | Tamamen Açık Kaynak | Tamamen Açık Kaynak |
| **Hesap Zorunluluğu** | Yok | İsteğe bağlı Giriş |

---

## Derleme ve Test

```bash
./gradlew assembleFossDebug
./gradlew testFossDebugUnitTest
```

Apache-2.0 Lisansı altında dağıtılmaktadır. Ayrıntılar için [LICENSE](../../LICENSE) dosyasına bakın.
