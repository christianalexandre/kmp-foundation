plugins {
    id("kmpfoundation.kmp.compose")
    id("kmpfoundation.koin")
    id("kmpfoundation.quality")
    // O NavHost serializa a rota para guardar a pilha (ADR 0010).
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
            // Sem o export, o Swift não enxerga os contratos que a casca implementa.
            export(projects.core.nativeBridge)
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.core.nativeBridge)
            implementation(projects.core.common)
            implementation(projects.core.network)
            implementation(projects.core.ui.designsystem)
            implementation(projects.feature.devices)
            implementation(libs.navigation.compose)
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
            implementation(libs.compose.ui.test)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

// O `ui-test` do Compose exige Robolectric na JVM, e ele não ativa no host test do AGP 9.
// A navegação é verificada no simulador iOS, que roda este mesmo teste (DEBT-0013).
tasks.withType<Test>().configureEach {
    exclude("**/ui/AppNavigationTest*")
}
