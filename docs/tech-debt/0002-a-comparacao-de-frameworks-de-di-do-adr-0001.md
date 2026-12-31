---
id: DEBT-0002
title: A comparação de frameworks de DI do ADR 0001 já envelheceu
status: Open
author: Christian Alexandre
date: 2026-08-11
trigger: O gatilho do ADR 0001 (repasse manual recorrente, ou ~8 singletons no AppGraph) ou o do ADR 0003 (um terceiro escopo)
---

# DEBT 0002 — A comparação de frameworks de DI do ADR 0001 já envelheceu

- **O quê:** a tabela de alternativas do ADR 0001 (2026-08-11) registra dois
  fatos que não valem mais. ADR é imutável por regra (`docs/README.md`), então
  a correção fica aqui, e vale como insumo para a RFC quando o gatilho disparar:
  - **Koin não é mais "erro em runtime".** Ganhou um plugin de compilador que
    verifica o grafo em tempo de compilação — bindings faltando quebram o build.
    Era o argumento central contra ele.
  - **Metro não é mais "framework novo".** Está em 1.x, em produção no Cash App,
    e a tabela de compatibilidade cobre o Kotlin **2.3.21** deste projeto
    (Metro 0.10.0+). É plugin de compilador, não KSP — este projeto hoje não tem
    KSP nenhum, então evitá-lo é um ganho real de superfície de build.
- **O que continua valendo:** a política de compatibilidade do Metro é `N+.2`
  (uma versão construída contra 2.3.0 tenta suportar até 2.3.20), ou seja, é o
  mesmo acoplamento versão-a-versão que já pagamos com AGP ↔ Android Studio
  (invariante no SDD 01). Toda subida de Kotlin passa a exigir consultar a
  matriz do Metro antes.
- **Por quê não decidimos agora:** o motivo do ADR 0001 segue de pé — o grafo
  real não existe. O que mudou é que os **escopos** agora estão explícitos
  (ADR 0003), que era o pré-requisito para escolher com critério.
- **Gatilho:** o do ADR 0001 (repasse manual virando reclamação recorrente, ou
  ~8 singletons compartilhados no `AppGraph`), ou o do ADR 0003 (aparecer um
  terceiro escopo, entre aplicação e tela). Ao disparar: RFC comparando Metro e
  Koin **com os dados de um spike**, não com tabela de memória.
