package io.github.sgtsilvio.gradle.metadata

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
internal class IntegrationWithKotlinTest {

    @Test
    fun test(@TempDir projectDir: File) {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            """.trimIndent()
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                id("org.jetbrains.kotlin.jvm") version "2.5.0"
                id("io.github.sgtsilvio.gradle.metadata")
            }
            group = "org.example"
            version = "1.2.3"
            metadata {
                moduleName = "org.example.test"
            }
            repositories {
                mavenCentral()
            }
            """.trimIndent()
        )
        projectDir.resolve("src/main/kotlin/org/example/test/Main.kt").apply { parentFile.mkdirs() }.writeText(
            """
            package org.example.test
            fun main() {
                println("Hello, World!")
            }
            """.trimIndent()
        )

        val result = GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("compileKotlin", "--init-script", System.getProperty("pluginTestInitScript"))
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":compileKotlin")?.outcome)
        assertTrue(projectDir.resolve("build/classes/kotlin/main/META-INF/org.example.test.kotlin_module").exists())
    }
}
