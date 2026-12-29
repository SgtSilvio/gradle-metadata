import org.gradle.kotlin.dsl.support.serviceOf
import org.gradle.plugin.compatibility.compatibility
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    `kotlin-dsl`
    signing
    alias(libs.plugins.pluginPublish)
    alias(libs.plugins.defaults)
    alias(libs.plugins.metadata)
}

group = "io.github.sgtsilvio.gradle"

metadata {
    moduleName = "$group.metadata"
    readableName = "Metadata Gradle Plugin"
    description = "Gradle plugin to ease defining project metadata (urls, license, scm)"
    license {
        apache2()
    }
    developers {
        register("SgtSilvio") {
            fullName = "Silvio Giebl"
        }
    }
    github {
        org = "SgtSilvio"
        issues()
    }
}

kotlin {
    jvmToolchain(25)
    compilerOptions.moduleName = metadata.moduleName
}

tasks.compileKotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_1_8
        apiVersion = KotlinVersion.KOTLIN_2_0
        languageVersion = KotlinVersion.KOTLIN_2_0
    }
}

tasks.compileJava {
    javaCompiler = javaToolchains.compilerFor {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    compileOnly(libs.bnd.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
}

gradlePlugin {
    plugins {
        create("metadata") {
            id = metadata.moduleName.get()
            implementationClass = "${metadata.moduleName.get()}.MetadataPlugin"
            tags = listOf("metadata", "pom", "meta-inf")
            compatibility {
                features {
                    configurationCache = true
                    isolatedProjects = true
                }
            }
        }
    }
}

signing {
    val signingKey = providers.gradleProperty("signingKey").orNull
    val signingPassword = providers.gradleProperty("signingPassword").orNull
    useInMemoryPgpKeys(signingKey, signingPassword)
    isRequired = (signingKey != null) && (signingPassword != null)
}

val pluginTestRepository = publishing.repositories.maven {
    name = "pluginTest"
    url = uri(layout.buildDirectory.dir("pluginTest/repository"))
}

val pluginTestInitScript = tasks.register("pluginTestInitScript") {
    group = "Plugin development"
    description = "Generates the init script for plugin functional tests."

    val repositoryPath = file(pluginTestRepository.url).absolutePath
    inputs.property("repositoryPath", repositoryPath)
    val pluginIds = provider { gradlePlugin.plugins.map { it.id } }
    inputs.property("pluginIds", pluginIds)
    val coordinates = provider {
        (publishing.publications["pluginMaven"] as MavenPublication).run { "$groupId:$artifactId:$version" }
    }
    inputs.property("coordinates", coordinates)
    val outputFile = project.layout.buildDirectory.file("pluginTest/init.gradle.kts")
    outputs.file(outputFile)
    doLast {
        val pluginIdsString = pluginIds.get().joinToString("\", \"", "\"", "\"")
        outputFile.get().asFile.writeText(
            """
            beforeSettings {
                pluginManagement {
                    repositories {
                        maven { url = uri("$repositoryPath") }
                        gradlePluginPortal()
                    }
                    resolutionStrategy {
                        eachPlugin {
                            if ((requested.id.id in listOf($pluginIdsString)) && (requested.version == null)) {
                                useModule("${coordinates.get()}")
                            }
                        }
                    }
                }
            }
            """.trimIndent()
        )
    }
}

testing {
    suites {
        "test"(JvmTestSuite::class) {
            useJUnitJupiter(libs.versions.junit.jupiter)
            targets.configureEach {
                testTask {
                    dependsOn("publishPluginMavenPublicationToPluginTestRepository")
                    inputs.dir(pluginTestRepository.url)
                    val pluginTestInitScriptFile = pluginTestInitScript.map { it.outputs.files.singleFile }
                    inputs.file(pluginTestInitScriptFile)
                    systemProperty("pluginTestInitScript", pluginTestInitScriptFile.get().absolutePath)
                    systemProperty("java.home.8", javaHome(8))
                }
            }
        }
    }
}

afterEvaluate {
    tasks.named<PublishToMavenRepository>("publishPluginMavenPublicationToPluginTestRepository") {
        outputs.dir(repository.url)
        val fileSystemOperations = serviceOf<FileSystemOperations>()
        doFirst {
            fileSystemOperations.delete {
                delete(outputs.files)
            }
        }
    }
}

tasks.withType<PublishToMavenRepository>().configureEach {
    val predicate = provider { (repository.name != "pluginTest") || (publication.name == "pluginMaven") }
    onlyIf("only pluginMaven publication is published to pluginTest repository") { predicate.get() }
}

fun javaHome(javaVersion: Int): String =
    javaToolchains.launcherFor { languageVersion = JavaLanguageVersion.of(javaVersion) }
        .get().metadata.installationPath.asFile.absolutePath
