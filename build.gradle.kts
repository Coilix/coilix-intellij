plugins {
    id("java")
    alias(libs.plugins.kotlin)
    alias(libs.plugins.intellijPlatform)
}

group = "dev.coilix"
version = "0.1.0-SNAPSHOT"

// Set the JVM language level used to build the project.
kotlin {
    jvmToolchain(21)
}

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

// Read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin.html
dependencies {
    testImplementation(kotlin("test"))
    // Machine-specific overrides (pass with -P or put in ~/.gradle/gradle.properties), e.g. for EAP builds
    // that are not downloadable from JetBrains repositories.
    val platformLocalPath = providers.gradleProperty("platformLocalPath").orNull
    val scalaPluginLocalPath = providers.gradleProperty("scalaPluginLocalPath").orNull

    intellijPlatform {
        if (platformLocalPath.isNullOrBlank()) {
            intellijIdea(providers.gradleProperty("platformVersion"))
        } else {
            local(platformLocalPath)
        }
        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform)

        // Add plugin dependencies for compilation here:
        bundledPlugin("com.intellij.java")
        if (scalaPluginLocalPath.isNullOrBlank()) {
            plugin("org.intellij.scala:${providers.gradleProperty("scalaPluginVersion").get()}")
        } else {
            localPlugin(scalaPluginLocalPath)
        }
    }
}

intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            sinceBuild = providers.gradleProperty("pluginSinceBuild")
        }

        changeNotes = """
            IDE support for the `log` member of `@Slf4s`, and for `logF`, the logger in IO that Coilix adds when
            `dev.coilix.common.logging.IOLogger` is on the classpath.
        """.trimIndent()
    }
}

tasks {
    test {
        // The IDE classpath brings junit-vintage built against a different JUnit Platform; our tests are JUnit 5.
        useJUnitPlatform { excludeEngines("junit-vintage") }
    }

    wrapper {
        gradleVersion = providers.gradleProperty("gradleVersion").get()
    }
}
