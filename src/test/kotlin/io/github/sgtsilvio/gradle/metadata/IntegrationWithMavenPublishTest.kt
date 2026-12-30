package io.github.sgtsilvio.gradle.metadata

import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

/**
 * @author Silvio Giebl
 */
internal class IntegrationWithMavenPublishTest {

    @TempDir
    private lateinit var projectDir: File

    private fun test(buildFileContent: String, expectedPomFileContent: String) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            """.trimIndent()
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            |plugins {
            |    `maven-publish`
            |    id("io.github.sgtsilvio.gradle.metadata")
            |}
            |group = "org.example"
            |version = "1.2.3"
            |$buildFileContent
            |publishing.publications.register<MavenPublication>("maven")
            """.trimMargin()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withPluginClasspath()
            .withArguments("generatePomFileForMavenPublication")
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":generatePomFileForMavenPublication")?.outcome)
        assertEquals(
            """
            |<?xml version="1.0" encoding="UTF-8"?>
            |<project xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd" xmlns="http://maven.apache.org/POM/4.0.0"
            |    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
            |  <modelVersion>4.0.0</modelVersion>
            |  <groupId>org.example</groupId>
            |  <artifactId>test</artifactId>
            |  <version>1.2.3</version>
            |  <packaging>pom</packaging>
            |${expectedPomFileContent.prependIndent("  ")}
            |</project>
            """.trimMargin(),
            projectDir.resolve("build/publications/maven/pom-default.xml").readText().trim(),
        )
    }

    @Test
    fun whenOnlyDescriptionSet_thenOnlyDescriptionInPom() {
        test(
            """
            description = "Test is a generic library provided by Example Org"
            """.trimIndent(),
            """
            <description>Test is a generic library provided by Example Org</description>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyReadableNameSet_thenOnlyNameInPom() {
        test(
            """
            metadata {
                readableName = "Test"
            }
            """.trimIndent(),
            """
            <name>Test</name>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyUrlSet_thenOnlyUrlInPom() {
        test(
            """
            metadata {
                url = "https://www.example.org/test"
            }
            """.trimIndent(),
            """
            <url>https://www.example.org/test</url>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyOrganizationNameSet_thenOnlyOrganizationNameInPom() {
        test(
            """
            metadata {
                organization {
                    name = "Example Org"
                }
            }
            """.trimIndent(),
            """
            <organization>
              <name>Example Org</name>
            </organization>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyOrganizationUrlSet_thenOnlyOrganizationUrlInPom() {
        test(
            """
            metadata {
                organization {
                    url = "https://www.example.org"
                }
            }
            """.trimIndent(),
            """
            <organization>
              <url>https://www.example.org</url>
            </organization>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyLicenseShortNameSet_thenOnlyLicenseNameInPom() {
        test(
            """
            metadata {
                license {
                    shortName = "Apache-2.0"
                }
            }
            """.trimIndent(),
            """
            <licenses>
              <license>
                <name>Apache-2.0</name>
              </license>
            </licenses>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyLicenseUrlSet_thenOnlyLicenseUrlInPom() {
        test(
            """
            metadata {
                license {
                    url = "https://spdx.org/licenses/Apache-2.0.html"
                }
            }
            """.trimIndent(),
            """
            <licenses>
              <license>
                <url>https://spdx.org/licenses/Apache-2.0.html</url>
              </license>
            </licenses>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyLicenseApacheSet_thenOnlyLicenseInPom() {
        test(
            """
            metadata {
                license {
                    apache2()
                }
            }
            """.trimIndent(),
            """
            <licenses>
              <license>
                <name>Apache-2.0</name>
                <url>https://spdx.org/licenses/Apache-2.0.html</url>
              </license>
            </licenses>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyLicenseMitSet_thenOnlyLicenseInPom() {
        test(
            """
            metadata {
                license {
                    mit()
                }
            }
            """.trimIndent(),
            """
            <licenses>
              <license>
                <name>MIT</name>
                <url>https://spdx.org/licenses/MIT.html</url>
              </license>
            </licenses>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyDeveloperIdSet_thenOnlyDeveloperIdInPom() {
        test(
            """
            metadata {
                developers {
                    register("jdoe")
                }
            }
            """.trimIndent(),
            """
            <developers>
              <developer>
                <id>jdoe</id>
              </developer>
            </developers>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyDeveloperIdAndFullNameSet_thenOnlyDeveloperIdAndNameInPom() {
        test(
            """
            metadata {
                developers {
                    register("jdoe") {
                        fullName = "John Doe"
                    }
                }
            }
            """.trimIndent(),
            """
            <developers>
              <developer>
                <id>jdoe</id>
                <name>John Doe</name>
              </developer>
            </developers>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyDeveloperIdAndEmailSet_thenOnlyDeveloperIdAndEmailInPom() {
        test(
            """
            metadata {
                developers {
                    register("jdoe") {
                        email = "john.doe@example.org"
                    }
                }
            }
            """.trimIndent(),
            """
            <developers>
              <developer>
                <id>jdoe</id>
                <email>john.doe@example.org</email>
              </developer>
            </developers>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyMultipleDevelopersSet_thenOnlyMultipleDevelopersInPom() {
        test(
            """
            metadata {
                developers {
                    register("jdoe1") {
                        fullName = "John Doe1"
                        email = "john.doe1@example.org"
                    }
                    register("jdoe2") {
                        fullName = "John Doe2"
                        email = "john.doe2@example.org"
                    }
                }
            }
            """.trimIndent(),
            """
            <developers>
              <developer>
                <id>jdoe1</id>
                <name>John Doe1</name>
                <email>john.doe1@example.org</email>
              </developer>
              <developer>
                <id>jdoe2</id>
                <name>John Doe2</name>
                <email>john.doe2@example.org</email>
              </developer>
            </developers>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyScmUrlSet_thenOnlyScmUrlInPom() {
        test(
            """
            metadata {
                scm {
                    url = "https://github.com/example/test.git"
                }
            }
            """.trimIndent(),
            """
            <scm>
              <url>https://github.com/example/test.git</url>
            </scm>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyScmConnectionSet_thenOnlyScmConnectionInPom() {
        test(
            """
            metadata {
                scm {
                    connection = "scm:git:https://github.com/example/test.git"
                }
            }
            """.trimIndent(),
            """
            <scm>
              <connection>scm:git:https://github.com/example/test.git</connection>
            </scm>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyScmDeveloperConnectionSet_thenOnlyScmDeveloperConnectionInPom() {
        test(
            """
            metadata {
                scm {
                    developerConnection = "scm:git:https://github.com/example/test.git"
                }
            }
            """.trimIndent(),
            """
            <scm>
              <developerConnection>scm:git:https://github.com/example/test.git</developerConnection>
            </scm>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyIssueManagementSystemSet_thenOnlyIssueManagementSystemInPom() {
        test(
            """
            metadata {
                issueManagement {
                    system = "GitHub Issues"
                }
            }
            """.trimIndent(),
            """
            <issueManagement>
              <system>GitHub Issues</system>
            </issueManagement>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyIssueManagementUrlSet_thenOnlyIssueManagementUrlInPom() {
        test(
            """
            metadata {
                issueManagement {
                    url = "https://github.com/example/test/issues"
                }
            }
            """.trimIndent(),
            """
            <issueManagement>
              <url>https://github.com/example/test/issues</url>
            </issueManagement>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyGitHubSet_thenOnlyUrlAndScmInPom() {
        test(
            """
            metadata {
                github {}
            }
            """.trimIndent(),
            """
            <url>https://github.com/example/test</url>
            <scm>
              <connection>scm:git:https://github.com/example/test.git</connection>
              <developerConnection>scm:git:https://github.com/example/test.git</developerConnection>
              <url>https://github.com/example/test.git</url>
            </scm>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyGitHubOrgAndRepoSet_thenOnlyUrlAndScmInPom() {
        test(
            """
            metadata {
                github {
                    org = "example-custom"
                    repo = "test-custom"
                }
            }
            """.trimIndent(),
            """
            <url>https://github.com/example-custom/test-custom</url>
            <scm>
              <connection>scm:git:https://github.com/example-custom/test-custom.git</connection>
              <developerConnection>scm:git:https://github.com/example-custom/test-custom.git</developerConnection>
              <url>https://github.com/example-custom/test-custom.git</url>
            </scm>
            """.trimIndent(),
        )
    }

    @Test
    fun whenGitHubAndUrlSet_thenUrlTakesPrecedenceOverGitHubInPom() {
        test(
            """
            metadata {
                url = "https://www.example.org/test"
                github {}
            }
            """.trimIndent(),
            """
            <url>https://www.example.org/test</url>
            <scm>
              <connection>scm:git:https://github.com/example/test.git</connection>
              <developerConnection>scm:git:https://github.com/example/test.git</developerConnection>
              <url>https://github.com/example/test.git</url>
            </scm>
            """.trimIndent(),
        )
    }

    @Test
    fun whenGitHubAndScmSet_thenScmTakesPrecedenceOverGitHubInPom() {
        test(
            """
            metadata {
                scm {
                    url = "https://github-custom.com/example/test.git"
                    connection = "scm:git:https://github-custom.com/example/test.git"
                    developerConnection = "scm:git:https://github-custom.com/example/test.git"
                }
                github {}
            }
            """.trimIndent(),
            """
            <url>https://github.com/example/test</url>
            <scm>
              <connection>scm:git:https://github-custom.com/example/test.git</connection>
              <developerConnection>scm:git:https://github-custom.com/example/test.git</developerConnection>
              <url>https://github-custom.com/example/test.git</url>
            </scm>
            """.trimIndent(),
        )
    }

    @Test
    fun whenOnlyGitHubWithIssuesSet_thenOnlyUrlAndScmAndIssueManagementInPom() {
        test(
            """
            metadata {
                github {
                    issues()
                }
            }
            """.trimIndent(),
            """
            <url>https://github.com/example/test</url>
            <scm>
              <connection>scm:git:https://github.com/example/test.git</connection>
              <developerConnection>scm:git:https://github.com/example/test.git</developerConnection>
              <url>https://github.com/example/test.git</url>
            </scm>
            <issueManagement>
              <system>GitHub Issues</system>
              <url>https://github.com/example/test/issues</url>
            </issueManagement>
            """.trimIndent(),
        )
    }

    @Test
    fun whenGitHubWithIssuesAndIssueManagementSet_thenIssueManagementTakesPrecedenceOverGitHubInPom() {
        test(
            """
            metadata {
                issueManagement {
                    system = "GitHub Custom Issues"
                    url = "https://github-custom.com/example/test/issues"
                }
                github {
                    issues()
                }
            }
            """.trimIndent(),
            """
            <url>https://github.com/example/test</url>
            <scm>
              <connection>scm:git:https://github.com/example/test.git</connection>
              <developerConnection>scm:git:https://github.com/example/test.git</developerConnection>
              <url>https://github.com/example/test.git</url>
            </scm>
            <issueManagement>
              <system>GitHub Custom Issues</system>
              <url>https://github-custom.com/example/test/issues</url>
            </issueManagement>
            """.trimIndent(),
        )
    }

    @Test
    fun whenAllPropertiesSet_thenAllPropertiesInPom() {
        test(
            """
            metadata {
                readableName = "Test"
                description = "Test is a generic library provided by Example Org"
                url = "https://www.example.org/test"
                organization {
                    name = "Example Org"
                    url = "https://www.example.org"
                }
                license {
                    apache2()
                }
                developers {
                    register("jdoe") {
                        fullName = "John Doe"
                        email = "john.doe@example.org"
                    }
                }
                github {
                    issues()
                }
            }
            """.trimIndent(),
            """
            <name>Test</name>
            <description>Test is a generic library provided by Example Org</description>
            <url>https://www.example.org/test</url>
            <organization>
              <name>Example Org</name>
              <url>https://www.example.org</url>
            </organization>
            <licenses>
              <license>
                <name>Apache-2.0</name>
                <url>https://spdx.org/licenses/Apache-2.0.html</url>
              </license>
            </licenses>
            <developers>
              <developer>
                <id>jdoe</id>
                <name>John Doe</name>
                <email>john.doe@example.org</email>
              </developer>
            </developers>
            <scm>
              <connection>scm:git:https://github.com/example/test.git</connection>
              <developerConnection>scm:git:https://github.com/example/test.git</developerConnection>
              <url>https://github.com/example/test.git</url>
            </scm>
            <issueManagement>
              <system>GitHub Issues</system>
              <url>https://github.com/example/test/issues</url>
            </issueManagement>
            """.trimIndent(),
        )
    }
}