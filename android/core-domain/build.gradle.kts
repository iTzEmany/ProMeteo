plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) }
}

dependencies {
    testImplementation(libs.junit)
}

// Same task name as the Android modules so the profile commands cover this module too.
tasks.register<Test>("testDebugUnitTest") {
    testClassesDirs = tasks.test.get().testClassesDirs
    classpath = tasks.test.get().classpath
}
