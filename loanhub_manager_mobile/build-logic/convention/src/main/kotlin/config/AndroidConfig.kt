package config

import org.gradle.api.JavaVersion
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

object AndroidConfig {
    const val APPLICATION_ID = "com.dadadadev.loanhub_manager"
    const val APP_NAMESPACE = "com.dadadadev.loanhub_manager"

    const val APP_VERSION_CODE = 1
    const val APP_VERSION_NAME = "1.0"

    const val COMPILE_SDK = 36
    const val TARGET_SDK = 36
    const val MIN_SDK = 26

    val JAVA = JavaVersion.VERSION_17
    val JVM_TARGET = JvmTarget.JVM_17
}
