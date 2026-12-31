// Só entra em `commonTest`. Sem o plugin de quality: medir a cobertura de um Fake
// não diz nada, então aqui roda só o Detekt.
plugins {
    id("kmpfoundation.kmp.module")
    id("kmpfoundation.lint")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.nativeBridge)
        }
    }
}
