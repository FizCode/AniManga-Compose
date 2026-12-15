import io.gitlab.arturbosch.detekt.Detekt

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.compose) apply false
    alias(libs.plugins.detekt)
    alias(libs.plugins.jetbrains.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
}

detekt {
    toolVersion = "1.23.8"
    config.setFrom(file("config/detekt/detekt.yml"))
    buildUponDefaultConfig = true
    basePath = rootDir.absolutePath
    // The illustrations are generated ImageVector path data, not hand-written code.
    source.setFrom(
        fileTree(rootDir) {
            include("app/src/main/**/*.kt", "core/*/src/main/**/*.kt", "feature/**/src/main/**/*.kt")
            exclude("**/build/**", "core/designsystem/src/main/java/dev/fizcode/designsystem/illustration/**")
        }
    )
}

tasks.withType<Detekt>().configureEach {
    reports {
        xml.required.set(true)
        html.required.set(true)
        sarif.required.set(true)
        md.required.set(true)
    }
}
