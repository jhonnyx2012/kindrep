import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.koinCompiler)
}

kotlin {
    android {
        namespace = "com.jhonnyb.recoveroo.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        androidResources {
            enable = true
        }

        withHostTestBuilder {}

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.domain)
            implementation(projects.data)

            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            @Suppress("DEPRECATION")
            implementation(compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.ui.tooling.preview)

            implementation(libs.androidx.lifecycle.viewmodel.compose)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.navigation.compose)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.datetime)

            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.koin.annotations)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
        }

        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.media3.exoplayer)
            implementation(libs.androidx.media3.ui)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.android)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.test)
        }
    }
}

composeCompiler {
    stabilityConfigurationFiles.add(
        rootProject.layout.projectDirectory.file("compose_stability.conf"),
    )
}

dependencies {
    "androidRuntimeClasspath"(libs.compose.ui.tooling)
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.jhonnyb.recoveroo.generated.resources"
}

abstract class VerifyUiArchitectureTask : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sourceRoot: DirectoryProperty

    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val androidSourceRoot: DirectoryProperty

    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val testSourceRoot: DirectoryProperty

    @TaskAction
    fun verify() {
        val rootDirectory = sourceRoot.get().asFile
        val testDirectory = testSourceRoot.get().asFile
        val kotlinFiles = rootDirectory.walkTopDown()
            .filter { file -> file.isFile && file.extension == "kt" }
            .toList()
        val testFilesByName = if (testDirectory.exists()) {
            testDirectory.walkTopDown()
                .filter { file -> file.isFile && file.extension == "kt" }
                .associateBy { it.name }
        } else {
            emptyMap()
        }

        val violations = mutableListOf<String>()
        val composableAnnotationPattern = Regex("""@Composable\b""")
        val previewAnnotationPattern = Regex("""@Preview\b""")
        val hardcodedTextLiteralPattern = Regex("""\bText\s*\(\s*(?:text\s*=\s*)?"[^"]+"""")
        val onIntentSignaturePattern = Regex("""\bfun\s+onIntent\s*\(""")
        val scrollSupportPattern = Regex("""\b(ResponsiveScrollableColumn|verticalScroll|LazyColumn|LazyVerticalGrid)\b""")

        val androidMainDirectory = androidSourceRoot.get().asFile
        if (androidMainDirectory.exists()) {
            androidMainDirectory.walkTopDown()
                .filter { it.isFile && it.extension == "kt" }
                .forEach { file ->
                    if (file.readText().contains("SCREEN_ORIENTATION_PORTRAIT")) {
                        val relativeAndroidPath = file.relativeTo(androidMainDirectory).invariantSeparatorsPath
                        violations += "androidMain/$relativeAndroidPath uses SCREEN_ORIENTATION_PORTRAIT; never lock screens to portrait so phones and tablets rotate freely."
                    }
                }
        }

        kotlinFiles.forEach { file ->
            val relativePath = file.relativeTo(rootDirectory).invariantSeparatorsPath
            val lines = file.readLines()
            val content = lines.joinToString("\n")

            if (lines.size > 700) {
                violations += "$relativePath has ${lines.size} lines (maximum 700 lines per file; split responsibilities cleanly)."
            }

            if (relativePath.startsWith("presentation/") && file.name.endsWith("ViewModel.kt")) {
                if (!onIntentSignaturePattern.containsMatchIn(content)) {
                    violations += "$relativePath must expose 'fun onIntent(...)' to follow the app's Model-View-Intent Unidirectional Data Flow standard."
                }
                val expectedTestFileName = file.nameWithoutExtension + "Test.kt"
                val matchingTestFile = testFilesByName[expectedTestFileName]
                if (matchingTestFile == null || !matchingTestFile.readText().contains("@Test")) {
                    violations += "$relativePath is missing a corresponding unit test suite ($expectedTestFileName with @Test cases) in commonTest."
                }
            }

            val isUserInterfaceOrNavigationFile =
                relativePath.startsWith("ui/") || relativePath.startsWith("navigation/")
            if (isUserInterfaceOrNavigationFile && hardcodedTextLiteralPattern.containsMatchIn(content)) {
                violations += "$relativePath contains a hardcoded Text(\"...\") string literal; localize user-facing text in composeResources/values/strings.xml."
            }

            if (relativePath.startsWith("ui/screens/") && !scrollSupportPattern.containsMatchIn(content)) {
                violations += "$relativePath must support vertical scrolling (ResponsiveScrollableColumn, verticalScroll, or LazyColumn) for landscape compatibility."
            }

            val isVisualUserInterfaceFile =
                relativePath.startsWith("ui/components/") ||
                    relativePath.startsWith("ui/dialogs/") ||
                    relativePath.startsWith("ui/screens/")

            if (isVisualUserInterfaceFile) {
                val composableCount = composableAnnotationPattern.findAll(content).count()
                val previewCount = previewAnnotationPattern.findAll(content).count()

                if (composableCount > 0 && previewCount != 1) {
                    violations += "$relativePath declares $previewCount @Preview function(s); expected exactly 1 @Preview per visual Compose file."
                }
            }
        }

        if (violations.isNotEmpty()) {
            val formattedViolations = violations.joinToString("\n") { " - $it" }
            throw GradleException(
                "UI & Model-View-Intent architecture verification failed:\n$formattedViolations",
            )
        }
    }
}

val verifyUiArchitecture = tasks.register<VerifyUiArchitectureTask>("verifyUiArchitecture") {
    group = "verification"
    description = "Verifies file size bounds, Model-View-Intent ViewModel entry points and test parity, string localization, landscape scrollability, and the single-@Preview-per-file rule."
    sourceRoot.set(layout.projectDirectory.dir("src/commonMain/kotlin/com/jhonnyb/recoveroo"))
    androidSourceRoot.set(layout.projectDirectory.dir("src/androidMain/kotlin/com/jhonnyb/recoveroo"))
    testSourceRoot.set(layout.projectDirectory.dir("src/commonTest/kotlin/com/jhonnyb/recoveroo"))
}

tasks.named("check") {
    dependsOn(verifyUiArchitecture)
}
