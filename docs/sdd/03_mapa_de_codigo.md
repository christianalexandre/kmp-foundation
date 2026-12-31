# SDD 03 — Mapa de código: onde cada coisa fica

Este documento responde a uma pergunta só: **"acabei de escrever isto, onde
coloco?"**. O *porquê* de cada regra está no SDD 02 e nos ADRs — aqui é o mapa.

## Topologia

```mermaid
graph TB
    subgraph cascas["Cascas - empacotam, nao contem logica"]
        androidApp["androidApp/<br/>Application, MainActivity<br/>superficies e engines nativas em Kotlin"]
        iosApp["iosApp/<br/>iOSApp, ContentView<br/>superficies e engines nativas em Swift"]
    end
    shared["shared/<br/>Route, AppKoin, App<br/>framework Shared"]
    feature["feature/nome/<br/>domain, data, presentation, ui, di"]
    core["core/<br/>common, native-bridge, network,<br/>ui/designsystem, testing"]

    androidApp --> shared
    iosApp --> shared
    shared --> feature
    feature --> core
    shared --> core
```

A seta só desce. O erro de leitura mais comum é parear `androidMain` com `iosApp`: os pares são
`androidMain` ↔ `iosMain` (source sets de um módulo) e `androidApp` ↔ `iosApp` (cascas).

## Assimetrias entre as plataformas: quais são inevitáveis

Nem tudo tem espelho exato. Vale saber o que é imposição da ferramenta e o que
foi decisão:

| O quê | Android | iOS | Por quê |
| --- | --- | --- | --- |
| `actual` de `expect/actual` | `androidMain` do módulo | `iosMain` do módulo | O compilador exige o `actual` no source set do alvo. |
| Entry point Compose | `androidApp/MainActivity` | `shared/iosMain/MainViewController` | Um precisa estar no manifesto; o outro precisa ser exportado no framework, logo é Kotlin. |
| Implementação de engine nativa | `androidApp/` (Kotlin) | `iosApp/` (Swift) | No iOS não há escolha: Swift só existe no projeto Xcode. Manter o Android na casca é **decisão** — ver abaixo. |
| Superfície nativa (player, câmera, mapa) | `androidApp/` (`View`) | `iosApp/` (SwiftUI ou UIKit) | O SDK mora na casca; o `App` a recebe como parâmetro (ADR 0010). |

O `AndroidDeviceScanner` poderia estar em `androidMain`, já que é Kotlin. Fica
na casca por três motivos: simetria com o iOS; o SDK vendor (Imou/Tuya) ficar
fora do módulo que também gera o framework iOS; e a implementação viver junto de
quem a constrói (ADR 0003).

## Onde ponho isto?

```mermaid
flowchart TD
    inicio["Codigo novo"] --> q1{"Precisa de API de plataforma?"}

    q1 -->|Nao| q5{"Duas features usam?"}
    q5 -->|Nao| feat["feature/nome/"]
    q5 -->|Sim| core["core/"]

    q1 -->|Sim| q2{"O Kotlin/Native alcanca<br/>a API sozinho?"}

    q2 -->|"Sim: UIDevice, Build"| ea["NIVEL 1 - expect/actual<br/>expect em core:native-bridge<br/>actual em androidMain e iosMain"]

    q2 -->|"Nao: so via SDK ou Swift"| q3{"O resultado e assincrono?"}

    q3 -->|Nao| sinc["NIVEL 2 - interface sincrona<br/>core:native-bridge, sem callback<br/>exemplo: DeviceScanner.isAvailable"]
    q3 -->|Sim| async["NIVEL 3 - interface + callback + Cancellable<br/>exemplo: DeviceScanner"]

    sinc --> impl["Implementacao NA CASCA<br/>androidApp em Kotlin, iosApp em Swift"]
    async --> impl
    impl --> injeta["A casca constroi e entrega no initKoin"]
```

### Os três níveis da fronteira nativa

Confundir os níveis é o que faz o padrão parecer pesado. Cada um tem um exemplo
vivo no template:

| Nível | Quando | Exemplo aqui | Custo |
| --- | --- | --- | --- |
| **1. `expect/actual`** | O Kotlin/Native já alcança a API (`UIDevice`, `Build`) | `platformName()` | Uma função por plataforma |
| **2. Interface síncrona** | Só o SDK/Swift alcança, mas responde na hora | `DeviceScanner.isAvailable` | Interface + impl na casca |
| **3. Interface + callback + `Cancellable`** | Demora **e** segura recurso enquanto roda | `DeviceScanner` | O contrato completo |

O nível 2 **não tem engine dedicada** no template: o `isAvailable` do
`DeviceScanner` é exatamente ele — uma pergunta ao SDK que responde na hora, sem
callback e sem nada a cancelar. Uma engine só-síncrona seria a mesma interface
sem o `startScan`.

Duas perguntas resolvem qualquer caso:

1. **O Kotlin/Native alcança sozinho?** Se sim, nível 1 — não invente interface.
2. **O resultado é assíncrono?** Se não, nível 2. O Swift não consegue
   implementar uma função `suspend` do Kotlin, então assíncrono obriga callback
   (ADR 0006) — não é escolha de estilo.

E o `Cancellable` só carrega peso quando o trabalho nativo **continua consumindo
algo** se ninguém o parar:

| Cenário | Nível | Cancelamento pesa? |
| --- | --- | --- |
| Versão do SO, locale | 1 | — |
| SDK inicializado? token em cache? | 2 | — |
| Scan BLE de netconfig | 3 | **Sim** — o rádio segue varrendo |
| Preview/stream de câmera | 3 | **Sim** — sessão de vídeo aberta |
| Leitura de QR code | 3 | **Sim** — câmera aberta |
| Consulta de status via SDK (rede) | 3 | **Sim** — requisição em voo |

