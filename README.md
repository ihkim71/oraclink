# Oraclink SDK for Android

Oraclink SDK는 Android 앱에 메인, 캠페인, 리워드 화면을 간편하게 통합할 수 있는 라이브러리입니다.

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

## API

Oraclink SDK는 3가지 화면(Activity)과 1개의 유틸리티 클래스를 제공합니다.

### 화면 (Activity)

| API | 설명 |
|-----|------|
| `OraclinkMainWebViewActivity` | 메인 화면 |
| `OraclinkCampaignWebViewActivity` | 캠페인 화면 |
| `OraclinkRewardWebViewActivity` | 리워드 화면 |

각 화면은 `Intent`를 통해 실행합니다.

#### 메인 화면

```java
Intent intent = new Intent(context, OraclinkMainWebViewActivity.class);
startActivity(intent);
```

#### 캠페인 화면

```java
Intent intent = new Intent(context, OraclinkCampaignWebViewActivity.class);
startActivity(intent);
```

#### 리워드 화면

```java
Intent intent = new Intent(context, OraclinkRewardWebViewActivity.class);
startActivity(intent);
```

### WebViewHelper

앱 내에서 자체 WebView를 사용할 때, SDK의 표준 WebView 설정을 적용할 수 있습니다.

```java
WebView webView = findViewById(R.id.myWebView);
WebViewHelper.setup(webView);
webView.loadUrl("https://your-url.com");
```

`setup()`이 적용하는 설정:

| 항목 | 설명 |
|------|------|
| JavaScript | 활성화 |
| DOM Storage | 활성화 (localStorage/sessionStorage) |
| Overview Mode | 화면 크기에 맞게 페이지 축소 |
| Wide Viewport | HTML viewport 메타 태그 지원 |
| Media Autoplay | 사용자 제스처 없이 미디어 재생 허용 |

---

## 라이선스

Copyright (c) Oraclink. All rights reserved.
