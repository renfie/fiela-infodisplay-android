plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "de.fieler.infodisplay"
    compileSdk = 36
    defaultConfig {
        applicationId = "de.fieler.infodisplay"
        minSdk = 21
        targetSdk = 36
        versionCode = 2
        versionName = "0.1.0-alpha.2"
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_11; targetCompatibility = JavaVersion.VERSION_11 }
    kotlinOptions { jvmTarget = "11" }
}
