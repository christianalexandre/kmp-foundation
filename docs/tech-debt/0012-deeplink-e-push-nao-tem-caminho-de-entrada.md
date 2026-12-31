---
id: DEBT-0012
title: Deeplink e push não têm caminho de entrada
status: Open
author: Christian Alexandre
date: 2026-08-13
trigger: O primeiro deeplink ou push real no clone
---

# DEBT 0012 — Deeplink e push não têm caminho de entrada

- **O quê:** não há esquema de URL no `Info.plist` nem `intent-filter` no manifesto. A rota já
  carrega só id, então dá para montá-la a partir de um link; falta quem a receba.
- **Por quê adiado:** código de entrada que ninguém chama dá a impressão de que o caminho existe.
- **Cuidado ao pagar:** deeplink vira **pilha**, não tela solta. Sem a raiz embaixo, o voltar joga
  o usuário para fora do app. O texto do link é entrada não confiável.
- **Gatilho:** o primeiro deeplink ou push real no clone.
