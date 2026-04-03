plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.android.lint)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.mavenPublish)
}

kotlin {
    android {
        namespace = "com.paleblueapps.cmpcore"
        compileSdk = 36
        minSdk = 24
    }

    jvm()

    js(IR) {
        nodejs()
        browser()
        binaries.executable()
    }

    wasmJs {
        nodejs()
        binaries.executable()
    }

    iosX64()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.kotlin.stdlib)
                implementation(libs.androidx.navigation)
                implementation(libs.kotlinx.serialization.json)
            }
        }
    }
}

mavenPublishing {
    publishToMavenCentral()
//    signAllPublications()
    coordinates(
        groupId = "com.paleblueapps",
        artifactId = "cmpcore",
        version = "1.0.0"
    )

    pom {
        name = "PaleBlueCmpCore"
        description = "A Compose Multiplatform (KMP) library for common utilities and extensions across platforms"
        url = "https://github.com/paleblueapps/pale-blue-cmp-core"

        licenses {
            license {
                name = "The Apache License, Version 2.0"
                url = "https://www.apache.org/licenses/LICENSE-2.0.txt"
                distribution = "https://www.apache.org/licenses/LICENSE-2.0.txt"
            }
        }
        developers {
            developer {
                id = "paleblueapps"
                name = "Pale Blue"
            }
        }
        scm {
            url = "https://github.com/paleblueapps/pale-blue-cmp-core"
        }
    }
}