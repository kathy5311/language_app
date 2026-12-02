# android

Android 앱과 핵심 로직이 들어 있는 Gradle 프로젝트예요.

| 모듈 | 내용 |
| --- | --- |
| `core/` | Android에 의존하지 않는 순수 Kotlin. 퀴즈 묶음 형식(JSON), 복습 일정(라이트너 상자), 오늘의 퀴즈 구성 규칙과 테스트 |
| `app/` | Jetpack Compose 앱 |

## 내 컴퓨터에서 열기
1. Android Studio에서 `File > Open`으로 이 `android/` 폴더를 열어요.
2. Gradle 동기화가 끝나면 `app`을 실행해요 (에뮬레이터 또는 USB 연결한 폰).

## 명령어
```bash
./gradlew :core:test          # 핵심 로직 테스트 (빠름, 에뮬레이터 불필요)
./gradlew :app:assembleDebug  # 디버그 APK 빌드
```

## APK 받기
PR이나 main에 푸시하면 GitHub Actions가 APK를 빌드해요.
저장소의 Actions 탭 > 해당 실행 > Artifacts의 `app-debug-apk`를 내려받아 폰에 설치하면 돼요.
