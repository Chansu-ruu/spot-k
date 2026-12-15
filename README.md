# Spot-K · 스팟케이

한국 거리의 간판으로 한국어를 배우고, 사진 속 간판을 수집하는 학습 프로젝트입니다.

## 프로젝트 구성

| 폴더 | 내용 |
| --- | --- |
| android/ | Kotlin · Jetpack Compose Android 앱 |
| prototype/ | HTML · CSS · JavaScript 웹 프로토타입 |
| docs/ | 기능 명세, 구현 계획 및 검증 기록 |

## 주요 기능

- 카드를 좌우로 넘겨 아는 단어와 복습할 단어를 기록합니다.
- 모르는 단어의 뜻과 한국어 발음을 확인하고 즐겨찾기에 저장합니다.
- 사진 객관식 퀴즈와 설명에 맞는 한글 간판을 연결하는 매칭 퀴즈를 제공합니다.
- 사진 촬영 또는 갤러리에서 선택한 사진을 Google ML Kit 한국어 OCR로 인식합니다.
- 인식 결과를 확인·수정한 뒤 도감에 저장합니다.
- 수집 개수에 따라 브론즈부터 다이아까지 티어가 올라갑니다.
- 프로필, 학습 기록, 저장 단어와 언어 설정을 관리합니다.

## Android 앱 실행

1. Android Studio에서 android/ 폴더를 엽니다.
2. Gradle 동기화를 완료합니다. Android SDK 36과 JDK 17 이상이 필요합니다.
3. 실행 설정 app과 Android 기기 또는 에뮬레이터를 선택합니다.
4. Run을 눌러 설치하고 실행합니다.

최소 Android 버전은 Android 8.0(API 26)입니다. SDK 경로는 각 PC의 android/local.properties로 설정합니다.

## 웹 프로토타입 실행

프로젝트 루트에서 다음 명령을 실행합니다.

    python -m http.server 5173 --directory prototype

브라우저에서 http://localhost:5173 에 접속합니다. Android 앱의 OCR은 Google ML Kit를 사용합니다. 웹 프로토타입의 실행 환경과 지원 범위는 Android 앱과 다릅니다.

## 테스트

프로젝트 루트에서 PowerShell로 핵심 테스트를 실행합니다.

    powershell -NoProfile -ExecutionPolicy Bypass -File android/scripts/run-phase1-tests.ps1

android 폴더에서 Gradle 검사를 실행합니다.

    .\gradlew.bat :app:testDebugUnitTest :app:lintDebug verifyArchitecture

기기를 연결한 뒤 :app:connectedDebugAndroidTest로 Android 데이터베이스 검사를 실행할 수 있습니다. 검증 기록은 docs/에 있습니다.

## 동작 범위

OCR은 사진 속 글자를 인식하며 카테고리는 키워드로 분류합니다. 글꼴, 기울기와 해상도에 따라 오인식할 수 있어 저장 전에 결과를 확인하고 수정할 수 있습니다. 실제 사용자 간 순위 서버 운영은 이 제출본의 검증 범위에 포함되지 않습니다.

사진과 음성 출처는 THIRD_PARTY_NOTICES.md, 사진 메타데이터 및 음성 관련 문서를 확인하세요. 이 저장소는 제3자 자료에 대한 별도의 재사용 권한을 부여하지 않습니다.

발표 자료는 소스와 별도로 제공합니다.
