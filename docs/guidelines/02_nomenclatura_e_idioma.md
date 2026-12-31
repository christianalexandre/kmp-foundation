# Guidelines 02 — Nomenclatura e idioma

> **O que este tema cobre:** em que língua se escreve cada coisa e como se dá nome.

## Regras

- **Código em inglês**, sem exceção: classe, função, variável, nome e dado de teste.
- **Prosa em português**: comentário, `docs/`, commit e PR.
- **Texto de tela em português**: é conteúdo de produto, não código.
- O **pacote segue o módulo**: `:core:ui:designsystem` é `<base>.core.ui.designsystem`. O
  hífen some no pacote (`:core:native-bridge` é `core.nativebridge`).
- Módulo tem nome de **assunto** (`core:native-bridge`), nunca de categoria (`core:utils`).
- Nome de teste descreve o comportamento, em camelCase:
  `loadsOnCreationWithoutTheScreenAskingForIt`.
- Sufixos: `<Tela>Screen`, `<Tela>ViewModel`, `<Tela>UiState`, `<Nome>Module`, `<Nome>Destinations`, `Fake<Porta>`.

## Como se verifica

Review. O namespace Android sai do caminho do módulo, no `KmpModuleConventionPlugin`.
