// Top-level build file where you can add configuration options common to all sub-projects/modules.
buildscript {
    dependencies {
        // AGP 9 built-in Kotlin defaults to KGP 2.2.10, which cannot read the
        // Kotlin 2.4 metadata of current AndroidX/Coil libraries. Raise it here.
        classpath(libs.kotlin.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
}
