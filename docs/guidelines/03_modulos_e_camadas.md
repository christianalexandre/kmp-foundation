# Guidelines 03 — Módulos e camadas

> **O que este tema cobre:** quem pode depender de quem. O mapa de hoje está no
> [SDD 03](../sdd/03_mapa_de_codigo.md), e o porquê, no [ADR 0008](../adr/0008-modulos-gradle-por-feature-e-core.md).

## Entre módulos

1. **Feature não depende de feature.** O que duas precisam vai para um `core:*`; composição
   entre elas é do `:shared`.
2. **`core:*` não conhece feature nem `:shared`.** Só o `:shared` conhece features.
3. **`core:ui:*` é só tela:** depende apenas de outro `core:ui:*` e não recebe modelo de
   domínio.
4. **`core:common` não recebe modelo de domínio nem contrato de feature.** O que entra nele
   chega a todo lugar.
5. **`core:testing` só entra em `commonTest`.**
6. **Módulo novo aplica um convention plugin**, nunca configuração copiada.
7. **Módulo `core:*` novo nasce com o segundo consumidor.** Antes disso, o código fica na
   feature que o usa: módulo por antecipação vira gaveta. A exceção é o `core:network`
   (ADR 0012).

## Dentro da feature

1. `domain` é Kotlin puro: não importa `data`, `presentation`, `ui` nem `androidx`.
2. `data` implementa as portas de `domain`.
3. `presentation` depende da porta, nunca da implementação, e não importa Compose.
4. `ui` só consome `presentation` e o design system.
5. Chamada de rede só em `data/`, com o `HttpClient` injetado e dentro de `apiCall { }`
   (ADR 0012).
6. **Sem camada de use case** (ADR 0005). Regra que não cabe no ViewModel nem no
   repositório é função pura em `domain/`.
7. Cada feature declara o próprio módulo em `di/<Nome>Module.kt` (ADR 0009). Classe entra no
   grafo por anotação; `koin.get()` em código de produção é defeito.

O `initKoin()` é chamado pela casca da aplicação (`Application`, `iOSApp`), nunca por
Activity, composable ou `ContentView` (ADR 0003).

## Como se verifica

`make modules-check` confere os itens 1, 2, 3 e 5 dos módulos e 1 a 4 das camadas. O resto é
review do `build.gradle.kts`.
