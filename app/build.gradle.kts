plugins { id("com.android.application") }

android {
    namespace = "com.madhuranga.jddownloader"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.madhuranga.jddownloader"
        minSdk = 26
        targetSdk = 35
        versionCode = 5
        versionName = "0.4.1-alpha"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
