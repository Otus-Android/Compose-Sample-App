import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import ru.otus.compose.buildlogic.library
import ru.otus.compose.buildlogic.libs

class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "composesample.android.library.compose")
            apply(plugin = "composesample.hilt")
            apply(plugin = "org.jetbrains.kotlin.plugin.serialization")

            extensions.configure<LibraryExtension> {
                testOptions.unitTests.isIncludeAndroidResources = true
            }

            dependencies {
                "implementation"(project(":core:designsystem"))

                "implementation"(libs.library("androidx-lifecycle-runtimeCompose"))
                "implementation"(libs.library("androidx-lifecycle-viewModelCompose"))
                "implementation"(libs.library("androidx-hilt-lifecycle-viewModelCompose"))
                "implementation"(libs.library("androidx-navigation3-runtime"))
                "implementation"(libs.library("androidx-compose-material3-adaptive-navigation3"))
                "implementation"(libs.library("kotlinx-serialization-json"))

                "testImplementation"(project(":core:testing"))
                "testImplementation"(libs.library("androidx-compose-ui-test-junit4"))
                "testImplementation"(libs.library("androidx-test-ext-junit"))
                "testImplementation"(libs.library("robolectric"))
                "androidTestImplementation"(libs.library("androidx-compose-ui-test-junit4"))
                "debugImplementation"(libs.library("androidx-compose-ui-test-manifest"))
            }
        }
    }
}
