// 각 모듈에서 쓰는 플러그인을 한 곳에서 버전 관리해요. 실제 적용은 모듈별 build.gradle.kts에서 해요.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
}
