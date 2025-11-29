plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.kanban"
    compileSdk =  36

    defaultConfig {
        applicationId = "com.example.kanban"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.fragment)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation("com.github.skydoves:colorpickerview:2.2.4")
    implementation("com.github.skydoves:colorpickerview:2.2.4")
    implementation("com.github.yukuku:ambilwarna:2.0.1")

    // --- Navigation Component ---
    implementation("androidx.navigation:navigation-fragment-ktx:2.8.2")
    implementation("androidx.navigation:navigation-ui-ktx:2.8.2")

    // --- FragmentContainerView + navegação ---
    implementation("androidx.fragment:fragment-ktx:1.8.3")

    // --- RecyclerView (listas e colunas do Kanban) ---
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // --- Drag & Drop avançado ---

    // --- ViewModel + LiveData (estado das colunas e atividades) ---
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.5")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.8.5")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.5")

    // --- Kotlin Coroutines (opcional, mas recomendado para IO futuro) ---
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // --- Para escolher cor (dialog pronto) ---
    implementation("com.github.skydoves:colorpickerview:2.2.4")
}