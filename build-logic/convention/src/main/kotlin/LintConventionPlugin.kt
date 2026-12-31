import org.gradle.api.Plugin
import org.gradle.api.Project

/** Só o Detekt, para módulo cuja cobertura não se mede. */
class LintConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = target.configureDetekt()
}
