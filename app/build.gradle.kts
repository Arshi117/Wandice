plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "app.wandice"
    compileSdk = 37

    defaultConfig {
        applicationId = "app.wandice"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        warningsAsErrors = true
        // Newer versions are a choice, not a defect: the newest Compose needs an SDK not installed here (WD-26).
        disable += setOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion")
        // The lifecycle library ships lint rules built for another lint version; ours still run.
        disable += "ObsoleteLintCustomCheck"
        // The final app icon is one drawing (themes.md, Icons); a single-colour version would be a new design.
        disable += "MonochromeLauncherIcon"
    }
}

kotlin {
    compilerOptions {
        allWarningsAsErrors.set(true)
    }
}

dependencies {
    implementation(project(":core"))
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.activity.compose)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.datastore.preferences)

    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.ktor.client.mock)
}

tasks.withType<Test>().configureEach {
    // StyleTest compares the colours in code with the design document that owns them.
    val themes = rootProject.file("docs/design/themes.md")
    inputs.file(themes)
    systemProperty("wandice.themes", themes.path)
    // Saved map tiles, so no test reaches the public server.
    val tiles = rootProject.file("contracts/tiles")
    inputs.dir(tiles)
    systemProperty("wandice.tiles", tiles.path)
}
