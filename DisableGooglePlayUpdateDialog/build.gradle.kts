plugins {
    alias(libs.plugins.buildlogic.android.application)
    alias(libs.plugins.buildlogic.kotlin.android)
}

android {
    namespace = "com.programminghoch10.DisableGooglePlayUpdateDialog"
    
    defaultConfig {
        minSdk = 1
        targetSdk = 36
    }
}

dependencies {
    implementation(projects.reflection)
}
