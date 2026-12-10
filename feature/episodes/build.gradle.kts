plugins {
    alias(libs.plugins.composesample.android.feature)
}

android {
    namespace = "ru.otus.compose.feature.episodes"
}

dependencies {
    implementation(projects.core.data)
}
