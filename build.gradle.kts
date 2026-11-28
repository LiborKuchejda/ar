plugins {
    id("com.android.application") version "9.5.3"
}

android {
    namespace = "me.pitstopo.ar"
    compileSdk = 36

    defaultConfig {
        applicationId = "me.pitstopo.ar"
        minSdk = 21
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
}
