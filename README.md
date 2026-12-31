# kmp-foundation

Template de fundação de engenharia para apps **Kotlin Multiplatform + Compose
Multiplatform** (Android + iOS). Este repositório não é um app: é a base que um
app real herda ao ser clonado — documentação viva, quality gates locais e
arquitetura por feature já configurados.

## O que vem pronto

| Área | O quê |
| --- | --- |
| Documentação | [`docs/`](docs/README.md) com SDD, guidelines, ADR, RFC e dívidas com gatilho, conferida pelo `make docs-check`. [`AGENTS.md`](AGENTS.md) é a entrada dos assistentes de código |
| Quality gates | Kover (cobertura ≥ 80%) + Detekt/ktlint (código **e** convention plugins) em `./gradlew check`; SwiftLint no código Swift |
| Build | AGP 9 + Gradle 9.5, Version Catalog (`gradle/libs.versions.toml`) e convention plugins em `build-logic/` |
| Arquitetura | Um módulo por feature (`:feature:<nome>`) e por assunto de core (`:core:*`), agregados no `:shared` (ADR 0008). MVVM sem use case, DI manual e ViewModel multiplataforma |
| Navegação | Sem biblioteca: o container nativo é dono da pilha, uma raiz Compose por destino (ADR 0007). Rotas e política em `nav/`, testadas em `commonTest` |
| Exemplos | `:feature:devices` cobre os três casos, sem repetição: navegação Compose → Compose, Compose → tela 100% nativa → Compose por cima dela, e chamada assíncrona à casca nativa com cancelamento real. Testes com Fakes |

## Pré-requisitos

| Ferramenta | Versão | Por quê |
| --- | --- | --- |
| **Android Studio** | **Quail 3 (2026.1.3) ou mais recente** | Cada versão do Studio suporta uma faixa de AGP: Quail 2/3 (2026.1.2+) são as que aceitam **AGP 9.3**. Panda 3 (2025.3.3) vai só até o AGP 9.1 — nele o sync falha com erros de índice (ex.: *"Failed to build cache for …klib"*), mesmo com a build por terminal verde. Confira a [matriz oficial](https://developer.android.com/build/releases/about-agp) antes de mudar o AGP. |
| JDK | 17+ | Exigido pelo AGP 9. |
| XcodeGen | qualquer | `brew install xcodegen`, só para gerar o projeto iOS. |
| SwiftLint | qualquer | Gate do código Swift. Vem no `make bootstrap` (Brewfile). |

> A build por linha de comando não depende do Android Studio — o wrapper do
> Gradle resolve tudo. O requisito acima é para trabalhar dentro do IDE.

## Módulos

| Módulo | Papel |
| --- | --- |
| `:shared` | Agregador: navegação, composition root e o framework iOS. |
| `:feature:devices` | Feature de exemplo, com as camadas `domain`, `data`, `presentation`, `ui` e `di`. |
| `:core:common` | Resultado e erro tipados. |
| `:core:native-bridge` | Contratos que as cascas implementam com SDK nativo. |
| `:core:ui:designsystem` | Tema, espaçamento, moldura de tela e componentes. |
| `:core:testing` | Fakes compartilhados, só para `commonTest`. |
| `:androidApp` | Casca Android: `Application`, `HostActivity`, telas e engines nativas em Kotlin. |
| `iosApp` | Casca iOS: SwiftUI + XcodeGen, `RootCoordinator`, telas e engines nativas em Swift. |

Onde cada coisa fica: [`docs/sdd/03_mapa_de_codigo.md`](docs/sdd/03_mapa_de_codigo.md).

## Comandos

Tudo passa pelo `make` — rode `make` (ou `make help`) para a lista completa.

```sh
make bootstrap    # instala ferramentas, instala os git hooks e gera o projeto iOS
make check        # gate completo: docs, módulos, comentários, testes (JVM + iOS), cobertura e lint
make test         # só os testes multiplataforma
make lint         # análise estática (Kotlin + Swift) | make format  para autocorrigir
make coverage     # confere os 80% por módulo e lista os relatórios HTML
make android-run  # instala e abre no device/emulador Android
make ios-run      # compila, instala e abre no simulador iOS
```

O `make bootstrap` instala os hooks do [lefthook](https://lefthook.dev):
`detekt` + `swiftlint` no pre-commit (<1s), validação da mensagem no commit-msg
(Conventional Commits, sem trailer `Co-Authored-By`) e os testes das **duas
plataformas** no pre-push (~6s) — o mesmo `commonTest` pode passar na JVM e
falhar no iOS.

O **gate de cobertura não roda nos hooks** de propósito: ele bloquearia o push
de trabalho em andamento (branch de backup, PR em draft, spike). Cobertura e
lint completo são gate de **PR**, não de push — rode `make check` quando quiser
o gate inteiro localmente.

## Checklist de clonagem (transformar o template em app real)

1. Clonar/copiar este repositório e trocar `rootProject.name` em `settings.gradle.kts`.
2. Renomear o pacote `com.kmpfoundation` no código, no `BASE_PACKAGE` de
   `build-logic/.../ProjectCatalog.kt` (é de onde sai o namespace dos módulos), no
   `applicationId` e no `namespace` do `androidApp`, no manifesto e no `Makefile`. O prefixo dos
   convention plugins (`kmpfoundation.*`) está em `build-logic/convention/build.gradle.kts`.
3. Atualizar `iosApp/project.yml` (`bundleIdPrefix`, `PRODUCT_BUNDLE_IDENTIFIER`,
   `CFBundleDisplayName`) e rodar `xcodegen`.
4. **Deletar `feature/devices/`** (com o `include` e a dependência no `:shared`), o
   `DeviceScanner` e o Fake dele, as telas nativas de exemplo
   (`DeviceDetailActivity` + a entrada dela no manifesto, `DeviceDetailView`) e
   as engines em `androidApp/platform/` e `iosApp/` — são demonstração da
   fronteira nativa (SDD 03) e da navegação (ADR 0007). **O que fica** é o
   `nav/` e o `ui/RouteContent.kt`: apague as rotas de exemplo, deixe a rota
   inicial da sua primeira tela e siga.
5. Revisar `docs/sdd/` para refletir o produto real; iniciar ADRs a partir do 0001.
6. Manter o gate de 80%: lógica nova nasce em `presentation/`/`domain`/`data` com teste.

## Regras

Estão em [`docs/guidelines/`](docs/guidelines/README.md). As que mais pegam quem chega:

- Feature não depende de feature; só o `:shared` conhece features.
- Lógica não mora em `ui/`, que fica fora da cobertura.
- Quem decide o destino é a `NavigationPolicy`, nunca a casca nem a tela.
- Engine nativa devolve um `Cancellable` por chamada.
