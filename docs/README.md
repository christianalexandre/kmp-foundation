# Documentação

Cinco pastas, cinco perguntas. Cada uma tem `README.md` (regras e índice) e `_template.md` (de
onde nasce arquivo novo).

| Onde | Responde | Natureza |
| --- | --- | --- |
| [`sdd/`](sdd/README.md) | O que é o projeto e onde fica cada coisa? | Descritivo, estado atual |
| [`guidelines/`](guidelines/README.md) | Como eu escrevo isto? | Prescritivo |
| [`adr/`](adr/README.md) | Por que se decidiu assim? | Imutável depois de `Approved` |
| [`rfc/`](rfc/README.md) | O que ainda está em discussão? | Proposta |
| [`tech-debt/`](tech-debt/README.md) | O que se sabe que falta? | Dívida consciente, **com gatilho** |

## Dois jeitos de numerar

| Pasta | Nome | O número é |
| --- | --- | --- |
| `sdd/`, `guidelines/` | `01_tema.md` | **ordem de leitura**: pode mudar; sem frontmatter |
| `adr/`, `rfc/`, `tech-debt/` | `0001-titulo-curto.md` | **identidade**: nunca se reaproveita; com frontmatter |

## O fluxo

Tarefa → decisão pelo SDD e pelo guidelines → código e documentação **no mesmo PR**. Decisão nova
de arquitetura vira ADR; o que ficou faltando vira dívida com gatilho.

O `make docs-check` confere nomes, índices, gatilhos, links e adaptadores. O ponto de entrada dos
assistentes de código é o [`AGENTS.md`](../AGENTS.md).
