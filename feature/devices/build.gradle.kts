plugins {
    id("kmpfoundation.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.nativeBridge)
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
        }
    }
}
