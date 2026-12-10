plugins {
    alias(libs.plugins.composesample.android.library)
    alias(libs.plugins.composesample.hilt)
}

android {
    namespace = "ru.otus.compose.core.data"
}

dependencies {
    api(projects.core.common)
    api(projects.core.model)
    api(libs.androidx.paging.common)

    implementation(projects.core.network)
    implementation(libs.androidx.dataStore.preferences)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.truth)
    testImplementation(libs.turbine)
}
