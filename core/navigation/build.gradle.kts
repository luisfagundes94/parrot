plugins {
    alias(libs.plugins.parrot.android.library)
    alias(libs.plugins.parrot.android.compose)
}

android {
    namespace = "com.luisfagundes.navigation"
}

dependencies {
    api(libs.androidx.navigation3.runtime)
    api(libs.kotlinx.serialization.json)
}
