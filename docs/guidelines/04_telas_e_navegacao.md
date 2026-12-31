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

- Quem decide o destino é a `NavigationPolicy`, em função pura. Casca e tela não decidem
  (ADR 0007).
- Tela recebe callback simples (`onDeviceSelected`), nunca `Route`.
- Rota carrega **id, nunca objeto**.
- Destino novo mexe em `Route`, `NavigationPolicy`, `RouteTitle` e no `when` do
  `RouteContent`, nesta ordem.

## Como se verifica

`grep -rn "collectAsState()" feature` e `grep -rnE "Color\(0x|[0-9]\.dp" feature` voltam
vazios. A política e os títulos têm teste em `shared/src/commonTest`.
