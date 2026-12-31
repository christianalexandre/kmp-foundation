---
id: DEBT-0009
title: As implementações de engine nativa estão fora de qualquer gate
status: Open
author: Christian Alexandre
date: 2026-08-12
trigger: A primeira engine real no clone
---

# DEBT 0009 — As implementações de engine nativa estão fora de qualquer gate

- **O quê:** `AndroidDeviceScanner` (Kotlin, em `androidApp/`) e
  `SwiftDeviceScanner` (Swift, em `iosApp/`) não têm teste. O contrato e o
  adapter são cobertos em `commonTest` pelo `FakeDeviceScanner`, mas as duas
  implementações reais, não.
- **Piorou em 2026-08-13** ao remover a `features/welcome`: as engines de
  saudação saíram junto, e com elas o exemplo síncrono. Sobrou só o scanner, que
  é o caso **mais** difícil de testar dos dois — tem timer e cancelamento.
- **Piorou em 2026-08-12** ao mover a engine Android para a casca (SDD 03): a
  decisão de arquitetura está certa, mas o efeito colateral é que as duas
  implementações passaram a viver em módulos **sem medição de cobertura**. O
  Kover marcar 100% hoje diz respeito ao módulo compartilhado, não ao app.
- **Por quê adiado:** exige escolher e montar duas ferramentas novas —
  Robolectric (ou teste instrumentado) para o `androidApp` e XCTest para o
  `iosApp` — e o template não tem engine real para justificar o custo.
- **Risco aceito:** um defeito na engine só aparece rodando o app. Mitigado em
  parte porque a engine é fina por contrato (ADR 0004: sem estado de chamada).
- **Gatilho:** primeira engine real no clone (Imou/Tuya). Aí a implementação
  deixa de ser trivial e o teste passa a valer mais que o custo do setup.
