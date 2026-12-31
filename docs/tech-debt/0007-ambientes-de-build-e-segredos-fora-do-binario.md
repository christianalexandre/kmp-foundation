---
id: DEBT-0007
title: Ambientes de build e segredos fora do binário
status: Open
author: Christian Alexandre
date: 2026-08-11
trigger: A primeira chamada de rede real no clone
---

# DEBT 0007 — Ambientes de build e segredos fora do binário

- **O quê:** não há `buildTypes`/flavors nem geração de configuração — uma única
  build, sem noção de dev/staging/prod e sem caminho para credenciais.
- **Por quê adiado:** o template não fala com backend nenhum; a decisão depende
  de como o middleware do app real exporá ambientes.
- **Precedente a seguir:** no `imou-smart-home`, `appId`/`appSecret` vêm do
  `local.properties` (ou variável de ambiente) e são gerados em código por uma
  task do Gradle (`ImouSecrets`). O ADR 0001 de lá registra que **manter segredo
  no binário é inviável em produção** — extraível do APK/IPA. O template deve
  nascer com o caminho pronto para não repetir a correção tardia.
- **Gatilho:** primeira chamada de rede real no clone.
