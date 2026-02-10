# Oraclink SDK for Android

Oraclink SDK는 Android 앱에 리워드 오퍼월 화면을 간편하게 통합할 수 있는 라이브러리입니다.

## 요구 사항

- minSdk 26 (Android 8.0) 이상
- Java 11 이상
- AndroidX 사용 프로젝트

---

## 설치

### 1. 저장소 추가

프로젝트의 `settings.gradle`에 GitHub Packages 저장소를 추가합니다.

```gradle
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/ihkim71/oraclink")
            credentials {
                username = project.findProperty("gpr.user") ?: System.getenv("GPR_USER")
                password = project.findProperty("gpr.token") ?: System.getenv("GPR_TOKEN")
            }
        }
    }
}
```

### 2. 인증 정보 설정

프로젝트 루트의 `local.properties`에 GitHub 인증 정보를 추가합니다.

```properties
gpr.user=YOUR_GITHUB_USERNAME
gpr.token=YOUR_GITHUB_PERSONAL_ACCESS_TOKEN
```

> Token은 `read:packages` 권한이 필요합니다.
> GitHub > Settings > Developer settings > Personal access tokens 에서 생성할 수 있습니다.

### 3. 의존성 추가

앱 모듈의 `build.gradle`에 추가합니다.

```gradle
dependencies {
    implementation 'com.oraclink:sdk:1.0.0'
}
```

### 4. 인터넷 권한 확인

앱의 `AndroidManifest.xml`에 인터넷 권한이 선언되어 있는지 확인합니다.

```xml
<uses-permission android:name="android.permission.INTERNET" />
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
builder.setAppUniqKey(appUniqKey);
builder.showOfferwall(context);
```

| 메서드 | 설명 |
|--------|------|
| `setAppUniqKey(String)` | 오퍼월 고유 키 설정 |
| `showOfferwall(Context)` | 오퍼월 화면 실행 |

### 전체 예제

```java
OraclinkReward oraclinkReward = new OraclinkReward();
oraclinkReward.initialize(context, appCode, appUserId, new OraclinkReward.OnOraclinkRewardListener() {
    @Override
    public void onResult(boolean result, String msg) {
        if (result) {
            OfferwallBuilder builder = oraclinkReward.createOfferwallBuilder();
            builder.setAppUniqKey(appUniqKey);
            builder.showOfferwall(context);
        }
    }
});
```

---

## API 참조

| 클래스 | 설명 |
|--------|------|
| `OraclinkReward` | SDK 진입점. 초기화 및 `OfferwallBuilder` 생성 |
| `OfferwallBuilder` | 오퍼월 설정 및 표시 |

---

## 라이선스

Copyright (c) Oraclink. All rights reserved.
