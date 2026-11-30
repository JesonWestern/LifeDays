// AGP 9 起内置 Kotlin 支持：不再应用 org.jetbrains.kotlin.android 插件。
// 这里显式把内嵌 KGP 抬到 2.3.10，与下面 Compose 编译器插件版本严格对齐。
buildscript {
    repositories {
        maven { url = uri("https://maven.aliyun.com/repository/public") }
        maven { url = uri("https://maven.aliyun.com/repository/google") }
        google()
        mavenCentral()
    }
    dependencies {
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.3.10")
    }
}

plugins {
    id("com.android.application") version "9.2.1" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.10" apply false
}
