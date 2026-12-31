# SDD 02 — Arquitetura

## Módulos Gradle

| Módulo | Convention plugin | Papel |
| --- | --- | --- |
| `:androidApp` | `kmpfoundation.android.app` | Casca Android: `Application` (dona do composition root), `MainActivity`, superfícies e engines nativas em Kotlin, manifesto. Sem lógica de negócio. |
| `iosApp` | — (XcodeGen) | Casca iOS: `iOSApp` (dona do composition root), superfícies e engines nativas em Swift. |
| `:shared` | `kmpfoundation.kmp.compose` | **Agregador**: `nav/Route`, `di/AppKoin`, `ui/App` (o `NavHost`) e o único framework iOS (`Shared`). Nenhuma tela nasce aqui. |
| `:feature:devices` | `kmpfoundation.feature` | Feature de **exemplo**: busca, ajustes e tela nativa. Apagar ao clonar. |
| `:core:common` | `kmpfoundation.kmp.module` | `Outcome` e `AppError`. |
| `:core:native-bridge` | `kmpfoundation.kmp.module` | Contratos da fronteira nativa: `Cancellable`, `CallHandle` e as interfaces das engines. |
| `:core:network` | `kmpfoundation.kmp.module` | O `HttpClient` do app e o `apiCall`, que devolve `Outcome`. Ainda sem consumidor (DEBT-0016). |
| `:core:ui:designsystem` | `kmpfoundation.kmp.compose` | `AppTheme`, `AppSpacing`, `AppScreen` e os componentes sem domínio. |
| `:core:testing` | `kmpfoundation.kmp.module` | Fakes usados por mais de um módulo. Só entra em `commonTest`. |

```mermaid
graph TD
    androidApp[":androidApp"] --> shared[":shared"]
    iosApp["iosApp"] -->|framework Shared| shared
    shared --> f0[":feature:devices"]
    f0 --> common
    f0 --> ds
    f0 --> bridge
    shared --> ds[":core:ui:designsystem"]
    shared --> bridge[":core:native-bridge"]
    shared --> network[":core:network"]
    network --> common
    bridge --> common[":core:common"]
```

A decisão está no [ADR 0008](../adr/0008-modulos-gradle-por-feature-e-core.md); as regras, no
[guidelines 03](../guidelines/03_modulos_e_camadas.md). `:shared` e `:androidApp` são separados
porque o AGP 9 proíbe um módulo KMP de ser `com.android.application`.

O `:core:native-bridge` é o único módulo com `export()` no framework: é ele que o Swift
implementa. Tipo de outro módulo aparece no Swift com o nome do módulo na frente.

`androidMain` e `iosMain` guardam **apenas** os `actual` de `expect/actual` e código que
precise de API de plataforma. Implementação de engine nativa vive na **casca** (ver
"Fronteira KMP ↔ nativo" abaixo). `androidMain` é par de `iosMain`, e `androidApp`, de `iosApp`.

> "Onde ponho isto?", com diagramas e tabela de consulta: **SDD 03 — Mapa de código**.

## Organização: um módulo por feature

Dentro de cada `:feature:<nome>`, as camadas são pastas: `domain`, `data`, `presentation`,
`ui` e `di`. `nav/` e `ui/App` ficam no `:shared` porque ligam rota a tela, e só o
topo pode conhecer as features.

**Regras de dependência** (verificadas pelo `make modules-check`):

1. `domain` não importa de `data`, `presentation` nem `ui`. Kotlin puro.
2. `data` implementa as portas de `domain`; não conhece `presentation`/`ui`.
3. `presentation` depende da **porta** de `domain`, não da implementação —
   **sem camada de use case** entre os dois (ADR 0005). Operação que só
   repassaria não vira classe.
4. `ui` só consome `presentation`. Lógica em `ui/` é defeito de review.
5. **Feature não depende de outra feature** — só de `core:*`. Composição entre
   features acontece no `:shared` (`AppKoin` e `App`).

## Injeção de dependência: Koin

