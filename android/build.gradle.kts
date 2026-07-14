buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        // Wajib untuk membaca google-services.json (didownload dari Firebase Console)
        classpath("com.google.gms:google-services:4.4.2")
    }
}

plugins {
    id("com.android.application") version "8.5.1" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
}
