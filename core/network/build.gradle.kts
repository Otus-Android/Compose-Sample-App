plugins {
    alias(libs.plugins.composesample.android.library)
    alias(libs.plugins.composesample.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "ru.otus.compose.core.network"
    buildFeatures.buildConfig = true
}

dependencies {
    api(projects.core.model)
    api(libs.coil)

    implementation(libs.coil.network.okhttp)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp.logging)
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.kotlinx.serialization)

    testImplementation(libs.truth)
}
