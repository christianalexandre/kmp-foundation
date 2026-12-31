# SDD 02 — Arquitetura

## Módulos Gradle

| Módulo | Convention plugin | Papel |
| --- | --- | --- |
| `:androidApp` | `kmpfoundation.android.app` | Casca Android: `Application` (dona do composition root), `HostActivity`, telas e engines nativas em Kotlin, manifesto. Sem lógica de negócio. |
| `iosApp` | — (XcodeGen) | Casca iOS: `iOSApp` (dona do composition root), `RootCoordinator` (dono da pilha), telas e engines nativas em Swift. |
| `:shared` | `kmpfoundation.kmp.compose` | **Agregador**: `nav/`, `di/AppGraph`, `ui/RouteContent` e o único framework iOS (`Shared`). Nenhuma tela nasce aqui. |
| `:feature:devices` | `kmpfoundation.feature` | Feature de **exemplo**: busca, ajustes e tela nativa. Apagar ao clonar. |
| `:core:common` | `kmpfoundation.kmp.module` | `Outcome` e `AppError`. |
| `:core:native-bridge` | `kmpfoundation.kmp.module` | Contratos da fronteira nativa: `Cancellable`, `CallHandle` e as interfaces das engines. |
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
`ui` e `di`. `nav/` e `ui/RouteContent` ficam no `:shared` porque ligam rota a tela, e só o
topo pode conhecer as features.

**Regras de dependência** (verificadas pelo `make modules-check`):

1. `domain` não importa de `data`, `presentation` nem `ui`. Kotlin puro.
2. `data` implementa as portas de `domain`; não conhece `presentation`/`ui`.
3. `presentation` depende da **porta** de `domain`, não da implementação —
   **sem camada de use case** entre os dois (ADR 0005). Operação que só
   repassaria não vira classe.
4. `ui` só consome `presentation`. Lógica em `ui/` é defeito de review.
5. **Feature não depende de outra feature** — só de `core:*`. Composição entre
   features acontece no `:shared` (`AppGraph` e navegação).

## Injeção de dependência: manual, com grafo por feature

Sem framework — decisão registrada no **ADR 0001**, com o gatilho para
reavaliar. O grafo é código explícito, em dois níveis:

- **`feature/<nome>/di/<Nome>Graph.kt`** — único lugar que conhece as tripas da
  feature (repositório, ViewModel). Dependências compartilhadas entram por
  construtor.
- **`di/AppGraph.kt`** — o composition root, no topo. Cresce **uma linha por
  feature**; cria as dependências compartilhadas e as repassa.

Regras que decorrem disso:

- O `AppGraph` mora **fora de `core/`**. `core/` é infraestrutura consumida pelas
  features; um grafo lá dentro criaria ciclo
  (`feature → core → feature`), que o Gradle recusa.
- **ViewModel é criado por factory, nunca guardado no grafo.** O ciclo de vida
  pertence ao `viewModel { }` da UI (ViewModelStore da plataforma). Guardar a
  instância no grafo vazaria estado entre telas.
- Dependências entram por **construtor**; defaults de produção, Fakes nos testes.

### Escopos (quem vive quanto tempo) — ADR 0003

O template tem **dois escopos explícitos**, e a distinção é deliberada:

| Escopo | Dono | O que vive nele |
| --- | --- | --- |
| Aplicação | `KmpFoundationApplication` (Android) / `iOSApp` (iOS) | O `AppGraph` e tudo que ele segura: cliente HTTP, banco, cache, engines/SDKs nativos. Uma vez por processo. |
| Tela | `viewModel { }` (ViewModelStore da plataforma) | ViewModels e o estado da tela. |

As dependências de plataforma são construídas pela casca, **junto do grafo** —
não na `Activity`/`ContentView`. Construir o `AppGraph` em algo que a plataforma
possa recriar (Activity, composable, `ContentView`) é proibido: reconstruiria
conexões e sessões a cada rotação.

## Camada de apresentação: ViewModel multiplataforma

`presentation/` usa o **ViewModel da JetBrains** (`org.jetbrains.androidx.lifecycle`,
mesmo pacote `androidx.lifecycle` em `commonMain`) com `viewModelScope`:

- No Android, sobrevive à recriação da Activity; com navegação, fica escopado
  ao destino (motivo de tê-lo adotado já na POC).
- **Divisão de papéis com o DI manual**: o grafo da feature monta o objeto
  (factory `DevicesGraph.listViewModel()`), a UI o registra no ciclo de vida com
  `viewModel { graph.devices.listViewModel() }` — o grafo nunca guarda ViewModel.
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

O mesmo `AppError` vira textos **diferentes** em telas diferentes: `NotFound` na
busca e `NotFound` nos ajustes pedem saídas distintas ao usuário. Por isso o mapa
de erro→texto mora no ViewModel de cada tela, e não num utilitário comum.

## Navegação: o container nativo é dono da pilha

Decidido no **ADR 0007**, com a medição no **RFC 0001**. Sem biblioteca de
navegação. O estado abaixo é o que existe hoje.

