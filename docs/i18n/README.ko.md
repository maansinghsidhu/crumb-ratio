# CrumbRatio (크럼레이시오)

> 오프라인 사워도우·제빵 베이커스 퍼센티지 계산기, DDT 물 온도 계산 및 발효 폴딩 스케줄러.

> **언어:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | **한국어** | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![Kotlin 2.1](https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Design-757575?style=flat&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](../../LICENSE)
[![F-Droid Ready](https://img.shields.io/badge/F-Droid-1976D2?style=flat&logo=f-droid&logoColor=white)](https://f-droid.org)

**CrumbRatio**는 아티잔 제빵사와 사워도우 애호가를 위한 오픈소스 Android 앱입니다. 다중 밀가루 블렌드의 정확한 베이커스 퍼센티지 분해, 목표 반죽 온도(DDT) 물 계산, 발효 폴딩 타이머 및 오프라인 일지를 제공합니다.

---

## 주요 기능

### 무료 버전 (100% 오프라인, 광고 없음, 추적기 없음)
- **베이커스 퍼센티지 엔진**: 밀가루 배합, 르방/사전발효종 수분율, 소금, 물, 토핑까지 정확하게 계산합니다.
- **인터랙티브 밀가루 휠**: 곡물 비율을 한눈에 보고 즉시 조절합니다.
- **목표 반죽 온도(DDT)**: 실내·밀가루·스타터 온도 및 마찰계수를 반영한 물 온도 계산.
- **26종 이상의 기본 레시피**: 오프라인으로 바로 활용 가능한 아티잔 공식.
- **폴딩 타이머 & Glance 위젯**: 로컬 알림과 홈 화면 위젯 지원.

### Pro 도구 및 선택 기능
- **역산 베이킹 플래너**: "오전 8시에 갓 구운 빵"을 목표로 스타터 급여, 오토리즈, 폴딩, 저온 숙성 시간 자동 산출.
- **스타터 급여 추적기**: 리프레시 기록 및 피크 시간 예측.
- **크럼 일지**: 온습도 메모 및 레시피 나란히 비교.
- **인쇄용 PDF/PNG 카드**: 레시피 카드 내보내기 및 JSON 팩 공유.
- **AI 크럼 문제 해결사**: 발효 시간 및 수분율 진단(`play` 버전 Gemini, `foss` 버전 오프라인 규칙 엔진).
- **클라우드 백업**: Play 에디션에서 선택적 Google/이메일 백업 지원.

---

## 개인정보 보호 및 FOSS 보장

| 항목 | FOSS 버전 (`foss`) | Play 스토어 버전 (`play`) |
| :--- | :--- | :--- |
| **원격 측정 / 분석** | 없음 (추적기 0) | 선택 사항 |
| **네트워크 요구** | 100% 오프라인 동작 | 선택적 클라우드 / AI |
| **소스 코드** | 완전 오픈소스 | 완전 오픈소스 |
| **계정 필수 여부** | 없음 | 선택적 로그인 |

---

## 빌드 및 테스트

```bash
./gradlew assembleFossDebug
./gradlew testFossDebugUnitTest
```

Apache-2.0 라이선스로 배포됩니다. 자세한 내용은 [LICENSE](../../LICENSE)를 참고하세요.
