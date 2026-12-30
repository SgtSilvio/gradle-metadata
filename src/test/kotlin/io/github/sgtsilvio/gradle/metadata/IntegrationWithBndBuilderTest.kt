package io.github.sgtsilvio.gradle.metadata

import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.jar.JarInputStream

class IntegrationWithBndBuilderTest {

    @Test
    fun whenOnlyModuleNameSet_thenOnlySymbolicNameAndAutomaticModuleNameInJarManifest(@TempDir projectDir: File) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            """.trimIndent()
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                id("biz.aQute.bnd.builder") version "7.5.0"
                id("io.github.sgtsilvio.gradle.metadata")
            }
            group = "org.example"
            version = "1.2.3"
            metadata {
                moduleName = "org.example.test"
            }
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("jar", "--init-script", System.getProperty("pluginTestInitScript"))
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":jar")?.outcome)
        projectDir.resolve("build/libs/test-1.2.3.jar").inputStream().use { fis ->
            JarInputStream(fis).use { jis ->
                val attributes = jis.manifest.mainAttributes.mapKeys { it.key.toString() }
                assertEquals(
                    setOf(
                        "Manifest-Version",
                        "Automatic-Module-Name",
                        "Bundle-ManifestVersion",
                        "Bundle-Name",
                        "Bundle-SymbolicName",
                        "Bundle-Version",
                        "Created-By",
                        "Tool",
                    ),
                    attributes.keys,
                )
                assertEquals("org.example.test", attributes["Automatic-Module-Name"])
                assertEquals("org.example.test", attributes["Bundle-Name"])
                assertEquals("org.example.test", attributes["Bundle-SymbolicName"])
                assertEquals("1.2.3", attributes["Bundle-Version"])
            }
        }
    }

    @Test
    fun whenOnlyReadableNameSet_thenOnlyNameInJarManifest(@TempDir projectDir: File) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            """.trimIndent()
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                id("biz.aQute.bnd.builder") version "7.5.0"
                id("io.github.sgtsilvio.gradle.metadata")
            }
            group = "org.example"
            version = "1.2.3"
            metadata {
                readableName = "Test"
            }
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("jar", "--init-script", System.getProperty("pluginTestInitScript"))
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":jar")?.outcome)
        projectDir.resolve("build/libs/test-1.2.3.jar").inputStream().use { fis ->
            JarInputStream(fis).use { jis ->
                val attributes = jis.manifest.mainAttributes.mapKeys { it.key.toString() }
                assertEquals(
                    setOf(
                        "Manifest-Version",
                        "Bundle-ManifestVersion",
                        "Bundle-Name",
                        "Bundle-SymbolicName",
                        "Bundle-Version",
                        "Created-By",
                        "Tool",
                    ),
                    attributes.keys,
                )
                assertEquals("Test", attributes["Bundle-Name"])
                assertEquals("test", attributes["Bundle-SymbolicName"])
                assertEquals("1.2.3", attributes["Bundle-Version"])
            }
        }
    }

    @Test
    fun whenOnlyDescriptionSet_thenOnlyDescriptionInJarManifest(@TempDir projectDir: File) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            """.trimIndent()
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                id("biz.aQute.bnd.builder") version "7.5.0"
                id("io.github.sgtsilvio.gradle.metadata")
            }
            group = "org.example"
            version = "1.2.3"
            description = "Test is a generic library provided by Example Org"
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("jar", "--init-script", System.getProperty("pluginTestInitScript"))
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":jar")?.outcome)
        projectDir.resolve("build/libs/test-1.2.3.jar").inputStream().use { fis ->
            JarInputStream(fis).use { jis ->
                val attributes = jis.manifest.mainAttributes.mapKeys { it.key.toString() }
                assertEquals(
                    setOf(
                        "Manifest-Version",
                        "Bundle-Description",
                        "Bundle-ManifestVersion",
                        "Bundle-Name",
                        "Bundle-SymbolicName",
                        "Bundle-Version",
                        "Created-By",
                        "Tool",
                    ),
                    attributes.keys,
                )
                assertEquals("Test is a generic library provided by Example Org", attributes["Bundle-Description"])
                assertEquals("test", attributes["Bundle-Name"])
                assertEquals("test", attributes["Bundle-SymbolicName"])
                assertEquals("1.2.3", attributes["Bundle-Version"])
            }
        }
    }

    @Test
    fun whenOnlyDocUrlSet_thenOnlyDocUrlInJarManifest(@TempDir projectDir: File) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            """.trimIndent()
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                id("biz.aQute.bnd.builder") version "7.5.0"
                id("io.github.sgtsilvio.gradle.metadata")
            }
            group = "org.example"
            version = "1.2.3"
            metadata {
                docUrl = "https://docs.example.org/test"
            }
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("jar", "--init-script", System.getProperty("pluginTestInitScript"))
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":jar")?.outcome)
        projectDir.resolve("build/libs/test-1.2.3.jar").inputStream().use { fis ->
            JarInputStream(fis).use { jis ->
                val attributes = jis.manifest.mainAttributes.mapKeys { it.key.toString() }
                assertEquals(
                    setOf(
                        "Manifest-Version",
                        "Bundle-DocURL",
                        "Bundle-ManifestVersion",
                        "Bundle-Name",
                        "Bundle-SymbolicName",
                        "Bundle-Version",
                        "Created-By",
                        "Tool",
                    ),
                    attributes.keys,
                )
                assertEquals("https://docs.example.org/test", attributes["Bundle-DocURL"])
                assertEquals("test", attributes["Bundle-Name"])
                assertEquals("test", attributes["Bundle-SymbolicName"])
                assertEquals("1.2.3", attributes["Bundle-Version"])
            }
        }
    }

    @Test
    fun whenOnlyOrganizationNameSet_thenOnlyVendorInJarManifest(@TempDir projectDir: File) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            """.trimIndent()
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                id("biz.aQute.bnd.builder") version "7.5.0"
                id("io.github.sgtsilvio.gradle.metadata")
            }
            group = "org.example"
            version = "1.2.3"
            metadata {
                organization {
                    name = "Example Org"
                }
            }
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("jar", "--init-script", System.getProperty("pluginTestInitScript"))
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":jar")?.outcome)
        projectDir.resolve("build/libs/test-1.2.3.jar").inputStream().use { fis ->
            JarInputStream(fis).use { jis ->
                val attributes = jis.manifest.mainAttributes.mapKeys { it.key.toString() }
                assertEquals(
                    setOf(
                        "Manifest-Version",
                        "Bundle-ManifestVersion",
                        "Bundle-Name",
                        "Bundle-SymbolicName",
                        "Bundle-Vendor",
                        "Bundle-Version",
                        "Created-By",
                        "Tool",
                    ),
                    attributes.keys,
                )
                assertEquals("test", attributes["Bundle-Name"])
                assertEquals("test", attributes["Bundle-SymbolicName"])
                assertEquals("Example Org", attributes["Bundle-Vendor"])
                assertEquals("1.2.3", attributes["Bundle-Version"])
            }
        }
    }

    @Test
    fun whenOnlyLicenseShortNameSet_thenOnlyLicenseInJarManifest(@TempDir projectDir: File) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            """.trimIndent()
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                id("biz.aQute.bnd.builder") version "7.5.0"
                id("io.github.sgtsilvio.gradle.metadata")
            }
            group = "org.example"
            version = "1.2.3"
            metadata {
                license {
                    shortName = "Apache-2.0"
                }
            }
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("jar", "--init-script", System.getProperty("pluginTestInitScript"))
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":jar")?.outcome)
        projectDir.resolve("build/libs/test-1.2.3.jar").inputStream().use { fis ->
            JarInputStream(fis).use { jis ->
                val attributes = jis.manifest.mainAttributes.mapKeys { it.key.toString() }
                assertEquals(
                    setOf(
                        "Manifest-Version",
                        "Bundle-License",
                        "Bundle-ManifestVersion",
                        "Bundle-Name",
                        "Bundle-SymbolicName",
                        "Bundle-Version",
                        "Created-By",
                        "Tool",
                    ),
                    attributes.keys,
                )
                assertEquals("Apache-2.0", attributes["Bundle-License"])
                assertEquals("test", attributes["Bundle-Name"])
                assertEquals("test", attributes["Bundle-SymbolicName"])
                assertEquals("1.2.3", attributes["Bundle-Version"])
            }
        }
    }

    @Test
    fun whenOnlyLicenseShortAndFullNameSet_thenOnlyLicenseInJarManifest(@TempDir projectDir: File) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            """.trimIndent()
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                id("biz.aQute.bnd.builder") version "7.5.0"
                id("io.github.sgtsilvio.gradle.metadata")
            }
            group = "org.example"
            version = "1.2.3"
            metadata {
                license {
                    shortName = "Apache-2.0"
                    fullName = "Apache License 2.0"
                }
            }
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("jar", "--init-script", System.getProperty("pluginTestInitScript"))
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":jar")?.outcome)
        projectDir.resolve("build/libs/test-1.2.3.jar").inputStream().use { fis ->
            JarInputStream(fis).use { jis ->
                val attributes = jis.manifest.mainAttributes.mapKeys { it.key.toString() }
                assertEquals(
                    setOf(
                        "Manifest-Version",
                        "Bundle-License",
                        "Bundle-ManifestVersion",
                        "Bundle-Name",
                        "Bundle-SymbolicName",
                        "Bundle-Version",
                        "Created-By",
                        "Tool",
                    ),
                    attributes.keys,
                )
                assertEquals("Apache-2.0;description=\"Apache License 2.0\"", attributes["Bundle-License"])
                assertEquals("test", attributes["Bundle-Name"])
                assertEquals("test", attributes["Bundle-SymbolicName"])
                assertEquals("1.2.3", attributes["Bundle-Version"])
            }
        }
    }

    @Test
    fun whenOnlyLicenseShortNameAndUrlSet_thenOnlyLicenseInJarManifest(@TempDir projectDir: File) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            """.trimIndent()
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                id("biz.aQute.bnd.builder") version "7.5.0"
                id("io.github.sgtsilvio.gradle.metadata")
            }
            group = "org.example"
            version = "1.2.3"
            metadata {
                license {
                    shortName = "Apache-2.0"
                    url = "https://spdx.org/licenses/Apache-2.0.html"
                }
            }
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("jar", "--init-script", System.getProperty("pluginTestInitScript"))
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":jar")?.outcome)
        projectDir.resolve("build/libs/test-1.2.3.jar").inputStream().use { fis ->
            JarInputStream(fis).use { jis ->
                val attributes = jis.manifest.mainAttributes.mapKeys { it.key.toString() }
                assertEquals(
                    setOf(
                        "Manifest-Version",
                        "Bundle-License",
                        "Bundle-ManifestVersion",
                        "Bundle-Name",
                        "Bundle-SymbolicName",
                        "Bundle-Version",
                        "Created-By",
                        "Tool",
                    ),
                    attributes.keys,
                )
                assertEquals(
                    "Apache-2.0;link=\"https://spdx.org/licenses/Apache-2.0.html\"",
                    attributes["Bundle-License"],
                )
                assertEquals("test", attributes["Bundle-Name"])
                assertEquals("test", attributes["Bundle-SymbolicName"])
                assertEquals("1.2.3", attributes["Bundle-Version"])
            }
        }
    }

    @Test
    fun whenOnlyLicenseApacheSet_thenOnlyLicenseInJarManifest(@TempDir projectDir: File) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            """.trimIndent()
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                id("biz.aQute.bnd.builder") version "7.5.0"
                id("io.github.sgtsilvio.gradle.metadata")
            }
            group = "org.example"
            version = "1.2.3"
            metadata {
                license {
                    apache2()
                }
            }
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("jar", "--init-script", System.getProperty("pluginTestInitScript"))
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":jar")?.outcome)
        projectDir.resolve("build/libs/test-1.2.3.jar").inputStream().use { fis ->
            JarInputStream(fis).use { jis ->
                val attributes = jis.manifest.mainAttributes.mapKeys { it.key.toString() }
                assertEquals(
                    setOf(
                        "Manifest-Version",
                        "Bundle-License",
                        "Bundle-ManifestVersion",
                        "Bundle-Name",
                        "Bundle-SymbolicName",
                        "Bundle-Version",
                        "Created-By",
                        "Tool",
                    ),
                    attributes.keys,
                )
                assertEquals(
                    "Apache-2.0;description=\"Apache License 2.0\";link=\"https://spdx.org/licenses/Apache-2.0.html\"",
                    attributes["Bundle-License"],
                )
                assertEquals("test", attributes["Bundle-Name"])
                assertEquals("test", attributes["Bundle-SymbolicName"])
                assertEquals("1.2.3", attributes["Bundle-Version"])
            }
        }
    }

    @Test
    fun whenOnlyLicenseMitSet_thenOnlyLicenseInJarManifest(@TempDir projectDir: File) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            """.trimIndent()
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                id("biz.aQute.bnd.builder") version "7.5.0"
                id("io.github.sgtsilvio.gradle.metadata")
            }
            group = "org.example"
            version = "1.2.3"
            metadata {
                license {
                    mit()
                }
            }
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("jar", "--init-script", System.getProperty("pluginTestInitScript"))
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":jar")?.outcome)
        projectDir.resolve("build/libs/test-1.2.3.jar").inputStream().use { fis ->
            JarInputStream(fis).use { jis ->
                val attributes = jis.manifest.mainAttributes.mapKeys { it.key.toString() }
                assertEquals(
                    setOf(
                        "Manifest-Version",
                        "Bundle-License",
                        "Bundle-ManifestVersion",
                        "Bundle-Name",
                        "Bundle-SymbolicName",
                        "Bundle-Version",
                        "Created-By",
                        "Tool",
                    ),
                    attributes.keys,
                )
                assertEquals(
                    "MIT;description=\"MIT License\";link=\"https://spdx.org/licenses/MIT.html\"",
                    attributes["Bundle-License"],
                )
                assertEquals("test", attributes["Bundle-Name"])
                assertEquals("test", attributes["Bundle-SymbolicName"])
                assertEquals("1.2.3", attributes["Bundle-Version"])
            }
        }
    }

    @Test
    fun whenOnlyScmSet_thenOnlyScmInJarManifest(@TempDir projectDir: File) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            """.trimIndent()
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                id("biz.aQute.bnd.builder") version "7.5.0"
                id("io.github.sgtsilvio.gradle.metadata")
            }
            group = "org.example"
            version = "1.2.3"
            metadata {
                scm {
                    url = "https://github.com/example/test"
                    connection = "scm:git:https://github.com/example/test.git"
                    developerConnection = "scm:git:https://github.com/example/test.git"
                }
            }
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("jar", "--init-script", System.getProperty("pluginTestInitScript"))
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":jar")?.outcome)
        projectDir.resolve("build/libs/test-1.2.3.jar").inputStream().use { fis ->
            JarInputStream(fis).use { jis ->
                val attributes = jis.manifest.mainAttributes.mapKeys { it.key.toString() }
                assertEquals(
                    setOf(
                        "Manifest-Version",
                        "Bundle-ManifestVersion",
                        "Bundle-Name",
                        "Bundle-SCM",
                        "Bundle-SymbolicName",
                        "Bundle-Version",
                        "Created-By",
                        "Tool",
                    ),
                    attributes.keys,
                )
                assertEquals("test", attributes["Bundle-Name"])
                assertEquals(
                    "url=\"https://github.com/example/test\";connection=\"scm:git:https://github.com/example/test.git\";developerConnection=\"scm:git:https://github.com/example/test.git\"",
                    attributes["Bundle-SCM"],
                )
                assertEquals("test", attributes["Bundle-SymbolicName"])
                assertEquals("1.2.3", attributes["Bundle-Version"])
            }
        }
    }

    @Test
    fun whenOnlyGitHubSet_thenOnlyScmInJarManifest(@TempDir projectDir: File) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            """.trimIndent()
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                id("biz.aQute.bnd.builder") version "7.5.0"
                id("io.github.sgtsilvio.gradle.metadata")
            }
            group = "org.example"
            version = "1.2.3"
            metadata {
                github {}
            }
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("jar", "--init-script", System.getProperty("pluginTestInitScript"))
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":jar")?.outcome)
        projectDir.resolve("build/libs/test-1.2.3.jar").inputStream().use { fis ->
            JarInputStream(fis).use { jis ->
                val attributes = jis.manifest.mainAttributes.mapKeys { it.key.toString() }
                assertEquals(
                    setOf(
                        "Manifest-Version",
                        "Bundle-ManifestVersion",
                        "Bundle-Name",
                        "Bundle-SCM",
                        "Bundle-SymbolicName",
                        "Bundle-Version",
                        "Created-By",
                        "Tool",
                    ),
                    attributes.keys,
                )
                assertEquals("test", attributes["Bundle-Name"])
                assertEquals(
                    "url=\"https://github.com/example/test\";connection=\"scm:git:https://github.com/example/test.git\";developerConnection=\"scm:git:https://github.com/example/test.git\"",
                    attributes["Bundle-SCM"],
                )
                assertEquals("test", attributes["Bundle-SymbolicName"])
                assertEquals("1.2.3", attributes["Bundle-Version"])
            }
        }
    }

    @Test
    fun whenOnlyGitHubOrgAndRepoSet_thenOnlyScmInJarManifest(@TempDir projectDir: File) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            """.trimIndent()
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                id("biz.aQute.bnd.builder") version "7.5.0"
                id("io.github.sgtsilvio.gradle.metadata")
            }
            group = "org.example"
            version = "1.2.3"
            metadata {
                github {
                    org = "example-custom"
                    repo = "test-custom"
                }
            }
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("jar", "--init-script", System.getProperty("pluginTestInitScript"))
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":jar")?.outcome)
        projectDir.resolve("build/libs/test-1.2.3.jar").inputStream().use { fis ->
            JarInputStream(fis).use { jis ->
                val attributes = jis.manifest.mainAttributes.mapKeys { it.key.toString() }
                assertEquals(
                    setOf(
                        "Manifest-Version",
                        "Bundle-ManifestVersion",
                        "Bundle-Name",
                        "Bundle-SCM",
                        "Bundle-SymbolicName",
                        "Bundle-Version",
                        "Created-By",
                        "Tool",
                    ),
                    attributes.keys,
                )
                assertEquals("test", attributes["Bundle-Name"])
                assertEquals(
                    "url=\"https://github.com/example-custom/test-custom\";connection=\"scm:git:https://github.com/example-custom/test-custom.git\";developerConnection=\"scm:git:https://github.com/example-custom/test-custom.git\"",
                    attributes["Bundle-SCM"],
                )
                assertEquals("test", attributes["Bundle-SymbolicName"])
                assertEquals("1.2.3", attributes["Bundle-Version"])
            }
        }
    }

    @Test
    fun whenGitHubAndScmSet_thenScmTakesPrecedenceOverGitHubInJarManifest(@TempDir projectDir: File) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            """.trimIndent()
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                id("biz.aQute.bnd.builder") version "7.5.0"
                id("io.github.sgtsilvio.gradle.metadata")
            }
            group = "org.example"
            version = "1.2.3"
            metadata {
                scm {
                    url = "https://github-custom.com/example/test"
                    connection = "scm:git:https://github-custom.com/example/test.git"
                    developerConnection = "scm:git:https://github-custom.com/example/test.git"
                }
                github {}
            }
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("jar", "--init-script", System.getProperty("pluginTestInitScript"))
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":jar")?.outcome)
        projectDir.resolve("build/libs/test-1.2.3.jar").inputStream().use { fis ->
            JarInputStream(fis).use { jis ->
                val attributes = jis.manifest.mainAttributes.mapKeys { it.key.toString() }
                assertEquals(
                    setOf(
                        "Manifest-Version",
                        "Bundle-ManifestVersion",
                        "Bundle-Name",
                        "Bundle-SCM",
                        "Bundle-SymbolicName",
                        "Bundle-Version",
                        "Created-By",
                        "Tool",
                    ),
                    attributes.keys,
                )
                assertEquals("test", attributes["Bundle-Name"])
                assertEquals(
                    "url=\"https://github-custom.com/example/test\";connection=\"scm:git:https://github-custom.com/example/test.git\";developerConnection=\"scm:git:https://github-custom.com/example/test.git\"",
                    attributes["Bundle-SCM"],
                )
                assertEquals("test", attributes["Bundle-SymbolicName"])
                assertEquals("1.2.3", attributes["Bundle-Version"])
            }
        }
    }

    @Test
    fun whenAllPropertiesSet_thenAllPropertiesInJarManifest(@TempDir projectDir: File) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            """.trimIndent()
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                id("biz.aQute.bnd.builder") version "7.5.0"
                id("io.github.sgtsilvio.gradle.metadata")
            }
            group = "org.example"
            version = "1.2.3"
            metadata {
                moduleName = "org.example.test"
                readableName = "Test"
                description = "Test is a generic library provided by Example Org"
                docUrl = "https://docs.example.org/test"
                organization {
                    name = "Example Org"
                    url = "https://www.example.org"
                }
                license {
                    apache2()
                }
                github {}
            }
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("jar", "--init-script", System.getProperty("pluginTestInitScript"))
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":jar")?.outcome)
        projectDir.resolve("build/libs/test-1.2.3.jar").inputStream().use { fis ->
            JarInputStream(fis).use { jis ->
                val attributes = jis.manifest.mainAttributes.mapKeys { it.key.toString() }
                assertEquals(
                    setOf(
                        "Manifest-Version",
                        "Automatic-Module-Name",
                        "Bundle-Description",
                        "Bundle-DocURL",
                        "Bundle-License",
                        "Bundle-ManifestVersion",
                        "Bundle-Name",
                        "Bundle-SCM",
                        "Bundle-SymbolicName",
                        "Bundle-Vendor",
                        "Bundle-Version",
                        "Created-By",
                        "Tool",
                    ),
                    attributes.keys,
                )
                assertEquals("org.example.test", attributes["Automatic-Module-Name"])
                assertEquals("Test is a generic library provided by Example Org", attributes["Bundle-Description"])
                assertEquals("https://docs.example.org/test", attributes["Bundle-DocURL"])
                assertEquals(
                    "Apache-2.0;description=\"Apache License 2.0\";link=\"https://spdx.org/licenses/Apache-2.0.html\"",
                    attributes["Bundle-License"],
                )
                assertEquals("Test", attributes["Bundle-Name"])
                assertEquals(
                    "url=\"https://github.com/example/test\";connection=\"scm:git:https://github.com/example/test.git\";developerConnection=\"scm:git:https://github.com/example/test.git\"",
                    attributes["Bundle-SCM"],
                )
                assertEquals("org.example.test", attributes["Bundle-SymbolicName"])
                assertEquals("Example Org", attributes["Bundle-Vendor"])
                assertEquals("1.2.3", attributes["Bundle-Version"])
            }
        }
    }
}