**Não há pilha em Kotlin.** A pilha é a da plataforma — `UINavigationController`
no iOS, pilha de Activities no Android — e cada destino Compose é uma **raiz
Compose própria** (`ComposeUIViewController` / instância de `HostActivity`). Sem
espelho em Kotlin, não há sincronização a manter nem laço a evitar.

O motivo é o requisito que precede qualquer biblioteca: uma tela **inteiramente
nativa** pode ser destino de topo, com telas Compose empilhadas por cima dela. A
maioria das bibliotecas assume que todo destino é um composable, o que uma tela
de SDK não é.

| Peça | Onde | Papel |
| --- | --- | --- |
| `Route` | `nav/Route.kt` | Os destinos. Carregam **id, nunca objeto de domínio**. `isNative` diz quem desenha. |
| `NavigationPolicy` | `nav/NavigationPolicy.kt` | **Quem decide o destino.** Funções puras, testadas em `commonTest`. |
| `titleOf` | `nav/RouteTitle.kt` | O título de cada destino, em um lugar só, lido pelas duas plataformas. |
| `RouteCodec` | `nav/RouteCodec.kt` | Serializa a rota para o extra do `Intent` — é o que faz a navegação sobreviver à morte de processo. |
| `RouteContent` | `ui/RouteContent.kt` | Moldura (tema, insets, cabeçalho) + despacho rota → tela. **Nenhuma tela nasce aqui.** |
| Cascas | `androidApp/`, `iosApp/Navigation/` | Sabem **como** apresentar. Nunca **o quê**. |

`nav/` não conhece feature nenhuma — só ids atravessam. Quem liga rota a tela é
`ui/`, que é o topo.

### Cabeçalho e títulos

A tela inicial **não tem cabeçalho**; as demais têm título e voltar — nas duas
plataformas, com o mesmo desenho. Quem sabe se um destino é raiz da pilha é a
casca, que é dona dela: `RouteContent` recebe `onBack: (() -> Unit)?`, e `null`
significa raiz.

No iOS isso implica **nav bar do UIKit escondida sempre**. As duas alternativas
foram descartadas por motivo concreto: escondê-la só na raiz faz a faixa da barra
mostrar a tela de saída durante o push (bug corrigido em 83c34a7), e mantê-la com
título vazio deixa chrome em branco na tela inicial. O custo assumido é que o
voltar é desenhado por nós e o gesto de borda precisa ser reabilitado pelo
`interactivePopGestureRecognizer.delegate` — o gesto continua sendo o do sistema.

As telas **nativas** desenham o próprio cabeçalho (`View` no Android, SwiftUI no
iOS) e leem o texto de `titleOf`. A costura aparece, e num app real apareceria
igual: a tela é do SDK.

### Estado entre telas

Com uma raiz Compose por destino, **estado compartilhado não cabe na composição**
— cada destino tem a sua, isolada. Quem guarda o que atravessa telas é o escopo
de aplicação: o `AppGraph` e o que ele segura. `PlatformDeviceRepository` é o
exemplo vivo — a tela de ajustes recebe só um id e alcança o dispositivo que a
busca encontrou, mesmo depois de passar por uma tela nativa.

### Proibido (ADR 0007)

- Casca decidir destino, ou decidir para onde ir quando uma tela nativa fecha.
- Resultado de tela nativa voltando como payload de callback — o nativo escreve
  no repositório compartilhado e o Compose observa.
- Rota carregando objeto de domínio em vez de id.
- Aplicar o padrão de engine (`Cancellable`/`CallHandle`) a abertura de tela.

Em aberto e registrado: o mecanismo no Android (DEBT-0011), a biblioteca de
navegação, e a entrada por deeplink/push (DEBT-0012).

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
`androidApp/`, Swift em `iosApp/` — e injetada no `AppGraph`. O módulo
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
3. `<Nome>Graph` em `di/` e uma linha no `AppGraph`.
4. `Route`, `NavigationPolicy`, `RouteTitle` e o ramo no `when` do `RouteContent`.

## Quality gates (contrato)

| Gate | Ferramenta | Regra | Onde |
| --- | --- | --- | --- |
| Cobertura | Kover | ≥ 80% de linha **por módulo**; `*.ui.*` e entry points fora da medição | `QualityConventionPlugin` |
| Estática/formato (Kotlin) | Detekt (+ktlint) | zero issues (`failOnSeverity = Info`) | `Quality.kt` + `detekt.yml` raiz |
| Estática/formato (Swift) | SwiftLint | zero issues (`--strict`) | `.swiftlint.yml` raiz |
| Documentação | `scripts/check_docs.py` | nomes, índices, gatilhos e links | `make docs-check` |
| Dependências | `scripts/check_modules.py` | guidelines 03 | `make modules-check` |
| Comentários | `scripts/check_comments.py` | até 4 linhas por bloco | `make comments-check` |

Kover e Detekt falham `./gradlew check` localmente — inclusive sobre os
convention plugins em `build-logic/`, que o `check` da raiz alcança pela
included build. O SwiftLint roda fora do Gradle (`make lint` / `make check` e o
pre-commit), porque o código Swift não passa pelo build do Gradle.
