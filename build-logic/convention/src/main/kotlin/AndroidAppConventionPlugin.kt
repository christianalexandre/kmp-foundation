import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure

/**
 * Casca Android: só Detekt, porque a lógica com cobertura mora nos módulos KMP.
 * O AGP 9 embute o plugin Kotlin; aplicar `org.jetbrains.kotlin.android` quebra.
 */
class AndroidAppConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")

        val libs = extensions.getByType(VersionCatalogsExtension::class.java).named("libs")
        fun version(name: String) = libs.findVersion(name).get().requiredVersion.toInt()

        extensions.configure<ApplicationExtension> {
            compileSdk = version("androidCompileSdk")
            defaultConfig {
                minSdk = version("androidMinSdk")
                targetSdk = version("androidTargetSdk")
            }
            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }
        }

        configureDetekt()
    }
}
