plugins {
    alias(libs.plugins.composesample.android.feature)
}

android {
    namespace = "ru.otus.compose.feature.characters"
}

dependencies {
    implementation(projects.core.data)
    implementation(libs.androidx.paging.compose)

    testImplementation(libs.androidx.paging.testing)
}
