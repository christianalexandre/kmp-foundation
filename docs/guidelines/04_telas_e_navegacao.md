# Guidelines 04 — Telas, design system e navegação

> **O que este tema cobre:** o padrão que toda tela copia.

## Telas

- **Carga inicial no `init` do ViewModel**, não em `LaunchedEffect`: o ViewModel sobrevive à
  recriação da Activity, a composição não.
- Ação que dispara trabalho **ignora reentrância** enquanto há uma em voo.
- Colete com **`collectAsStateWithLifecycle`**, nunca `collectAsState`.
- Erro vira texto no ViewModel de cada tela, nunca no composable (ADR 0002).
- Composable é casca fina: `if` de negócio ali é defeito, porque escapa da cobertura.

## Design system

- Espaçamento vem de `AppSpacing`; tema, de `AppTheme`. Tela não declara cor nem espaçamento
  cru.
- Componente que não conhece modelo de domínio nasce em `core:ui:designsystem`. O que
  conhece fica na feature dona do modelo.
- A moldura (fundo, insets, cabeçalho) é do `AppScreen`. Nenhuma tela trata inset.

## Navegação

- A pilha é do `NavHost`, no `App.kt` (ADR 0010). Casca não navega.
- Tela recebe callback simples (`onDeviceSelected`), nunca `Route` nem `NavController`.
- Rota carrega **id, nunca objeto**.
- `if` ou `when` que escolhe entre rotas é função pura em `nav/`, com teste. Montar a rota já
  escolhida, `navigate(Route.X(id))`, é ligação e fica no `App.kt`.
- Moldura, título e `koinViewModel()` ficam no `<Nome>Destinations.kt` da feature.
- O nativo é uma superfície dentro de um destino, nunca um destino.

## Como se verifica

`grep -rn "collectAsState()" feature` e `grep -rnE "Color\(0x|[0-9]\.dp" feature` voltam vazios. O
`AppNavigationTest` percorre os destinos no simulador iOS, e o `RouteTest` confere que toda rota
volta igual da serialização.
