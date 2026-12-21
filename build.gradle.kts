import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile
import org.jmailen.gradle.kotlinter.tasks.LintTask
import org.jmailen.gradle.kotlinter.tasks.FormatTask

@Suppress("DSL_SCOPE_VIOLATION")
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlinter)
    alias(libs.plugins.shadowjar)
    alias(libs.plugins.compose)
    //alias(libs.plugins.compose.hotReload)
}

buildscript {
    repositories {
        mavenCentral()
        maven("https://jitpack.io")
    }

    dependencies {
        // ktlint rules
        classpath("com.github.Suwayomi:Tachidesk-ktlintRules:a8196206b4")
    }
}

group = "suwayomi.tachidesk"
version = "1.0.0"

repositories {
    mavenCentral()
    google()
    maven("https://jitpack.io") {
        // JitPack's KMP root redirect (component.url → the unpublished repo
        // root module) 404s; the POMs list the leaf artifacts directly and
        // resolve cleanly on their own.
        metadataSources {
            mavenPom()
        }
    }
}

java {
    targetCompatibility = JavaVersion.VERSION_17
    sourceCompatibility = JavaVersion.VERSION_17
}

dependencies {
    implementation(libs.bundles.coroutines)
    implementation(libs.settings.core)
    implementation(libs.appdirs)
    implementation(libs.okhttp)

    // Logging
    implementation(libs.slf4japi)
    implementation(libs.logback)
    implementation(libs.kotlinlogging)

    // UI
    implementation(compose.desktop.currentOs)
    implementation(libs.fluent)
    implementation(libs.fluent.icons.core)
    implementation(libs.fluent.decorated.window)

    // Config
    implementation(libs.config)
    implementation(libs.config4k)

    // Test
    testImplementation(libs.kotlin.test.junit5)
    testImplementation(libs.coroutines.test)
}

val MainClass = "suwayomi.tachidesk.launcher.MainKt"

compose.desktop {
    application {
        mainClass = MainClass
    }
}

tasks {
    test {
        useJUnitPlatform()
    }

    withType<KotlinJvmCompile> {
        dependsOn("formatKotlin")
        compilerOptions {
            jvmTarget = JvmTarget.JVM_17
        }
    }

    withType<LintTask> {
        source(files("src/kotlin"))
    }

    withType<FormatTask> {
        source(files("src/kotlin"))
    }

    shadowJar {
        manifest {
            attributes(
                "Main-Class" to MainClass,
                "Implementation-Title" to rootProject.name,
                "Implementation-Vendor" to "The Suwayomi Project",
                "Specification-Version" to project.version.toString(),
            )
        }
        archiveBaseName.set(rootProject.name)
        archiveClassifier.set(null as String?)
        destinationDirectory.set(File("$rootDir/build"))
    }
}

// Per-platform jars: the universal shadowJar carries skiko-awt-runtime-all
// (all six natives); each platform task keeps only its own native.
val skikoNatives = mapOf(
    "windows-x64" to "skiko-windows-x64.dll",
    "windows-arm64" to "skiko-windows-arm64.dll",
    "linux-x64" to "libskiko-linux-x64.so",
    "linux-arm64" to "libskiko-linux-arm64.so",
    "macos-x64" to "libskiko-macos-x64.dylib",
    "macos-arm64" to "libskiko-macos-arm64.dylib",
)

val platformJarTasks = skikoNatives.map { (platform, _) ->
    val runtimeConfiguration = project.configurations.create("skikoRuntime${platform.replace("-", "")}") {
        isCanBeResolved = true
        isCanBeConsumed = false
        extendsFrom(project.configurations.getByName("runtimeClasspath"))
        exclude(group = "org.jetbrains.skiko", module = "skiko-awt-runtime-all")
    }
    project.dependencies.add(
        runtimeConfiguration.name,
        "org.jetbrains.skiko:skiko-awt-runtime-$platform:${libs.versions.skiko.get()}",
    )

    val taskName = "shadowJar" + platform.split("-").joinToString("") { it.replaceFirstChar(Char::uppercase) }
    project.tasks.register<ShadowJar>(taskName) {
        configurations.set(setOf(runtimeConfiguration))
        from(project.sourceSets.getByName("main").output)
        manifest {
            attributes(
                "Main-Class" to MainClass,
                "Implementation-Title" to rootProject.name,
                "Implementation-Vendor" to "The Suwayomi Project",
                "Specification-Version" to project.version.toString(),
            )
        }
        archiveBaseName.set(rootProject.name)
        archiveClassifier.set(platform)
        destinationDirectory.set(File("$rootDir/build"))
    }
}

project.tasks.register("platformJars") {
    group = "build"
    description = "Assembles per-platform shadow jars, each bundling a single skiko native"
    dependsOn(platformJarTasks)
}
