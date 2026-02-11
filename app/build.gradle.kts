plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.tencentnavidemo"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.tencentnavidemo"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        ndk {
            //noinspection ChromeOsAbiSupport
            abiFilters += listOf("armeabi-v7a", "arm64-v8a")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.1"
    }
    packagingOptions {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            // 💡 添加下面这一行来解决 protobuf 冲突
            excludes += "google/protobuf/*.proto"
        }
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)

    // 腾讯地图依赖ConstraintLayout库
    //noinspection UseTomlInstead,GradleDependency
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    implementation("com.google.protobuf:protobuf-javalite:3.21.12")

    // 基础依赖
    implementation("com.tencent.openmap:foundation:0.5.5.2da11df-lite")
    // 引入腾讯地图导航SDK
    implementation("com.tencent.map:tencent-map-nav-sdk-core:6.12.1")
    // 腾讯地图语音依赖
    implementation("com.tencent.map:tencent-map-nav-sdk-tts:6.12.1")

    // demo依赖
    //noinspection UseTomlInstead,GradleDependency
//    implementation("androidx.appcompat:appcompat:1.0.1")
    //noinspection UseTomlInstead,GradleDependency
    implementation("androidx.recyclerview:recyclerview:1.2.1")

    // 实际使用时只需要依赖trackx+location+trackxSupportStdLoc 或者 trackx+navi+trackxSupportNavLoc
// 轨迹sdk，必须依赖
    implementation("com.tencent.map:tencent-map-trackx:1.2.1")

    // nav-loc 为导航源轨迹
    implementation("com.tencent.map:tencent-map-nav-sdk-core:6.12.1")
    implementation("com.tencent.map:tencent-map-trackx-support-nav-loc:1.2.1")
}