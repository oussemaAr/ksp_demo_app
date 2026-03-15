plugins {
    kotlin("jvm")
    kotlin("kapt")
}

dependencies {
    implementation(project(":annotations"))
    implementation(libs.symbol.processing.api)
    implementation(libs.kotlinpoet)
    implementation(libs.kotlinpoet.ksp)
    compileOnly(libs.auto.service.annotations)
    kapt(libs.auto.service)
}