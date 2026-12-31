---
id: DEBT-0013
title: Testes de tela não rodam na JVM
status: Open
author: Christian Alexandre
date: 2026-12-31
trigger: O Robolectric ativar no host test do AGP 9, ou a CI passar a rodar o simulador iOS
---

# DEBT 0013 — Testes de tela não rodam na JVM

- **O quê:** o `AppNavigationTest` é excluído do host test do Android e só roda no simulador iOS. Numa
  CI sem macOS, a navegação não é verificada.
- **Por quê adiado:** o `ui-test` do Compose exige Robolectric na JVM, e num projeto irmão ele não
  ativou com o host test do AGP 9. No Mac o teste roda no `make check` e no pre-push.
- **Gatilho:** o Robolectric ativar no host test do AGP 9, ou a CI passar a rodar o simulador iOS.
