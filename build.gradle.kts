plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.jvm) apply false
}

// ktlint runs as its own command-line tool, so it does not depend on the Android plugin's version.
// Rules: .editorconfig. Run by scripts/check.py; `gradlew ktlintFormat` repairs what it can.
val ktlint: Configuration by configurations.creating

dependencies {
    ktlint(libs.ktlint.cli) {
        attributes {
            attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.EXTERNAL))
        }
    }
}

// ktlint matches these at any depth, so the experiments, which stay out of git (WD-34), are left out by name.
val kotlinFiles =
    listOf("*.kts", "app/**/*.kt", "app/*.kts", "core/**/*.kt", "core/*.kts", "!**/build/**", "!prototypes/**")

// ktlint's own Kotlin compiler still uses an old memory call that newer Java versions warn about.
val newJava = JavaVersion.current() >= JavaVersion.VERSION_23
val quietJava = if (newJava) listOf("--sun-misc-unsafe-memory-access=allow") else emptyList()

tasks.register<JavaExec>("ktlintCheck") {
    group = "verification"
    description = "Checks the format of all Kotlin files."
    classpath = ktlint
    mainClass.set("com.pinterest.ktlint.Main")
    jvmArgs(quietJava)
    args(kotlinFiles)
}

tasks.register<JavaExec>("ktlintFormat") {
    group = "formatting"
    description = "Repairs the format of all Kotlin files."
    classpath = ktlint
    mainClass.set("com.pinterest.ktlint.Main")
    jvmArgs(quietJava + "--add-opens=java.base/java.lang=ALL-UNNAMED")
    args(listOf("--format") + kotlinFiles)
}

// A failed test says what it expected, also in the quiet run of scripts/check.py.
subprojects {
    tasks.withType<Test>().configureEach {
        testLogging.quiet {
            events("failed")
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        }
    }
}
