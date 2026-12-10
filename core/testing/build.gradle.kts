plugins {
    alias(libs.plugins.composesample.android.library)
}

android {
    namespace = "ru.otus.compose.core.testing"
}

dependencies {
    api(projects.core.data)
    api(projects.core.model)
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
    api(libs.truth)
    api(libs.turbine)
}
