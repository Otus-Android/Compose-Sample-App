plugins {
    alias(libs.plugins.composesample.jvm.library)
    alias(libs.plugins.composesample.hilt)
}

dependencies {
    api(libs.kotlinx.coroutines.core)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.truth)
    testImplementation(libs.turbine)
}
