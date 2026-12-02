plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.chaquo.python")
}
android {
    namespace = "com.vicdownload.mobile"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.vicdownload.mobile"
        minSdk = 29
        targetSdk = 35
        versionCode = 5
        versionName = "0.2.1-alpha"
        ndk { abiFilters += listOf("arm64-v8a") }
    }
    packaging { jniLibs { useLegacyPackaging = true; keepDebugSymbols += setOf("**/libvicqjs.so","**/libvicffmpeg.so") } }
    buildFeatures { compose = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
chaquopy {
    defaultConfig {
        version = "3.11"
        pip { install("yt-dlp==2026.11.23"); install("yt-dlp-ejs==0.8.0") }
        pyc { src = false; pip = false }
    }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("io.coil-kt:coil-svg:2.7.0")
    testImplementation("junit:junit:4.13.2")
}


// Enumerate actual release dependencies for license review, not unrelated Gradle caches.
tasks.register("writeRuntimeArtifacts") {
    val out = layout.buildDirectory.file("reports/runtime-artifacts.tsv")
    outputs.file(out)
    outputs.upToDateWhen { false }
    doLast {
        val file = out.get().asFile
        file.parentFile.mkdirs()
        val artifacts = configurations.getByName("releaseRuntimeClasspath").resolvedConfiguration.resolvedArtifacts
        file.writeText(artifacts.sortedBy { it.moduleVersion.id.toString() }.joinToString("\n") {
            it.moduleVersion.id.toString() + "\t" + it.file.absolutePath
        } + "\n")
    }
}
