---
id: DEBT-0005
title: Duas regras de formatação desligadas
status: Open
author: Christian Alexandre
date: 2026-08-11
trigger: O time preferir o estilo ktlint_official puro
---

# DEBT 0005 — Duas regras de formatação desligadas

- **O quê:** `ktlint>ClassSignature` e `ktlint>FunctionSignature` estão
  `active: false` no `detekt.yml`. Elas exigem colapsar assinaturas numa linha
  só quando couber.
- **Por quê:** com DI manual por construtor, parâmetros entram e saem com
  frequência; a forma multi-linha com trailing comma mantém o diff restrito à
  linha alterada. Foi escolha de estilo, não limitação da ferramenta.
- **Gatilho:** revisar se o time preferir o estilo `ktlint_official` puro.
