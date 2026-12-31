# Guidelines 07 — Testes e cobertura

> **O que este tema cobre:** o que se testa, com o quê, e o que conta para o gate.

## Regras

- **Fakes, não mocks.** Fake é uma implementação mínima da interface, com estado
  inspecionável. Framework de mock acopla o teste à implementação e não existe em
  Kotlin/Native.
- Fake usado por um módulo só mora no `commonTest` dele. Usado por dois, vai para
  `core:testing`.
- Teste mora em `commonTest` sempre que a lógica é comum: roda na JVM e no iOS.
- Arrange, Act, Assert, separados por linha em branco.
- ViewModel é testado com `Dispatchers.setMain(StandardTestDispatcher())` no `@BeforeTest` e
  `resetMain` no `@AfterTest`.
- **Cobertura de linha ≥ 80% em cada módulo**, não na média: módulo bem coberto não esconde
  o vizinho.
- Fora da conta: função `@Composable`, tokens do design system, `core:testing` e as cascas. É por
  isso que lógica não mora dentro de um composable (ADR 0011).
- Todo ViewModel novo entra no `AppKoinTest`; teste que sobe o Koin chama `stopKoin()` no
  `@AfterTest` (ADR 0009).
- Teste de tela usa `runComposeUiTest` e roda só no simulador iOS (DEBT-0013).

## Como se verifica

`make check` (o Kover falha o build). `make coverage` gera os relatórios HTML por módulo.
