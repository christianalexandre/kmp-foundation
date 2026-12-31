---
id: DEBT-0016
title: A camada de rede ainda não tem consumidor
status: Open
author: Christian Alexandre
date: 2026-12-31
trigger: A primeira chamada de rede real no clone
---

# DEBT 0016 — A camada de rede ainda não tem consumidor

- **O quê:** nenhuma feature usa o `core:network`. Os testes usam o `MockEngine`; o engine de verdade
  foi exercitado à mão, uma vez, no Android (JVM) e no simulador iOS. A build de release não foi
  testada fazendo uma chamada.
- **Por quê adiado:** o exemplo do template não tem servidor, e depender de um serviço público
  deixaria os testes instáveis.
- **Gatilho:** a primeira chamada de rede real no clone. Conferir a chamada na build de release, por causa do R8.
