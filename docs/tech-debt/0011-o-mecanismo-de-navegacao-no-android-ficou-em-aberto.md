---
id: DEBT-0011
title: O mecanismo de navegação no Android ficou em aberto
status: Open
author: Christian Alexandre
date: 2026-08-13
trigger: O RFC da biblioteca de navegação
---

# DEBT 0011 — O mecanismo de navegação no Android ficou em aberto

- **O quê:** o ADR 0007 fixou a posse da pilha e o contrato, mas **não** decidiu se
  o Android usa Activity por destino ou raiz única com Compose desenhando o topo.
- **Por quê adiado:** a motivação do container nativo é fidelidade de transição e
  swipe-back, argumento **inteiramente iOS**. No Android não existe transição de
  push cuja qualidade se perca ao desenhar em Compose. E a escolha depende da
  biblioteca, que também não foi decidida.
- **Consequência aceita:** as duas plataformas podem divergir no mecanismo mantendo
  o mesmo contrato — assimetria deliberada, não acidente. É o que já acontece hoje
  na bancada e no `imou-smart-home`.
- **Gatilho:** o RFC da biblioteca de navegação. Decidir os dois juntos.
