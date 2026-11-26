plugins {
    alias(libs.plugins.kotlin.jvm)
}

// Pure Kotlin module — NO Android, NO data layer on the classpath.
// This is what makes the Dependency Rule compiler-enforced (Task 10).
kotlin {
    jvmToolchain(17)
}
