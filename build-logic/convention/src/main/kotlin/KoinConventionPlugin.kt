import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Koin com o plugin de compilador (ADR 0009). Todo módulo que declara `@Module` precisa
 * dele: sem o plugin, as definições do módulo ficam invisíveis para o `:shared`.
 */
class KoinConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("io.insert-koin.compiler.plugin")

        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.commonMain.dependencies {
                implementation(lib("koin-core"))
                implementation(lib("koin-annotations"))
            }
        }
    }
}
