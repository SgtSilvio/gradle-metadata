package io.github.sgtsilvio.gradle.metadata

import org.gradle.api.Project
import org.gradle.kotlin.dsl.get
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jetbrains.kotlin.gradle.plugin.getKotlinPluginVersion

fun setKotlinMetadata(project: Project, metadata: MetadataExtension) {
    val kotlinPluginVersion = project.getKotlinPluginVersion()
    val kotlinPluginVersionParts = kotlinPluginVersion.split('.')
    if ((kotlinPluginVersionParts[0].toInt() == 1) && (kotlinPluginVersionParts[1].toInt() < 9)) {
        project.logger.warn("Metadata Gradle Plugin only supports Kotlin Gradle plugin 1.9.0 and newer but not $kotlinPluginVersion")
        return
    }
    val kotlinExtension = project.extensions["kotlin"] as KotlinJvmProjectExtension
    kotlinExtension.compilerOptions.moduleName.convention(metadata.moduleName)
}
