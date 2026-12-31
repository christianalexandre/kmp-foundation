---
id: ADR-0010
title: O Compose é dono da pilha, com navigation-compose
status: Approved
author: Christian Alexandre
date: 2026-12-31
---

# ADR 0010 — O Compose é dono da pilha, com navigation-compose

Substitui o [ADR 0007](0007-container-nativo-dono-da-pilha.md).

## Contexto

O ADR 0007 pôs o container nativo como dono da pilha por um requisito: uma tela **inteiramente
nativa**, de SDK, precisava ser destino de topo, com telas Compose por cima. O requisito caiu. Num
projeto irmão, com um SDK de vídeo real, a parte nativa coube num retângulo dentro de uma tela
Compose, nas duas plataformas. Sem tela nativa inteira, sobra só o custo: uma raiz Compose por
destino, duas cascas que navegam e rota convertida em texto para atravessar o `Intent`.

O segundo argumento era o gesto de voltar do iOS. O `NavHost` acompanha o progresso do gesto e
permite cancelá-lo, e no projeto irmão isso foi aprovado em iPhone físico.

| Opção | A favor | Contra |
| --- | --- | --- |
| Container nativo dono da pilha | Transição do sistema | Uma raiz Compose por destino, casca com lógica, rota convertida em texto |
| **`navigation-compose`** | Uma composição, pilha e ViewModel por destino prontos | Mais uma biblioteca, que precisa acompanhar o CMP |

## Decisão

- Um `NavHost`, no `ui/App.kt` do `:shared`; uma `MainActivity` no Android e um
  `ComposeUIViewController` no iOS.
- Rota é `@Serializable` e carrega **id, nunca objeto**: é o que permite restaurar a pilha.
- **O nativo é uma superfície dentro de um destino**, e não um destino. A casca a entrega como
  parâmetro do `App`.
- Cada feature expõe `<Nome>Destinations.kt`, com moldura, título e ViewModel. Tela recebe callback
  simples e não conhece `Route`.
- `navigate(Route.X(id))` no `App.kt` é ligação, não decisão. **`if` ou `when` que escolhe entre
  rotas** é função pura em `nav/`, com teste.

## Consequências

**A favor:** as cascas perdem a navegação inteira; o cabeçalho é escrito uma vez; a pilha volta
depois de morte de processo sem código nosso.

**Contra:** a transição é a do Compose, não a do UIKit. O gesto de voltar precisa ser julgado em
aparelho físico (DEBT-0014).

**Reabre a decisão:** um SDK cuja tela não possa ser hospedada dentro de um destino, ou o gesto de
voltar reprovado em aparelho.
