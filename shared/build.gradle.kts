plugins {
    id("kmpfoundation.kmp.compose")
    id("kmpfoundation.quality")
    // A rota atravessa o extra do Intent como texto (ADR 0007).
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
            implementation(projects.core.ui.designsystem)
            implementation(projects.feature.devices)
            implementation(libs.lifecycle.viewmodel)
            implementation(libs.lifecycle.viewmodel.compose)
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
        }
    }
}
