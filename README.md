# Oraclink SDK for Android

Oraclink SDK는 Android 앱에 리워드 오퍼월 화면을 간편하게 통합할 수 있는 라이브러리입니다.

## 요구 사항

- minSdk 26 (Android 8.0) 이상
- Java 11 이상
- AndroidX 사용 프로젝트

---

## 설치

### 1. 저장소 추가

프로젝트의 `settings.gradle`에 Maven 저장소를 추가합니다.

```gradle
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven {
            url 'https://nexus.everyclick.io/repository/oraclink-releases/'
        }
    }
}
```

### 2. 의존성 추가

앱 모듈의 `build.gradle`에 추가합니다.

```gradle
dependencies {
    implementation 'com.oraclink:sdk:1.0.0'
}
```

### 3. 인터넷 권한 확인

앱의 `AndroidManifest.xml`에 인터넷 권한이 선언되어 있는지 확인합니다.

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="com.google.android.gms.permission.AD_ID"/>
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE"/>
```

### 4. ProGuard 설정

앱에서 ProGuard(R8)를 사용하는 경우, `proguard-rules.pro`에 다음 규칙을 추가합니다.

```proguard
-keep class com.oraclink.sdk.**{*;}
-keep interface com.oraclink.sdk.**{*;}
-dontwarn com.oraclink.sdk.**
```

---

## 사용법

### 1. OraclinkReward 초기화

```java
OraclinkReward oraclinkReward = new OraclinkReward();
oraclinkReward.initialize(context, appCode, appUserId, new OraclinkReward.OnOraclinkRewardListener() {
    @Override
    public void onResult(boolean result, String msg) {
        if (result) {
            // 초기화 성공 — 오퍼월을 열 수 있습니다
        } else {
            // 초기화 실패 — msg에 원인이 포함됩니다
        }
    }
});
```

| 파라미터 | 설명 |
|----------|------|
| `context` | Android Context |
| `appCode` | 발급받은 앱 코드 |
| `appUserId` | 앱 내 사용자 고유 ID |
| `listener` | 초기화 결과 콜백 |

### 2. 오퍼월 표시

초기화 성공 후 `OfferwallBuilder`를 사용하여 오퍼월을 띄웁니다.

```java
OfferwallBuilder builder = oraclinkReward.createOfferwallBuilder();
builder.setServer(Server.PRODUCTION);           // 서버 환경 (PRODUCTION / DEVELOPMENT)
builder.setTitle("리워드");                       // 상단 헤더 타이틀
builder.setButtonBackgroundColor("#6200EE");     // 참여하기 버튼 배경색 (선택)
builder.setButtonTextColor("#FFFFFF");           // 참여하기 버튼 텍스트색 (선택)
builder.showOfferwall(context);
```

| 메서드 | 설명 |
|--------|------|
| `setServer(Server)` | 서버 환경 설정 (`PRODUCTION` / `DEVELOPMENT`) |
| `setTitle(String)` | 오퍼월 상단 헤더 타이틀 |
| `setButtonBackgroundColor(String)` | 참여하기 버튼 배경색 (`#RRGGBB` 형식, 기본 `#6200EE`) |
| `setButtonTextColor(String)` | 참여하기 버튼 텍스트색 (`#RRGGBB` 형식, 기본 `#FFFFFF`) |
| `setDebugMode(Mode)` | 디버그 모드 (`DEBUG` / `RELEASE`) |
| `showOfferwall(Context)` | 오퍼월 화면 실행 |

### 전체 예제

```java
OraclinkReward oraclinkReward = new OraclinkReward();
oraclinkReward.initialize(context, appCode, appUserId, (result, msg) -> {
    if (result) {
        OfferwallBuilder builder = oraclinkReward.createOfferwallBuilder();
        builder.setServer(Server.PRODUCTION);
        builder.setTitle("리워드");
        builder.showOfferwall(context);
    }
});
```

---

## 주요 기능

- 캠페인 피드 목록 (카드 형태)
- 캠페인 타입별 탭 필터링 (참여형, 설치형, 쇼핑형, 실행형, 클릭형 등)
- 무한 스크롤 (5개씩 점진적 로딩)
- 캠페인 상세 BottomSheet (참여하기 버튼 → 랜딩 URL 이동)
- 버튼 배경색/텍스트색 커스터마이징

---

## API 참조

| 클래스 | 설명 |
|--------|------|
| `OraclinkReward` | SDK 진입점. 초기화 및 `OfferwallBuilder` 생성 |
| `OfferwallBuilder` | 오퍼월 설정 및 표시 |
| `Constants` | SDK 내부 상수 (Intent Extra 키, 서버 URL 등) |
| `Server` | 서버 환경 enum (`PRODUCTION`, `DEVELOPMENT`) |
| `Mode` | 디버그 모드 enum (`RELEASE`, `DEBUG`) |

---

## 라이선스

Copyright (c) Oraclink. All rights reserved.
