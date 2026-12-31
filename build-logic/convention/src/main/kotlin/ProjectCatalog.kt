import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

private const val BASE_PACKAGE = "com.kmpfoundation"

private val Project.catalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun Project.lib(alias: String) = catalog.findLibrary(alias).get()

internal fun Project.intVersion(alias: String) =
    catalog.findVersion(alias).get().requiredVersion.toInt()

/** `:core:ui:designsystem` vira `<pacote>.core.ui.designsystem`: o pacote segue o módulo. */
internal val Project.moduleNamespace: String
    get() = BASE_PACKAGE + path.replace(":", ".").replace("-", "")
