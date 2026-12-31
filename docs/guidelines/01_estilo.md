# Guidelines 01 — Estilo e ferramentas

> **O que este tema cobre:** quem decide a formatação e como abrir exceção.

## Regras

- **Detekt** com o ktlint embutido é a fonte única de estilo no Kotlin. A config é o
  `detekt.yml` da raiz, sobre os defaults; qualquer achado falha o build
  (`failOnSeverity = Info`), inclusive nos convention plugins de `build-logic/`.
- **SwiftLint** faz o mesmo no Swift (`.swiftlint.yml`, `--strict`), fora do Gradle.
- O `.editorconfig` mantém IDE e ktlint alinhados: 4 espaços, linha de 120.
- Exceção pontual usa `@Suppress` com a justificativa ao lado. Exceção que se repete vira
  regra no `detekt.yml`, por PR.
- Versão de biblioteca mora em `gradle/libs.versions.toml`, nunca no módulo.

## Como se verifica

`make lint`. O pre-commit roda o mesmo nos arquivos em stage.
