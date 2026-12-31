import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Módulo `:feature:<nome>`: Compose, gates e o que toda feature usa. O que só uma
 * feature usa (`:core:native-bridge`, por exemplo) fica no `build.gradle.kts` dela.
 */
class FeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("kmpfoundation.kmp.compose")
        pluginManager.apply("kmpfoundation.koin")
        pluginManager.apply("kmpfoundation.quality")

        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.commonMain.dependencies {
                implementation(project(":core:common"))
                implementation(project(":core:ui:designsystem"))
                implementation(lib("koin-compose-viewmodel"))
                implementation(lib("lifecycle-viewmodel"))
                implementation(lib("lifecycle-viewmodel-compose"))
                implementation(lib("lifecycle-runtime-compose"))
                implementation(lib("kotlinx-coroutines-core"))
            }
        }
    }
}
