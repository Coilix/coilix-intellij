plugins {
    id("java")
    alias(libs.plugins.kotlin)
    alias(libs.plugins.intellijPlatform)
}

group = "dev.coilix"
version = providers.gradleProperty("pluginVersion").get()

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
    // BasePlatformTestCase is a JUnit 4 TestCase; the vintage engine runs it on the same JUnit Platform as the rest.
    testImplementation("junit:junit:4.13.2")
    testRuntimeOnly("org.junit.vintage:junit-vintage-engine:5.10.1")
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
        pluginVerifier()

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
    // verifyPlugin checks binary compatibility with the IDE the plugin is built against, in CI and before a release.
    pluginVerification {
        ides {
            create(
                org.jetbrains.intellij.platform.gradle.IntelliJPlatformType.IntellijIdea,
                providers.gradleProperty("platformVersion").get(),
            )
        }
    }

    pluginConfiguration {
        ideaVersion {
            sinceBuild = providers.gradleProperty("pluginSinceBuild")
        }

        changeNotes = """
            Fixes `log` and `logF` showing as unresolved with the Scala plugin 2026.3.

            IDE support for the `log` member of `@Slf4s`, and for `logF`, the logger in IO that Coilix adds when
            `dev.coilix.common.logging.IOLogger` is on the classpath.
        """.trimIndent()
    }
}

tasks {
    // Apache-2.0 travels with the binary: LICENSE and NOTICE go to META-INF of the plugin jar.
    jar {
        metaInf {
            from(layout.projectDirectory.file("LICENSE"))
            from(layout.projectDirectory.file("NOTICE"))
        }
    }

    test {
        useJUnitPlatform()
    }

    // The custom plugin repository (ADR-0002): the IDE reads this file and downloads the zip next to it.
    register("updatePluginsXml") {
        group = "intellij platform"
        description = "Writes updatePlugins.xml for the custom plugin repository next to the plugin zip."
        val archiveName = named<Zip>("buildPlugin").flatMap { it.archiveFileName }
        val repositoryUrl = providers.gradleProperty("pluginRepositoryUrl")
        val sinceBuild = providers.gradleProperty("pluginSinceBuild")
        val pluginVersion = version.toString()
        val output = layout.buildDirectory.file("distributions/updatePlugins.xml")
        inputs.property("archiveName", archiveName)
        inputs.property("repositoryUrl", repositoryUrl)
        inputs.property("sinceBuild", sinceBuild)
        inputs.property("pluginVersion", pluginVersion)
        outputs.file(output)
        doLast {
            output.get().asFile.writeText(
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <plugins>
                  <plugin id="dev.coilix.framework" url="${repositoryUrl.get().trimEnd('/')}/${archiveName.get()}" version="$pluginVersion">
                    <idea-version since-build="${sinceBuild.get()}"/>
                    <name>Coilix Framework</name>
                    <vendor url="https://coilix.dev">Coilix</vendor>
                    <description>IDE support for the Coilix framework for Scala 3.</description>
                  </plugin>
                </plugins>
                """.trimIndent() + "\n",
            )
        }
    }

    wrapper {
        gradleVersion = providers.gradleProperty("gradleVersion").get()
    }
}
