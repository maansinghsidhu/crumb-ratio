# CrumbRatio

> Kalkulator persentase baker sourdough & roti offline, hitung suhu air DDT & penjadwal lipatan fermentasi.

> **Bahasa:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | **Bahasa Indonesia** | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![Kotlin 2.1](https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Design-757575?style=flat&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](../../LICENSE)
[![F-Droid Ready](https://img.shields.io/badge/F-Droid-1976D2?style=flat&logo=f-droid&logoColor=white)](https://f-droid.org)

**CrumbRatio** adalah aplikasi Android open-source yang dirancang untuk pembuat roti artisan dan penggemar sourdough. Aplikasi ini menyediakan perhitungan persentase baker lintas campuran multi-tepung, kalkulasi suhu air Desired Dough Temperature (DDT), timer fermentasi interaktif, dan jurnal formula offline lengkap.

---

## Fitur Utama

### Tingkat Gratis (100% Offline, Tanpa Iklan, Tanpa Pelacak)
- **Mesin Persentase Baker**: Hitung campuran tepung, hidrasi starter/levain, garam, air, dan isian secara presisi.
- **Roda Campuran Tepung Interaktif**: Visualisasi dan penyesuaian rasio antar profil biji-bijian.
- **Desired Dough Temperature (DDT)**: Rumus suhu air memperhitungkan suhu ruang, tepung, starter, dan gesekan mixer.
- **26+ Resep Bawaan**: Formula artisan klasik siap pakai secara offline.
- **Timer Lipatan & Widget Glance**: Pengatur waktu fermentasi dengan notifikasi lokal dan widget layar utama.

### Alat Pro & Ekstra Opsional
- **Perencana Panggang Mundur**: "Roti keluar dari oven jam 08:00" — menghitung jadwal beri makan starter, autolisis, lipatan, dan cold retard.
- **Pelacak Pemberian Makan Starter**: Catatan pemeliharaan dan estimasi puncak aktivitas.
- **Jurnal Remah**: Linimasa catatan suhu/kelembapan dan perbandingan formula berdampingan.
- **Kartu PDF/PNG Siap Cetak**: Ekspor kartu resep dan bagikan paket JSON.
- **Pemecah Masalah Remah AI**: Diagnosa waktu fermentasi dan hidrasi (Gemini di `play`, mesin aturan offline di `foss`).
- **Cadangan Cloud**: Cadangan aman Google/Email opsional di edisi Play (`maani-apps`).

---

## Privasi & Jaminan FOSS

| Fitur | Varian FOSS (`foss`) | Varian Play Store (`play`) |
| :--- | :--- | :--- |
| **Telemetri / Analitik** | Tidak ada (0 pelacak) | Opsional |
| **Kebutuhan Jaringan** | 100% Offline | Sinkronisasi Cloud / AI Opsional |
| **Kode Sumber** | Sepenuhnya Open Source | Sepenuhnya Open Source |
| **Wajib Akun** | Tidak ada | Masuk Google Opsional |

---

## Membangun & Menguji

```bash
./gradlew assembleFossDebug
./gradlew testFossDebugUnitTest
```

Didistribusikan di bawah Lisensi Apache-2.0. Lihat [LICENSE](../../LICENSE) untuk detailnya.
