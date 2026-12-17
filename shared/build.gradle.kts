import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Módulo compartido (Kotlin Multiplatform): el código que servirá igual en Android y en iPhone.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.ktlint)
}

kotlin {
    // Destino 1: Android. Es una LIBRERÍA que usará :app (no una app)
    android {
        namespace = "dev.oscarsoria.ensayo.shared"
        compileSdk = 37
        minSdk = 26

        // Activa los tests "de host" (en el ordenador, sin emulador). Ejecutan commonTest.
        withHostTest {}

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    // Destino 2: iPhone (móvil real) y simulador de iPhone en Mac con chip Apple.
    // En Windows no se compilan (hace falta un Mac), pero declararlos ya nos obliga
    // a que commonMain no use nada exclusivo de Android o de Java.
    iosArm64()
    iosSimulatorArm64()

    compilerOptions {
        // Uuid y Clock de la librería estándar todavía se marcan como "experimentales"
        optIn.addAll("kotlin.time.ExperimentalTime", "kotlin.uuid.ExperimentalUuidApi")
    }

    sourceSets {
        commonMain.dependencies {
            // api (y no implementation) porque :app también ve Flow y LocalDate
            // en las funciones públicas del dominio
            api(libs.kotlinx.coroutines.core)
            api(libs.kotlinx.datetime)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        getByName("androidHostTest").dependencies {
            // En Android los tests de kotlin.test se ejecutan con JUnit 4, como los de :app
            implementation(libs.kotlin.test.junit)
        }
    }
}
