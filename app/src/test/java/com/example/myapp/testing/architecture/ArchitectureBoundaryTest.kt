package com.example.myapp.testing.architecture

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Executable Clean Architecture Boundary Verification Suite.
 * Asserts strict inward dependency flow without framework leakage in Domain layers.
 */
class ArchitectureBoundaryTest {

    @Test
    fun domainLayer_mustNotContain_androidSdkImports() {
        val rootDir = File(System.getProperty("user.dir") ?: ".")
        val srcDir = File(rootDir, "src/main/java")
        val mainDir = if (srcDir.exists()) srcDir else File(rootDir, "app/src/main/java")

        assertTrue("Main source directory must exist: ${mainDir.absolutePath}", mainDir.exists())

        val domainFiles = mainDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .filter { it.absolutePath.contains("/domain/") }
            .toList()

        assertTrue("Domain layer files should be discovered", domainFiles.isNotEmpty())

        val violations = mutableListOf<String>()

        domainFiles.forEach { file ->
            val forbiddenImports = file.readLines()
                .filter { line ->
                    val trimmed = line.trim()
                    trimmed.startsWith("import android.") || trimmed.startsWith("import androidx.")
                }

            if (forbiddenImports.isNotEmpty()) {
                violations.add("${file.name}: ${forbiddenImports.joinToString(", ")}")
            }
        }

        assertTrue(
            "Clean Architecture Violation: Domain layer must have ZERO Android framework imports! Found violations:\n" +
                    violations.joinToString("\n"),
            violations.isEmpty()
        )
    }

    @Test
    fun presentationLayer_mustNotImport_dataImplementationsDirectly() {
        val rootDir = File(System.getProperty("user.dir") ?: ".")
        val srcDir = File(rootDir, "src/main/java")
        val mainDir = if (srcDir.exists()) srcDir else File(rootDir, "app/src/main/java")

        val presentationFiles = mainDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .filter { it.absolutePath.contains("/presentation/") }
            .toList()

        val violations = mutableListOf<String>()

        presentationFiles.forEach { file ->
            // Presentation screens, routes, and ViewModels must not import concrete data layer implementations
            val forbiddenImports = file.readLines()
                .filter { line ->
                    val trimmed = line.trim()
                    trimmed.startsWith("import ") && trimmed.contains(".data.")
                }

            if (forbiddenImports.isNotEmpty()) {
                violations.add("${file.name}: ${forbiddenImports.joinToString(", ")}")
            }
        }

        assertTrue(
            "Presentation layer must not directly couple to data layer implementations:\n" +
                    violations.joinToString("\n"),
            violations.isEmpty()
        )
    }

    @Test
    fun platformFoundationCoreAndInfra_commonMain_mustNotContain_androidOrJvmConcurrentImports() {
        val rootDir = File(System.getProperty("user.dir") ?: ".")
        val repoRoot = if (File(rootDir, "platform-foundation").exists()) rootDir else rootDir.parentFile
        val kmpDirs = listOf(
            File(repoRoot, "platform-foundation/src/commonMain"),
            File(repoRoot, "platform-core"),
            File(repoRoot, "infrastructure/core/src/commonMain")
        )

        val violations = mutableListOf<String>()
        kmpDirs.filter { it.exists() }.forEach { dir ->
            dir.walkTopDown()
                .filter { it.isFile && it.extension == "kt" && it.absolutePath.contains("commonMain") }
                .forEach { file ->
                    val forbidden = file.readLines().filter { line ->
                        val trimmed = line.trim()
                        trimmed.startsWith("import android.") ||
                            trimmed.startsWith("import androidx.") ||
                            trimmed.startsWith("import org.jetbrains.compose.") ||
                            trimmed.startsWith("import java.util.concurrent.")
                    }
                    if (forbidden.isNotEmpty()) {
                        violations.add("${file.name}: ${forbidden.joinToString(", ")}")
                    }
                }
        }

        assertTrue(
            "KMP commonMain modules must have ZERO Android/Compose/java.util.concurrent imports:\n" +
                violations.joinToString("\n"),
            violations.isEmpty()
        )
    }

    @Test
    fun runtimeModules_mustNotImport_devTools() {
        val rootDir = File(System.getProperty("user.dir") ?: ".")
        val repoRoot = if (File(rootDir, "app").exists()) rootDir else rootDir.parentFile
        val runtimeDirs = listOf("app", "platform-foundation", "platform-core", "infrastructure")
            .map { File(repoRoot, "$it/src") }
            .filter { it.exists() }

        val violations = mutableListOf<String>()
        runtimeDirs.forEach { dir ->
            dir.walkTopDown()
                .filter { it.isFile && it.extension == "kt" }
                .forEach { file ->
                    val forbidden = file.readLines().filter {
                        it.trim().startsWith("import com.example.myapp.devtools.")
                    }
                    if (forbidden.isNotEmpty()) {
                        violations.add("${file.name}: ${forbidden.joinToString(", ")}")
                    }
                }
        }

        assertTrue(
            "Runtime modules must never import dev-tools:\n" + violations.joinToString("\n"),
            violations.isEmpty()
        )
    }

    @Test
    fun featurePresentation_mustUseAppIcons_insteadOfDirectMaterialIcons() {
        val rootDir = File(System.getProperty("user.dir") ?: ".")
        val srcDir = File(rootDir, "src/main/java")
        val mainDir = if (srcDir.exists()) srcDir else File(rootDir, "app/src/main/java")

        val violations = mutableListOf<String>()
        mainDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .filter { it.absolutePath.contains("/features/") && it.absolutePath.contains("/presentation/") }
            .forEach { file ->
                val forbidden = file.readLines().filter {
                    it.trim().startsWith("import androidx.compose.material.icons.")
                }
                if (forbidden.isNotEmpty()) {
                    violations.add("${file.name}: ${forbidden.joinToString(", ")}")
                }
            }

        assertTrue(
            "Feature presentation files must use AppIcons instead of direct Material Icons imports:\n" +
                violations.joinToString("\n"),
            violations.isEmpty()
        )
    }

    @Test
    fun buildFiles_outsideBuildLogic_mustNotHardcodeSdkVersions() {
        val rootDir = File(System.getProperty("user.dir") ?: ".")
        val repoRoot = if (File(rootDir, "build-logic").exists()) rootDir else rootDir.parentFile

        val violations = mutableListOf<String>()
        repoRoot.walkTopDown()
            .filter { it.isFile && it.name == "build.gradle.kts" }
            .filter { !it.absolutePath.contains("/build-logic/") && !it.absolutePath.contains("/build/") }
            .forEach { file ->
                val forbidden = file.readLines().filter { line ->
                    val trimmed = line.trim()
                    trimmed.startsWith("compileSdk") ||
                        trimmed.startsWith("minSdk") ||
                        trimmed.startsWith("targetSdk")
                }
                if (forbidden.isNotEmpty()) {
                    violations.add("${file.path}: ${forbidden.joinToString(", ")}")
                }
            }

        assertTrue(
            "SDK versions must be centralized in build-logic/PlatformBuildConfig.kt:\n" +
                violations.joinToString("\n"),
            violations.isEmpty()
        )
    }
}
