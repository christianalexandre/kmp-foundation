# Guidelines 08 — Commits, branches e PR

> **O que este tema cobre:** o formato do que vai para o git.

## Regras

- Branch: `<tipo>/<kebab-slug>`, como `feat/leitura-ble`. Com ticket, ele vem antes do slug.
- Commit: **Conventional Commits**, `tipo(escopo): descrição no imperativo`, em português e
  com até 72 caracteres. O corpo diz o **porquê**; o diff já mostra o quê.
- Tipos: `feat`, `fix`, `chore`, `docs`, `refactor`, `test`, `perf`, `build`, `ci`, `style`.
- Sem trailer `Co-Authored-By`.
- PR pequeno e com um assunto. A descrição lista as decisões tomadas e **o que rodou e o que
  não rodou**.

## Como se verifica

O hook `commit-msg` (`scripts/check-commit-msg.sh`) recusa mensagem fora do formato.
