// AGP 9 builds Kotlin itself; applying org.jetbrains.kotlin.android on top of it fails
plugins {
    id("com.android.application") version "9.5.3" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false
}
