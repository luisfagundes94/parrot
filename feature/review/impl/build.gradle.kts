plugins {
    alias(libs.plugins.parrot.android.feature)
}

android {
    namespace = "com.luisfagundes.feature.review.impl"
}

dependencies {
    // Api
    implementation(project(":feature:review:api"))
    implementation(project(":feature:search:api"))
    implementation(project(":feature:word:api"))

    // Core
    implementation(project(":core:dictionary:api"))

    implementation(libs.kotlinx.coroutines.android)

    // Spaced repetition
    implementation(libs.fsrs)

    // Navigation
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)

    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.compose.material.icons.extended)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(testFixtures(project(":core:dictionary:api")))
    testImplementation(libs.junit5.jupiter.api)
    testRuntimeOnly(libs.junit5.jupiter.engine)
    testRuntimeOnly(libs.junit5.platform.launcher)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
