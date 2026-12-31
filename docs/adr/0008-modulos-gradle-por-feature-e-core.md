---
id: ADR-0008
title: Um módulo Gradle por feature e por assunto de core
status: Approved
author: Christian Alexandre
date: 2026-12-31
---

# ADR 0008 — Um módulo Gradle por feature e por assunto de core

## Contexto

O template nasceu com um módulo KMP só, o `composeApp`, e as regras "feature não importa de
feature" e "`core/` não conhece feature" dependiam de review. O SDD 02 já descrevia o caminho
para dividir, e a organização por pasta foi feita para isso.

Em 2026 a JetBrains também mudou a estrutura padrão do Kotlin Multiplatform: o módulo
compartilhado passou a se chamar `shared`, com cada app em módulo próprio
([anúncio](https://blog.jetbrains.com/kotlin/2026/05/new-kmp-default-structure/)).

| Opção | A favor | Contra |
| --- | --- | --- |
| Um módulo com pastas | Build simples | Regra de dependência só no review |
| **Módulos por feature e por assunto** | O Gradle recusa ciclo, e um script confere o resto | Mais arquivos de build |
| Módulos por camada (`domain`, `data`, `ui`) | Camadas isoladas | Toda feature mexe em todos eles |

## Decisão

- `composeApp` vira **`shared`**, e o framework iOS, `Shared`. Ele só agrega: navegação,
  `AppGraph`, `RouteContent` e o framework.
- Cada feature é um módulo `:feature:<nome>`, com as camadas em pastas.
- `core` se divide por **assunto**: `:core:common`, `:core:native-bridge`,
  `:core:ui:designsystem` e `:core:testing`.
- A configuração mora em convention plugins; o módulo declara só o que é dele.

DI manual (ADR 0001), ausência de use case (ADR 0005) e navegação (ADR 0007) não mudam.

## Consequências

**A favor:** a regra de dependência deixa de ser combinado; mexer numa feature recompila só ela e
o `:shared`; a cobertura de 80% passa a valer por módulo, então um não esconde o outro.

**Contra:** cada módulo tem custo de configuração no Gradle, e o que o Swift implementa precisa
de `export()` no framework.

**Passa a ser proibido:** feature depender de feature, `core:*` conhecer feature, e módulo
`core:*` criado antes do segundo consumidor. Os quatro que nascem aqui já têm consumidor.
