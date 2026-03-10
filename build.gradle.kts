buildscript {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    dependencies {
        classpath("com.google.devtools.ksp:symbol-processing-gradle-plugin:1.9.23-1.0.20")
        classpath("com.google.dagger:hilt-android-gradle-plugin:2.54")
        classpath("com.google.gms:google-services:4.4.4")
        classpath("androidx.navigation:navigation-safe-args-gradle-plugin:2.7.7")
    }
}

plugins {
    id("com.android.application") version "8.3.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.23" apply false
}

tasks.register<Delete>("clean") {
    delete(rootProject.buildDir)
}