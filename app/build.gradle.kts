import java.util.Properties
import java.io.FileInputStream

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
}

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localProperties.load(FileInputStream(localPropertiesFile))
}

android {
    namespace = "com.example.kitchnet"
    compileSdk = 36
    viewBinding {
        enable = true
    }


    defaultConfig {
        applicationId = "com.example.kitchnet"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        buildConfigField("String", "CLOUD_NAME", "\"${localProperties.getProperty("CLOUD_NAME")}\"")
        buildConfigField("String", "CLOUD_API_KEY", "\"${localProperties.getProperty("CLOUD_API_KEY")}\"")
        buildConfigField("String", "CLOUD_API_SECRET", "\"${localProperties.getProperty("CLOUD_API_SECRET")}\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

        }

    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.cardview)
    implementation(libs.viewpager2)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.database)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)
    implementation(libs.firebase.firestore)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    //noinspection UseTomlInstead
    implementation("com.google.android.material:material:1.13.0")
    implementation(libs.play.services.auth)

    implementation("com.google.firebase:firebase-firestore:25.1.1")
    implementation("com.google.firebase:firebase-storage:21.0.1")
    implementation("com.firebaseui:firebase-ui-firestore:8.0.2")

    implementation(libs.navigation.fragment.ktx)
    implementation(libs.navigation.ui.ktx)

    implementation ("com.github.bumptech.glide:glide:5.0.5");
    annotationProcessor ("com.github.bumptech.glide:compiler:5.0.5");

    implementation("com.cloudinary:cloudinary-android:2.3.1")


}