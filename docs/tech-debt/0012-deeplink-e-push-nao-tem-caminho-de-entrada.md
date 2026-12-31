---
id: DEBT-0012
title: Deeplink e push não têm caminho de entrada
status: Open
author: Christian Alexandre
date: 2026-08-13
trigger: O primeiro deeplink ou push real no clone
---

# DEBT 0012 — Deeplink e push não têm caminho de entrada

- **O quê:** o ADR 0007 exige que a rota seja reconstruível a partir de um
  deeplink ou de um push, e é por isso que ela carrega **id, nunca objeto**. Hoje
  o único caminho de entrada exercitado é o `Intent` restaurado depois de morte
  de processo (`RouteCodec`) — não há esquema de URL registrado no `Info.plist`
  nem `intent-filter` no manifesto.
- **O que saiu, e por quê (2026-08-13):** existia uma `NavigationPolicy.fromDeeplink`
  testada e um `RootCoordinator.open(deeplink:)` que **ninguém chamava**, e o
  Android não tinha nada. Num repositório cujo valor é ser lido e entendido,
  código inalcançável ensina errado: dá a impressão de que o caminho existe.
  Preferimos a ausência declarada à presença falsa.
- **O que continua de pé:** a decisão que motivava tudo isso — rota carrega id, e
  a política decide o destino — está exercitada pelos outros caminhos e testada
  em `commonTest`. Reintroduzir o deeplink é escrever a política de volta e ligar
  duas pontas na casca, não redesenhar nada.
- **Cuidado ao reintroduzir:** deeplink vira **pilha**, não tela solta. Abrir um
  device direto da notificação sem a lista embaixo faz o voltar jogar o usuário
  para fora do app — no iOS é `setViewControllers`, no Android `startActivities`.
- **Gatilho:** primeiro deeplink ou push real no clone.
