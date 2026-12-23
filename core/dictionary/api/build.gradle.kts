plugins {
    alias(libs.plugins.parrot.jvm.library)
    `java-test-fixtures`
}

dependencies {
    api(libs.kotlinx.coroutines.core)
}