Decidida no [ADR 0009](../adr/0009-koin-com-plugin-de-compilador.md). A classe declara o que precisa
no construtor, e a anotação a põe no grafo:

| Peça | Onde | Papel |
| --- | --- | --- |
| `@Single`, `@KoinViewModel` | na própria classe | Entram no grafo sem registro à mão. `@InjectedParam` marca o que vem da rota. |
| `<Nome>Module` | `feature/<nome>/di/` | `@Module` com `@ComponentScan` no pacote da feature. |
| `AppKoin` | `:shared`, `di/` | Lista os módulos, **uma linha por feature**, e define o `initKoin()`. |

O plugin de compilador confere o grafo quando o `:shared` compila. O build incremental pode pular
essa conferência, e por isso o `AppKoinTest` resolve todos os ViewModels.

### Escopos (quem vive quanto tempo) — ADR 0003

O template tem **dois escopos explícitos**, e a distinção é deliberada:

| Escopo | Dono | O que vive nele |
| --- | --- | --- |
| Aplicação | `KmpFoundationApplication` (Android) / `iOSApp` (iOS) | O grafo do Koin e todo `@Single`: cliente HTTP, banco, cache, engines/SDKs nativos. Uma vez por processo. |
| Tela | `koinViewModel()` (a entrada da pilha do `NavHost`) | ViewModels e o estado da tela. |

O que só a plataforma constrói é criado pela casca e entregue no `initKoin()`, uma vez. Chamá-lo
de algo que o sistema recria (Activity, composable, `ContentView`) é proibido: o Koin já estaria
de pé, e o app cairia na primeira rotação.

## Camada de apresentação: ViewModel multiplataforma

`presentation/` usa o **ViewModel da JetBrains** (`org.jetbrains.androidx.lifecycle`,
mesmo pacote `androidx.lifecycle` em `commonMain`) com `viewModelScope`:

- No Android, sobrevive à recriação da Activity; com navegação, fica escopado
  ao destino (motivo de tê-lo adotado já na POC).
- **O destino pede o ViewModel** com `koinViewModel()`, que o escopa à entrada da pilha: ele morre
  quando o destino sai dela.
- **A carga inicial nasce no `init` do ViewModel**, não num `LaunchedEffect` da
  tela. O ViewModel sobrevive à recriação da Activity, a composição não:
  disparar pela tela refaz a busca a cada rotação. Pelo mesmo motivo, `load()`
  ignora chamadas enquanto já há uma em voo (retry não empilha buscas).
- A tela coleta com **`collectAsStateWithLifecycle`**, não `collectAsState`:
  sem isso a coleta continua com o app em background.
- Nos testes, `Dispatchers.setMain(StandardTestDispatcher())` substitui o Main
  do `viewModelScope` (ver `DeviceListViewModelTest`); segue sem mocks, só Fakes.

## Tratamento de erro

`Outcome<T>` selado com `AppError` tipado, em `core:common` — **ADR 0002**.
Operação que pode falhar declara isso na assinatura; a tradução de erro para
texto e ação acontece no ViewModel, nunca no composable.

`Outcome` é para operação **única** (`DeviceRepository.device(id)`). Trabalho que
emite eventos ao longo do caminho usa um `Flow` de tipo próprio
(`DeviceRepository.discover()`), com a falha como mais um evento — embrulhar um
fluxo em `Outcome` obrigaria a escolher entre falhar tudo e perder o parcial.

Na rede, quem traduz é o `apiCall { }`, do `core:network` ([ADR 0012](../adr/0012-rede-com-ktor.md)):

| O que houve | `AppError` |
| --- | --- |
| Sem rede, tempo esgotado, 5xx | `Connectivity` |
| 404 | `NotFound` |
| 401, 403 | `Unauthorized` |
| Outro 4xx, corpo ilegível | `Unexpected` |

O mesmo `AppError` vira textos **diferentes** em telas diferentes: `NotFound` na
busca e `NotFound` nos ajustes pedem saídas distintas ao usuário. Por isso o mapa
de erro→texto mora no ViewModel de cada tela, e não num utilitário comum.

