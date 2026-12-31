---
id: DEBT-0008
title: CI/CD — e os gates que dependem dela
status: Open
author: Christian Alexandre
date: 2026-08-11
trigger: O segundo contribuidor ativo, ou a primeira violação do gate de cobertura que ninguém notou
---

# DEBT 0008 — CI/CD — e os gates que dependem dela

- **O quê:** pipeline executando `./gradlew check` + builds Android/iOS em PR.
- **Por quê adiado:** fora do escopo desta fase por decisão do projeto.
- **Escopo obrigatório quando existir** (decisão de 2026-08-11): **gate de
  cobertura ≥ 80%** e lint completo. A cobertura saiu do pre-push porque
  bloqueava o push de trabalho em andamento — subir branch para backup, abrir
  PR em draft ou empurrar um spike são usos legítimos, e cobertura deve
  **bloquear o merge, não o push**. Localmente ficou o que nunca é WIP legítimo:
  teste quebrado (`allTests`, JVM **e** iOS, ~6s no pre-push) e lint (`detekt`,
  <1s no pre-commit).
- **Urgência maior desde 2026-08-11:** ao tirar a cobertura do pre-push
  (bloqueava WIP legítimo), o gate de 80% **deixou de rodar automaticamente em
  qualquer lugar**. Hoje ele só existe se alguém rodar `make check` na mão. A CI
  não é só conveniência — é o que devolve um gate que o projeto já tinha.
- **Gatilho:** repositório compartilhado com mais de um contribuidor ativo, ou
  antes disso se o gate de cobertura começar a ser violado sem ninguém notar.
