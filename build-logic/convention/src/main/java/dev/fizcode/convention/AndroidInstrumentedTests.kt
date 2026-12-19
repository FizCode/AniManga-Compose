package dev.fizcode.convention

import com.android.build.api.variant.LibraryAndroidComponentsExtension
import org.gradle.api.Project

/**
 * Whether the project has an `androidTest` source folder. Without one, the library convention disables the
 * instrumented tests, so `androidTestImplementation` dependencies would only be ignored (and warned about by AGP).
 */
internal val Project.hasAndroidTestSources: Boolean
    get() = projectDir.resolve("src/androidTest").exists()

/**
 * Disable unnecessary Android instrumented tests for the [project] if there is no `androidTest` folder.
 * Otherwise, these projects would be compiled, packaged, installed and ran only to end-up with the following message:
 *
 * > Starting 0 tests on AVD
 *
 * Note: this could be improved by checking other potential sourceSets based on buildTypes and flavors.
 */
internal fun LibraryAndroidComponentsExtension.disableUnnecessaryAndroidTests(
    project: Project,
) = beforeVariants {
    it.enableAndroidTest = it.enableAndroidTest && project.hasAndroidTestSources
}
