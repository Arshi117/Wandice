// The rules of Wandice: plain Kotlin, no Android and no network (architecture v2, section 5).
// A plain JVM module cannot see Android classes, so the compiler holds the first half.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        allWarningsAsErrors.set(true)
    }
}

// Run by hand against the live map tiles, never by scripts/check.py: gradlew.bat :core:liveTiles, :core:liveCities
val live: SourceSet by sourceSets.creating {
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}

configurations[live.implementationConfigurationName].extendsFrom(configurations.implementation.get())

dependencies {
    // Only its reader for the wire format map tiles use; no generated code.
    implementation(libs.protobuf.javalite)

    testImplementation(libs.kotlin.test.junit)
}

tasks.test {
    val samples = rootProject.layout.projectDirectory.dir("contracts/tiles")
    inputs.dir(samples)
    systemProperty("wandice.tiles", samples.asFile.path)
}

tasks.register<JavaExec>("liveCities") {
    group = "verification"
    description = "Counts the live places in the centre of every city of the world mode."
    classpath = live.runtimeClasspath
    mainClass.set("app.wandice.live.LiveCitiesKt")
    jvmArgs("-Dstdout.encoding=UTF-8")
}

tasks.register<JavaExec>("liveTiles") {
    group = "verification"
    description = "Loads live tiles for Kuala Lumpur and Guilin, compares the counts and prints 30 draws of each."
    classpath = live.runtimeClasspath
    mainClass.set("app.wandice.live.LiveTilesKt")
    jvmArgs("-Dstdout.encoding=UTF-8")
    args(rootProject.file("contracts/tiles/live-counts.properties").path)
}
