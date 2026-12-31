---
id: ADR-0009
title: Injeção de dependência com Koin e plugin de compilador
status: Approved
author: Christian Alexandre
date: 2026-12-31
---

# ADR 0009 — Injeção de dependência com Koin e plugin de compilador

Substitui o [ADR 0001](0001-injecao-de-dependencia-manual.md).

## Contexto

O ADR 0001 escolheu DI manual enquanto o grafo fosse pequeno, e recusou o Koin porque dependência
faltando só aparecia com o app aberto. Os dois motivos mudaram: com um módulo por feature
(ADR 0008), cada classe nova passava por três arquivos (a classe, o grafo da feature e o
`AppGraph`), e o Koin ganhou um plugin de compilador que confere o grafo.

| Opção | A favor | Contra |
| --- | --- | --- |
| DI manual | Sem dependência, erro na hora | Encanamento escrito à mão a cada classe |
| Koin com KSP | Sem plugin de compilador | Código gerado por módulo; o processador só existe na linha 2.x |
| **Koin com plugin de compilador** | Anotação no construtor, um plugin por módulo, confere ao compilar | Acoplado à versão do Kotlin |
| Metro | Tudo em compilação | Sem integração de ViewModel para Compose Multiplatform |

Verificado neste repositório, com Koin 4.2.2, plugin 1.2.4 e Kotlin 2.3.21:

- Compila para Android e iOS. O plugin avisa que 2.3.21 não está na lista dele e usa o adaptador
  do 2.3.20.
- Sem o `@Single` de um repositório, o `:shared` não compila (`KOIN-D001`), nos dois alvos.
- **No build incremental essa conferência pode não rodar**: se o `:shared` não recompila, o erro
  passa. O teste do grafo pegou o caso.

## Decisão

- Cada feature declara um `@Module` com `@ComponentScan` em `di/<Nome>Module.kt`. O `AppKoin`, no
  `:shared`, lista os módulos: uma linha por feature.
- `@Single` no que vive com o app, `@KoinViewModel` nos ViewModels, `@InjectedParam` no que vem da
  rota.
- `initKoin()` é chamado uma vez pela casca dona da aplicação (o ADR 0003 continua valendo) e
  recebe o que só a casca constrói.
- `AppKoinTest` resolve **todos** os ViewModels do app.

## Consequências

**A favor:** classe nova entra no grafo pela anotação; o ViewModel é escopado ao destino por
`koinViewModel()`.

**Contra:** o grafo vive num contexto global, então todo teste que o sobe chama `stopKoin()`; e
subir o Kotlin passa a exigir conferir o plugin (DEBT-0015).

**Passa a ser proibido:** tipo do Koin em `androidApp` ou `iosApp`; `koin.get()` dentro de classe
de produção; ViewModel fora do `AppKoinTest`.
