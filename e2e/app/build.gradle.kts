plugins {
  id("com.android.library")
  id("org.jetbrains.kotlin.android")
}

// A version is required to declare the dependency. When the parent build
// substitutes the library (see settings.gradle.kts), this value is ignored.
val trackingSdkVersion = providers.gradleProperty("trackingSdkVersion").orNull?.ifEmpty { null } ?: "local"

android {
  namespace = "software.amazon.location.tracking.e2e"
  compileSdk = 34

  defaultConfig {
    minSdk = 24
    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    // scripts/run-e2e.sh passes the test values as environment variables.
    // Gradle project properties with dots in their names can't go through the
    // environment on Linux, where /bin/sh drops such variables before
    // ./gradlew starts Java.
    for (name in listOf("EXPECTED_LATITUDE", "EXPECTED_LONGITUDE", "IDENTITY_POOL_ID", "TRACKER_NAME")) {
      System.getenv(name)?.let { testInstrumentationRunnerArguments[name] = it }
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
  }

  kotlinOptions {
    jvmTarget = "1.8"
  }
}

dependencies {
  androidTestImplementation("software.amazon.location:tracking:$trackingSdkVersion")
  // The tracking SDK takes its credentials from the auth SDK, as the README
  // shows, and the app brings the AWS SDK client it uses.
  androidTestImplementation("software.amazon.location:auth:1.1.2")
  androidTestImplementation("aws.sdk.kotlin:location:1.3.112")
  androidTestImplementation("androidx.test:runner:1.6.2")
  androidTestImplementation("androidx.test:rules:1.6.1")
  androidTestImplementation("androidx.test.ext:junit:1.2.1")
}
