// core: Android에 의존하지 않는 순수 Kotlin 모듈이에요.
// 퀴즈 묶음 형식, 복습 일정 계산, 오늘의 퀴즈 구성처럼 "규칙"만 담아서 빠르게 테스트할 수 있어요.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.junit)
}
