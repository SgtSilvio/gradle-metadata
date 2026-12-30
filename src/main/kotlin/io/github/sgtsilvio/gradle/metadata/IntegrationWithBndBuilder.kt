package io.github.sgtsilvio.gradle.metadata

import aQute.bnd.gradle.BundleTaskExtension
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPlugin
import org.gradle.kotlin.dsl.configure

internal fun setBndMetadata(project: Project, metadata: MetadataExtensionImpl) {
    project.tasks.named(JavaPlugin.JAR_TASK_NAME) {
        configure<BundleTaskExtension> {
            bnd(metadata.readableName.map { readableName -> "Bundle-Name=$readableName" }.orElse(""))
            bnd(metadata.description.map { description -> "Bundle-Description=$description" }.orElse(""))
            bnd(metadata.moduleName.map { moduleName -> "Automatic-Module-Name=$moduleName" }.orElse(""))
            bnd(metadata.moduleName.map { moduleName -> "Bundle-SymbolicName=$moduleName" }.orElse(""))
            metadata.organization.whenPresent { bnd(name.map { name -> "Bundle-Vendor=$name" }.orElse("")) }
            metadata.license.whenPresent {
                bnd(shortName.zip(fullName.optional(), url.optional()) { shortName, fullName, url ->
                    buildString {
                        append("Bundle-License=$shortName")
                        if (fullName.isPresent) {
                            append(";description=\"${fullName.get()}\"")
                        }
                        if (url.isPresent) {
                            append(";link=\"${url.get()}\"")
                        }
                    }
                }.orElse(""))
            }
            bnd(metadata.docUrl.map { docUrl -> "Bundle-DocURL=$docUrl" }.orElse(""))
            metadata.scm.whenPresent {
                bnd(url.zip(connection, developerConnection) { url, connection, devConnection ->
                    "Bundle-SCM=url=\"$url\";connection=\"$connection\";developerConnection=\"$devConnection\""
                }.orElse(""))
            }
        }
    }
}