## Navegação: o Compose é dono da pilha

Decidida no [ADR 0010](../adr/0010-compose-dono-da-pilha.md), com `navigation-compose`. Uma
composição, um `NavHost`, uma `MainActivity` e um `ComposeUIViewController`.

| Peça | Onde | Papel |
| --- | --- | --- |
| `Route` | `:shared`, `nav/Route.kt` | Os destinos, `@Serializable`. Carregam **id, nunca objeto**. |
| `App` | `:shared`, `ui/App.kt` | O tema e o `NavHost`: liga rota a destino. Nenhuma tela nasce aqui. |
| `DevicesDestinations.kt` | `:feature:devices`, `ui/` | Moldura, título e ViewModel de cada destino da feature. |
| Cascas | `androidApp/`, `iosApp/` | Hospedam o `App` e entregam a superfície nativa. Não navegam. |

A raiz da pilha não tem cabeçalho; as outras têm título e voltar, desenhados pelo `AppScreen`.

### Superfície nativa

A tela de detalhe mostra o padrão: o `App` recebe `devicePreview`, a casca devolve uma `View`
(Android) ou um view controller com SwiftUI (iOS), e o Compose desenha o que está em volta.

### Estado entre telas

A rota só leva o id. O que atravessa telas mora num `@Single`: o `PlatformDeviceRepository` guarda o
que a busca achou, e a tela de ajustes o consulta. Depois de morte de processo a pilha volta, mas a
memória não, e a tela de ajustes mostra "Dispositivo não encontrado".

Em aberto: deeplink e push (DEBT-0012).

## Fronteira KMP ↔ nativo

Convenções provadas no imou-smart-home e **executadas aqui** em
`core:native-bridge/`, em **três níveis** — cada um com um exemplo vivo. A árvore de
decisão completa está no SDD 03; aqui ficam as regras.

### Interface Swift-friendly para engines nativas

Quando o iOS precisa implementar um contrato Kotlin, a interface em `commonMain`
**não usa `suspend` nem `sealed` nas assinaturas** — nenhum dos dois sobrevive
bem à exportação para o header Objective-C. Que `suspend` esteja fora não é
estilo: o Swift **não consegue implementar** uma função `suspend` do Kotlin.

O caso **síncrono** é só isto — uma pergunta ao SDK que responde na hora:

```kotlin
val isAvailable: Boolean
```

O template **não tem uma engine dedicada a esse caso**: o exemplo dele é o
`isAvailable` do `DeviceScanner`, que é exatamente isso e nada mais. Uma engine
só-síncrona seria a mesma interface sem o `startScan`.

O caso **assíncrono** (`core:native-bridge/DeviceScanner.kt`) acrescenta callback e
handle de cancelamento:

```kotlin
interface DeviceScanner {
    val isAvailable: Boolean
    fun startScan(callback: DeviceScanCallback): Cancellable   // handle POR CHAMADA
}

fun DeviceScanner.scan(): Flow<ScanEvent> = callbackFlow {   // adapter p/ Kotlin
    val handle = startScan(/* callback → trySend */)
    awaitClose { handle.cancel() }        // desliga o recurso nativo
}
```

`callbackFlow` porque uma varredura é um **fluxo** de eventos; para resultado
único, `suspendCancellableCoroutine`. Nos dois casos o `awaitClose`/
`invokeOnCancellation` é o que amarra o cancelamento da coroutine ao recurso
nativo — sem ele, o rádio segue ligado depois que a tela morre.

`Cancellable` e o helper `CallHandle` vivem em `core:native-bridge/Cancellable.kt`,
separados das engines de exemplo. A implementação devolve
`CallHandle { /* para o recurso */ }` — nunca uma classe própria (ADR 0006).

O cancelamento é **por chamada, nunca da engine** — ADR 0004. A engine é
compartilhada (vive no escopo de aplicação), então um `cancel()` nela teria
semântica errada: cancelaria as chamadas dos outros. Corolário obrigatório:
**a engine não guarda estado de chamada**; quem guarda é o handle.

