import org.gradle.api.Plugin
import org.gradle.api.Project

/** Cobertura e análise estática no `check`. Só lint: use o plugin `lint`. */
class QualityConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        configureKover()
        configureDetekt()
    }
}
