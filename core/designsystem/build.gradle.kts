plugins {
    alias(libs.plugins.animanga.android.library)
    alias(libs.plugins.animanga.android.library.compose)
}

android {
    namespace = "dev.fizcode.designsystem"

    defaultConfig {
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
}

dependencies {
    implementation(projects.core.common)

    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.ui.graphics)
    debugImplementation(libs.androidx.compose.ui.tooling)
    api(libs.androidx.compose.ui.tooling.preview)

    api(libs.androidx.compose.material.icons.core)
    api(libs.androidx.compose.material.icons.extended)
    api(libs.androidx.ui.text.google.fonts)

    api(libs.coil.compose)
    api(libs.coil.svg)

    api(libs.kotlinx.collections.immutable)
}
