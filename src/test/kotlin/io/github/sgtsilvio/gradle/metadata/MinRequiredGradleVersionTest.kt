package io.github.sgtsilvio.gradle.metadata

import io.github.sgtsilvio.gradle.testkit.addArguments
import io.github.sgtsilvio.gradle.testkit.withJavaHome
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

/**
 * @author Silvio Giebl
 */
internal class MinRequiredGradleVersionTest {

    @Test
    fun allPropertiesWork(@TempDir projectDir: File) {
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
            description = "Test is a generic library provided by Example Org"
            metadata {
                moduleName.set("org.example.test")
                readableName.set("Test")
                url.set("https://www.example.org/test")
                docUrl.set("https://docs.example.org/test")
                organization {
                    name.set("Example Org")
                    url.set("https://www.example.org")
                }
                license {
                    apache2()
                }
                developers {
                    register("jdoe") {
                        fullName.set("John Doe")
                        email.set("john.doe@example.org")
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
            .withGradleVersion("7.0")
            .withProjectDir(projectDir)
            .withPluginClasspath()
            .withJavaHome(System.getProperty("java.home.8"))
            .addArguments("generatePomFileForMavenPublication")
            .build()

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