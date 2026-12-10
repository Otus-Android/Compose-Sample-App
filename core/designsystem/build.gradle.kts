plugins {
    alias(libs.plugins.composesample.android.library.compose)
}

android {
    namespace = "ru.otus.compose.core.designsystem"
}

dependencies {
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.material.iconsCore)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.ui)

    implementation(libs.androidx.compose.material3.adaptive.navigation3)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.retrofit.core)

    testImplementation(libs.junit)
    testImplementation(libs.truth)
}
