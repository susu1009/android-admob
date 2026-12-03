plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    `maven-publish`
}

// Pangle bidding/waterfall through AdMob mediation. Adding this module is all an app needs: the
// adapter initializes with MobileAds.initialize(), and the Pangle keys live in the AdMob console
// (Mediation → ad source), not in the app.
android {
    namespace = "com.banv.admob.mediation.pangle"
    compileSdk = 35

    defaultConfig { minSdk = 23 }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    publishing {
        singleVariant("release") { withSourcesJar() }
    }
}

kotlin { explicitApi() }

dependencies {
    api(project(":admob"))
    api(libs.mediation.pangle)
}

publishing {
    publications {
        register<MavenPublication>("release") {
            artifactId = "mediation-pangle"
            afterEvaluate { from(components["release"]) }
        }
    }
}