**Contrato de callback** que a implementação precisa honrar: entrega
serializada na main thread e término chamado no máximo uma vez. Vale para a
*entrega* — o trabalho do SDK roda nas threads dele, e dados de alta frequência
(frames, áudio) não atravessam a fronteira: ficam na ilha nativa.

**A engine é implementada E construída na casca da plataforma** — Kotlin em
`androidApp/`, Swift em `iosApp/` — e entregue no `initKoin()`. O módulo
compartilhado declara o contrato e nunca vê a implementação. Três razões:

1. **Simetria.** No iOS não há escolha (Swift só existe no projeto Xcode); pôr o
   Android em `androidMain` criaria uma assimetria sem ganho.
2. **A dependência do SDK vendor fica na casca**, fora do módulo que também
   gera o framework iOS.
3. **Implementação junto de quem a constrói** (ADR 0003).

Em `commonTest`, um Fake da engine permite testar toda a lógica dependente de
plataforma sem device nem simulador, inclusive sob chamadas concorrentes.

### Qual dos dois mecanismos usar

São **dois, e a escolha é objetiva**:

| Situação | Mecanismo |
| --- | --- |
| Dado de plataforma que o Kotlin/Native alcança (versão do SO, locale) | `expect/actual` — `core:native-bridge/Platform.kt` |
| Só o SDK/Swift alcança, mas responde na hora | Interface síncrona — `DeviceScanner.isAvailable` |
| Trabalho assíncrono de um SDK nativo, com cancelamento | Interface + callback + `Cancellable` — `DeviceScanner` |

A engine devolve **só o que é específico da plataforma**; texto de produto e
composição ficam em `commonMain` (ver `PlatformDeviceRepository`, que converte o
`DiscoveredDevice` da fronteira no `Device` do domínio). Se cada engine montasse
o modelo final, a mesma decisão existiria duas vezes — uma em Kotlin, outra em
Swift — e divergiria na primeira alteração.

### Ilhas nativas

Superfícies onde o SDK de plataforma é dono do rendering/gestos (ex.: player de
vídeo) são **nativas por plataforma**, integradas ao Compose como ilhas com
contrato Kotlin (interface Swift-friendly acima). O restante do app permanece
Compose em `commonMain`.

## Criar uma feature

1. `feature/<nome>/build.gradle.kts` com `plugins { id("kmpfoundation.feature") }` — targets, Compose,
   gates, `core:common` e design system vêm juntos, e o namespace sai do caminho do módulo.
2. `include(":feature:<nome>")` no `settings.gradle.kts` e a dependência no `:shared`.
3. `<Nome>Module` em `di/`, uma linha no `AppKoin` e os ViewModels no `AppKoinTest`.
4. A `Route`, o `<Nome>Destinations.kt` da feature e um `composable<Route.X>` no `App.kt`.

## Quality gates (contrato)

| Gate | Ferramenta | Regra | Onde |
| --- | --- | --- | --- |
| Cobertura | Kover | ≥ 80% de linha **por módulo**; só função `@Composable` e tokens fora da medição (ADR 0011) | `QualityConventionPlugin` |
| Estática/formato (Kotlin) | Detekt (+ktlint) | zero issues (`failOnSeverity = Info`) | `Quality.kt` + `detekt.yml` raiz |
| Estática/formato (Swift) | SwiftLint | zero issues (`--strict`) | `.swiftlint.yml` raiz |
| Documentação | `scripts/check_docs.py` | nomes, índices, gatilhos e links | `make docs-check` |
| Dependências | `scripts/check_modules.py` | guidelines 03 | `make modules-check` |
| Comentários | `scripts/check_comments.py` | até 4 linhas por bloco | `make comments-check` |

Kover e Detekt falham `./gradlew check` localmente — inclusive sobre os
convention plugins em `build-logic/`, que o `check` da raiz alcança pela
included build. O SwiftLint roda fora do Gradle (`make lint` / `make check` e o
pre-commit), porque o código Swift não passa pelo build do Gradle.