### O contrato de callback (nível 3)

A implementação **precisa** honrar, e o adapter depende disso:

- callbacks entregues de forma **serializada**, na main thread;
- o callback de término é chamado **no máximo uma vez**;
- depois de `cancel()`, nenhum callback é entregue.

O segundo item não é preciosismo: `resume` concorrente numa continuation é
`IllegalStateException`, e `trySend` após `close` num Flow vira evento perdido.

**Atenção ao que "main thread" significa aqui:** só a *entrega do callback*.
O trabalho de um SDK real (varredura BLE, decode de vídeo) roda nas threads do
próprio SDK — nunca na main. E dados de alta frequência (frames, áudio) **não
atravessam a fronteira**: ficam na ilha nativa (SDD 02).

Em forma de tabela, para consulta rápida:

| Quero adicionar… | Vai em |
| --- | --- |
| Tela, ViewModel, entidade, repositório de uma feature | `feature/<nome>/` |
| **Uma tela Compose** | `feature/<nome>/ui/` — **sempre**, sem exceção |
| **Um destino novo** | rota em `nav/Route.kt`, o composable em `feature/<nome>/ui/<Nome>Destinations.kt` e um `composable<Route.X>` em `ui/App.kt` |
| **Uma superfície nativa** | a casca a constrói e a entrega como parâmetro do `App`; o destino em volta é Compose |
| Algo usado por duas ou mais features | o `core:<assunto>` dele; módulo novo só com o segundo consumidor |
| Componente de tela sem modelo de domínio, cor, espaçamento | `core:ui:designsystem` |
| Fake usado por mais de um módulo | `core:testing` |
| Versão do SO, locale, dado de plataforma síncrono | `expect` em `core:native-bridge/` + `actual` nos dois source sets |
| Chamada HTTP | `feature/<nome>/data/`, com o `HttpClient` injetado e `apiCall { }` do `core:network` |
| Contrato de SDK nativo (câmera, BLE, IoT) | `core:native-bridge/` — interface + `Cancellable` |
| Implementação desse SDK | `androidApp/` (Kotlin) e `iosApp/` (Swift) |
| Registro de uma feature no grafo | `feature/<nome>/di/<Nome>Module.kt` + uma linha no `AppKoin` |
| Ícone, manifesto, permissão, `Info.plist` | a casca correspondente |
| Regra de quality gate, target, versão de lib | `build-logic/` ou `gradle/libs.versions.toml` |

## Dentro de uma feature

```mermaid
graph LR
    ui["ui/<br/>composables<br/>casca fina"] --> pres["presentation/<br/>ViewModel<br/>toda a logica de tela"]
    pres --> dom["domain/<br/>entidade + porta<br/>Kotlin puro"]
    data["data/<br/>implementa a porta"] --> dom
    di["di/<br/>modulo Koin da feature"] -.->|monta| pres
    di -.->|monta| data
```

Sem camada de use case: o ViewModel depende da **porta**, não da implementação
(ADR 0005). As setas são as regras de dependência do SDD 02 — `domain` não
aponta para ninguém, e nenhuma feature aponta para outra feature.

## Navegação: onde mora cada peça

```mermaid
graph LR
    casca["casca<br/>MainActivity, ContentView"] -->|"App(devicePreview)"| app["ui/App.kt<br/>NavHost"]
    app --> route["nav/Route.kt"]
    app --> dest["feature/nome/ui/<br/>NomeDestinations.kt"]
    dest --> tela["feature/nome/ui/<br/>NomeScreen.kt"]
    tela -.->|callback simples| app
```

| Pergunta | Resposta |
| --- | --- |
| Onde ponho uma tela Compose? | `feature/<nome>/ui/` |
| Onde ligo rota a tela? | `composable<Route.X>` no `ui/App.kt` |
| Onde ponho o título? | no `<Nome>Destinations.kt` da feature |
| Onde escolho entre duas rotas? | função pura em `nav/`, com teste |
| Onde entra a tela de um SDK? | numa superfície que a casca entrega ao `App` |
| Como a pilha sobrevive à morte de processo? | o `NavHost` guarda as rotas serializadas |
| Onde guardo o que atravessa telas? | num `@Single`, não na composição |

## Um caminho de ponta a ponta

Para ver os saltos e o que cada um faz:

```mermaid
sequenceDiagram
    participant UI as DeviceListScreen
    participant VM as DeviceListViewModel
    participant Repo as PlatformDeviceRepository
    participant Flow as callbackFlow adapter
    participant Eng as DeviceScanner na casca

    UI->>VM: startScan()
    VM->>Repo: discover()
    Repo->>Flow: coleta comeca
    Flow->>Eng: startScan(callback), devolve Cancellable
    Eng-->>Flow: onDeviceFound(...)
    Flow-->>VM: ScanEvent.Found
    VM-->>UI: lista cresce

    Note over UI,Eng: usuario sai da tela ou aperta parar
    UI->>VM: stopScan() ou viewModelScope cancela
    VM->>Flow: coleta cancelada
    Flow->>Eng: awaitClose dispara handle.cancel()
    Note over Eng: recurso nativo desligado de verdade
```

O contrato da engine é o mesmo nas duas plataformas; o que muda é quem o
implementa — Kotlin no `androidApp`, Swift no `iosApp`. Em `commonTest`, um Fake
substitui os dois, e é por isso que toda a lógica acima é testável sem device
nem simulador.
