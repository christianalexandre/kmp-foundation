import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import dev.detekt.gradle.extensions.FailOnSeverity
import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType

internal const val MIN_LINE_COVERAGE_PERCENT = 80

/** Detekt com o ktlint embutido; qualquer achado falha o build (`detekt.yml` na raiz). */
internal fun Project.configureDetekt() {
    pluginManager.apply("dev.detekt")

    extensions.configure<DetektExtension> {
        buildUponDefaultConfig.set(true)
        config.setFrom(rootProject.file("detekt.yml"))
        // Sem type resolution: a task `detekt` varre todos os source sets KMP.
        source.setFrom(files("src"))
        // Gate rígido: qualquer achado quebra o build (o antigo `maxIssues: 0`,
        // que saiu do detekt.yml no Detekt 2).
        failOnSeverity.set(FailOnSeverity.Info)
    }
    tasks.withType<Detekt>().configureEach {
        jvmTarget.set("17")
        exclude("**/build/**")
    }

    val libs = extensions.getByType(VersionCatalogsExtension::class.java).named("libs")
    dependencies {
        add("detektPlugins", libs.findLibrary("detekt-formatting").get())
    }

    tasks.named("check").configure {
        dependsOn("detekt")
    }
}

/**
 * Cobertura de linha mínima, **por módulo**. Fica fora a função `@Composable`, e não a
 * pasta `ui/`: função comum escrita ali conta, e precisa de teste (ADR 0011).
 */
internal fun Project.configureKover() {
    pluginManager.apply("org.jetbrains.kotlinx.kover")

    extensions.configure<KoverProjectExtension> {
        reports {
            filters {
                excludes {
                    annotatedBy("androidx.compose.runtime.Composable")
                    // Gerada pelo compilador do Compose para as lambdas @Composable.
                    classes("*.ComposableSingletons*")
                    // Tokens: valor puro, sem comportamento a verificar.
                    classes("*.designsystem.theme.*")
                }
            }
            total {
                verify {
                    rule("Cobertura mínima de linha: $MIN_LINE_COVERAGE_PERCENT%") {
                        minBound(MIN_LINE_COVERAGE_PERCENT)
                    }
                }
            }
        }
    }

    tasks.named("check").configure {
        dependsOn("koverVerify")
    }
}
