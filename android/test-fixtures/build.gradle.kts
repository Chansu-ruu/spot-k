plugins {
    kotlin("jvm")
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:application"))
}

kotlin {
    jvmToolchain(17)
}
