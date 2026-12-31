# Guidelines 05 — Fronteira nativa

> **O que este tema cobre:** como o Kotlin fala com SDK e código de plataforma. Os três
> níveis e quando usar cada um estão no [SDD 03](../sdd/03_mapa_de_codigo.md).

## Regras

- O contrato mora em `core:native-bridge`; a implementação, na casca. **Tipo de fornecedor
  não sai da casca.**
- Interface que o Swift implementa não tem `suspend`, `sealed` nem genérico na assinatura:
  usa callback explícito.
- **Cancelamento é por chamada:** `start(...)` devolve um `Cancellable`. Engine com
  `cancel()` global, ou que guarda "a chamada atual", cancela a chamada dos outros
  (ADR 0004).
- A implementação devolve `CallHandle { ... }`, nunca uma classe própria (ADR 0006).
- Callbacks chegam em série, na main thread; o de término, no máximo uma vez; nada depois
  do `cancel()`.
- O Kotlin não chama a interface direto: sempre pelo adapter (`Flow` ou `suspend`).
- Dado de alta frequência (frame, áudio) não atravessa a fronteira.

## Como se verifica

Review. O adapter é testado em `commonTest` com o Fake de `core:testing`; a implementação da
casca ainda não tem teste (DEBT-0009).
