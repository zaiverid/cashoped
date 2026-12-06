import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

/**
 * Reads client-safe configuration from root `.env.kt` (falling back to `.env.example.kt`
 * if `.env.kt` does not exist yet). Server-only provider secrets (DIGIFLAZZ_API_KEY,
 * MIDTRANS_SERVER_KEY, JWT_SECRET, etc.) are intentionally NEVER packaged into BuildConfig.
 */
fun loadEnvKtConstants(): Map<String, String> {
  val envFile = rootProject.file(".env.kt").takeIf { it.exists() }
    ?: rootProject.file(".env.example.kt")
  val map = mutableMapOf<String, String>()
  if (!envFile.exists()) return map
  val regex = Regex("""^\s*const\s+val\s+([A-Z0-9_]+)\s*=\s*("[^"]*"|true|false|[0-9]+)""")
  envFile.readLines().forEach { line ->
    val match = regex.find(line)
    if (match != null) {
      val key = match.groupValues[1]
      val rawValue = match.groupValues[2].trim().removeSurrounding("\"")
      map[key] = rawValue
    }
  }
  return map
}

val envConfig = loadEnvKtConstants()
fun envStr(key: String, default: String): String = envConfig[key] ?: default
fun envBool(key: String, default: Boolean): String = (envConfig[key]?.toBooleanStrictOrNull() ?: default).toString()
fun envInt(key: String, default: Int): String = (envConfig[key]?.toIntOrNull() ?: default).toString()

android {
  namespace = "com.cashoped"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.cashoped"
    minSdk = 24
    targetSdk = 36
    versionCode = 1
    versionName = "1.0-beta"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

    // Client-safe configuration injected from .env.kt
    buildConfigField("String", "APP_ENV", "\"${envStr("APP_ENV", "development")}\"")
    buildConfigField("String", "APP_BASE_URL", "\"${envStr("APP_BASE_URL", "https://api.cashoped.id/v1/")}\"")
    buildConfigField("String", "TOPUP_PROVIDER", "\"${envStr("TOPUP_PROVIDER", "digiflazz")}\"")
    buildConfigField("String", "PAYMENT_PROVIDER", "\"${envStr("PAYMENT_PROVIDER", "midtrans")}\"")
    buildConfigField("String", "MIDTRANS_CLIENT_KEY", "\"${envStr("MIDTRANS_CLIENT_KEY", "")}\"")
    buildConfigField("boolean", "MIDTRANS_IS_PRODUCTION", envBool("MIDTRANS_IS_PRODUCTION", false))
    buildConfigField("int", "OTP_LENGTH", envInt("OTP_LENGTH", 6))
    buildConfigField("int", "OTP_EXPIRY_MINUTES", envInt("OTP_EXPIRY_MINUTES", 5))
    buildConfigField("String", "HMAC_SECRET", "\"${envStr("HMAC_SECRET", "")}\"")
    buildConfigField("boolean", "CERT_PINNING_ENABLED", envBool("CERT_PINNING_ENABLED", false))
    buildConfigField("String", "CERT_PIN_SHA256", "\"${envStr("CERT_PIN_SHA256", "")}\"")
    buildConfigField("boolean", "ROOT_DETECTION_ENABLED", envBool("ROOT_DETECTION_ENABLED", true))
    buildConfigField("boolean", "PLAY_INTEGRITY_ENABLED", envBool("PLAY_INTEGRITY_ENABLED", true))
    buildConfigField("boolean", "SCREENSHOT_PROTECTION", envBool("SCREENSHOT_PROTECTION", true))
    buildConfigField("boolean", "ENABLE_GOOGLE_LOGIN", envBool("ENABLE_GOOGLE_LOGIN", true))
    buildConfigField("boolean", "ENABLE_BIOMETRIC", envBool("ENABLE_BIOMETRIC", true))
    buildConfigField("boolean", "ENABLE_2FA", envBool("ENABLE_2FA", false))
    buildConfigField("boolean", "ENABLE_KYC", envBool("ENABLE_KYC", false))
    buildConfigField("int", "MIN_TOPUP_SALDO", envInt("MIN_TOPUP_SALDO", 10000))
    buildConfigField("int", "MAX_TOPUP_SALDO", envInt("MAX_TOPUP_SALDO", 10000000))
    buildConfigField("int", "ADMIN_FEE", envInt("ADMIN_FEE", 2500))
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("debugConfig")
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

  testOptions { unitTests { isIncludeAndroidResources = true } }

  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

dependencies {
  // Core AndroidX & Material Design 2 (XML View System)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.appcompat)
  implementation(libs.google.material)
  implementation(libs.androidx.constraintlayout)
  implementation(libs.androidx.recyclerview)
  implementation(libs.androidx.swiperefreshlayout)
  implementation(libs.androidx.viewpager2)
  implementation(libs.androidx.fragment.ktx)
  implementation(libs.androidx.activity.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.ktx)
  implementation(libs.androidx.lifecycle.livedata.ktx)

  // Local Encrypted Database (Room + SQLCipher)
  implementation(libs.androidx.room.runtime)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.sqlite)
  implementation(libs.sqlcipher.android)
  ksp(libs.androidx.room.compiler)

  // Security, Cryptography & Anti-Tamper
  implementation(libs.androidx.security.crypto)
  implementation(libs.androidx.biometric)
  implementation(libs.play.integrity)
  implementation(libs.rootbeer.lib)

  // Networking (Retrofit + OkHttp + Gson)
  implementation(libs.retrofit)
  implementation(libs.converter.gson)
  implementation(libs.gson)
  implementation(libs.okhttp)
  implementation(libs.logging.interceptor)

  // Image Loading & QR Generation
  implementation(libs.coil)
  implementation(libs.zxing.core)

  // Coroutines
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)

  // Push Notifications & Google Sign-In
  implementation(platform(libs.firebase.bom))
  implementation(libs.firebase.messaging)
  implementation(libs.androidx.credentials)
  implementation(libs.androidx.credentials.play.services)
  implementation(libs.googleid)

  // Testing
  testImplementation(libs.junit)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.androidx.core)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.runner)
}
