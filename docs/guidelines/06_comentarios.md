# Guidelines 06 — Comentários

> **O que este tema cobre:** o que um comentário pode dizer, e quanto.

## Regras

- Comentário responde **o que quebra se mexerem aqui**: restrição, armadilha, "por que
  assim e não do jeito óbvio".
- **No máximo 4 linhas por bloco**, contando `/**` e `*/`, em Kotlin e Swift. O que não cabe é
  explicação de arquitetura, e o lugar dela é o SDD ou o ADR.
- Aponte, não repita: `(ADR 0007)`, `(DEBT-0009)`, `(SDD 03)`. Duas cópias divergem, e a do
  código envelhece primeiro.
- Não repita o nome do símbolo, não descreva a linha seguinte e não conte histórico ("antes
  era assim"): isso é do git.

## Como se verifica

`make comments-check` mede o tamanho. O `make docs-check` acusa `DEBT-NNNN` que não existe.
