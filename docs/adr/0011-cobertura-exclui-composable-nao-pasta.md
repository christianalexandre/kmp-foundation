---
id: ADR-0011
title: A cobertura exclui a função @Composable, não a pasta ui/
status: Approved
author: Christian Alexandre
date: 2026-12-31
---

# ADR 0011 — A cobertura exclui a função @Composable, não a pasta ui/

## Contexto

O Kover ignorava `*.ui.*` inteiro. Função comum escrita nessa pasta, como uma conta ou uma
formatação, saía da medição sem ninguém notar, e a regra "lógica não mora em `ui/`" dependia de
review.

## Decisão

- O filtro exclui `annotatedBy("androidx.compose.runtime.Composable")` e as classes que o
  compilador do Compose gera.
- A única exceção por nome são os tokens do design system (`*.designsystem.theme.*`): valor puro,
  sem comportamento a verificar.

## Consequências

**A favor:** a regra e a medição passam a ser a mesma. O código que estava escondido apareceu na
primeira execução: as rotas não tinham teste.

**Contra:** função comum em `ui/` precisa de teste ou precisa sair de lá.

**Passa a ser proibido:** excluir pacote inteiro da cobertura. Na terceira exceção por nome, esta
decisão se reabre.
