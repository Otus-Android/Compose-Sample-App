package ru.otus.compose.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmCompilerOptions
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

internal fun Project.configureKotlinAndroid(commonExtension: CommonExtension) {
    val javaVersion = JavaVersion.toVersion(libs.version("javaVersion"))
    commonExtension.apply {
        compileSdk = libs.intVersion("compileSdk")
        defaultConfig.minSdk = libs.intVersion("minSdk")
        compileOptions.sourceCompatibility = javaVersion
        compileOptions.targetCompatibility = javaVersion
    }
    extensions.configure<KotlinAndroidProjectExtension> {
        compilerOptions.configureKotlin(this@configureKotlinAndroid)
        compilerOptions.optIn.add("kotlinx.coroutines.ExperimentalCoroutinesApi")
    }
}

internal fun Project.configureKotlinJvm() {
    val javaVersion = JavaVersion.toVersion(libs.version("javaVersion"))
    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = javaVersion
        targetCompatibility = javaVersion
    }
    extensions.configure<KotlinJvmProjectExtension> {
        compilerOptions.configureKotlin(this@configureKotlinJvm)
    }
}

private fun KotlinJvmCompilerOptions.configureKotlin(project: Project) {
    jvmTarget.set(JvmTarget.fromTarget(project.libs.version("javaVersion")))
    freeCompilerArgs.add("-Xannotation-default-target=param-property")
}
