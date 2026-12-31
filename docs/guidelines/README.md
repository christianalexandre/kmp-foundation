# Guidelines — como se escreve aqui

**Prescritivo.** O que descreve o sistema mora em [`../sdd/`](../sdd/README.md).

Um tema por arquivo, `NN_tema.md`, a partir de [`_template.md`](_template.md). Regra é curta, no
imperativo e **verificável**: se ninguém consegue apontar a violação num review, é preferência,
e preferência não entra. Não existe exceção silenciosa: ou é defeito, ou a regra muda por PR.

## Índice

| Tema | Cobre |
| --- | --- |
| [`01_estilo.md`](01_estilo.md) | Quem decide a formatação e como abrir exceção |
| [`02_nomenclatura_e_idioma.md`](02_nomenclatura_e_idioma.md) | Idioma, pacote, nome de módulo e sufixos |
| [`03_modulos_e_camadas.md`](03_modulos_e_camadas.md) | Quem pode depender de quem, entre módulos e entre camadas |
| [`04_telas_e_navegacao.md`](04_telas_e_navegacao.md) | O padrão de toda tela, tokens do design system e quem decide a rota |
| [`05_fronteira_nativa.md`](05_fronteira_nativa.md) | Contrato, callback e cancelamento com SDK nativo |
| [`06_comentarios.md`](06_comentarios.md) | O que um comentário pode dizer, e quanto |
| [`07_testes.md`](07_testes.md) | Fakes, onde o teste mora e o que conta para os 80% |
| [`08_commits_e_pr.md`](08_commits_e_pr.md) | Formato do commit, da branch e do PR |
