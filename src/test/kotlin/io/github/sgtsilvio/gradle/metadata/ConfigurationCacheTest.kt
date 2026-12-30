package io.github.sgtsilvio.gradle.metadata

import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

/**
 * @author Silvio Giebl
 */
internal class ConfigurationCacheTest {

    @Test
    fun configurationCacheReused(@TempDir projectDir: File) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            """.trimIndent()
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                `maven-publish`
                id("io.github.sgtsilvio.gradle.metadata")
            }
            group = "org.example"
            version = "1.2.3"
            metadata {
                moduleName = "org.example.test"
                readableName = "Test"
                description = "Test is a generic library provided by Example Org"
                url = "https://www.example.org/test"
                docUrl = "https://docs.example.org/test"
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
            publishing.publications.register<MavenPublication>("maven")
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withPluginClasspath()
            .withArguments(
                "generatePomFileForMavenPublication",
                "--configuration-cache",
                "-Dorg.gradle.unsafe.isolated-projects=true",
            )
            .build()

        assertTrue(result.output.contains("Configuration cache entry stored"))
        check(result, projectDir)

        projectDir.resolve("build").deleteRecursively()

        val result2 = GradleRunner.create()
            .withProjectDir(projectDir)
            .withPluginClasspath()
            .withArguments(
                "generatePomFileForMavenPublication",
                "--configuration-cache",
                "-Dorg.gradle.unsafe.isolated-projects=true",
            )
            .build()

        assertTrue(result2.output.contains("Configuration cache entry reused"))
        check(result2, projectDir)
    }

    private fun check(result: BuildResult, projectDir: File) {
        assertEquals(TaskOutcome.SUCCESS, result.task(":generatePomFileForMavenPublication")?.outcome)
        assertEquals(
            """
            <?xml version="1.0" encoding="UTF-8"?>
            <project xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd" xmlns="http://maven.apache.org/POM/4.0.0"
                xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
              <modelVersion>4.0.0</modelVersion>
              <groupId>org.example</groupId>
              <artifactId>test</artifactId>
              <version>1.2.3</version>
              <packaging>pom</packaging>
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
            </project>
            """.trimIndent(),
            projectDir.resolve("build/publications/maven/pom-default.xml").readText().trim(),
        )
    }
}