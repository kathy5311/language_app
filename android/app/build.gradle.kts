plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.languageapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.languageapp"
        minSdk = 26 // Android 8.0 이상
        targetSdk = 35
        // CI에서는 GitHub Actions 실행 번호를 빌드 번호로 써요. (로컬 빌드는 0)
        // 파이썬의 os.environ.get("GITHUB_RUN_NUMBER", "0") 과 같아요.
        val buildNumber = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 0
        versionCode = maxOf(1, buildNumber)
        versionName = "0.2.0"
        buildConfigField("int", "BUILD_NUMBER", buildNumber.toString())
    }

    // 디버그 APK를 항상 같은 키로 서명해요.
    // CI는 빌드마다 새 디버그 키를 만들기 때문에, 고정하지 않으면 폰에 있는 앱 위에 업데이트가 설치되지 않아요.
    // 개인용 앱의 개발용 키(비밀번호는 Android 기본값 "android")라 비공개 저장소에 둬요. 스토어 배포용 키는 절대 이렇게 두면 안 돼요.
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true // 화면에 버전을 보여주려고 BuildConfig 클래스를 만들어요
    }
    // 퀴즈 묶음의 원본은 저장소의 content/ 폴더예요. 빌드할 때 그대로 앱 assets에 넣어요.
    // (앱 안에서는 assets/packs/en/..., assets/packs/ja/... 로 보여요)
    sourceSets["main"].assets.srcDir("../../content")
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(project(":core"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    debugImplementation(libs.androidx.ui.tooling)

    testImplementation(libs.junit)
}
