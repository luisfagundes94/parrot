plugins {
    alias(libs.plugins.parrot.android.library)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.luisfagundes.feature.review.api"
}

dependencies {
    api(libs.androidx.navigation3.runtime)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
