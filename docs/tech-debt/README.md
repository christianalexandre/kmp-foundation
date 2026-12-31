# Dívidas técnicas conscientes

Uma dívida por arquivo, `NNNN-titulo-curto.md`, a partir de [`_template.md`](_template.md).
O número é identidade: nunca muda nem se reaproveita, e é como o código a cita
(`DEBT-0004`).

**Dívida consciente é decisão; dívida esquecida é defeito.** O que separa as duas é o
gatilho, o *evento* que obriga a pagar. O `make docs-check` recusa dívida sem gatilho.

**Dívida paga sai da pasta**, no mesmo PR que a paga, junto com as referências a ela. O
texto fica no histórico do git. O que tem dono e prazo é issue, não dívida.

**Próximo número:** o maior já usado, mais um (já pagas: 0003).

## Índice

| # | Dívida | Gatilho |
| --- | --- | --- |
| [0001](0001-gate-de-regressao-visual-para-ui-snapshot-tests.md) | Gate de regressão visual para `ui/` (snapshot tests) | A primeira tela real com layout que valha proteger |
| [0002](0002-a-comparacao-de-frameworks-de-di-do-adr-0001.md) | A comparação de frameworks de DI do ADR 0001 já envelheceu | O gatilho do ADR 0001 (repasse manual recorrente, ou ~8 singletons no AppGraph) ou o do ADR 0003 (um terceiro escopo) |
| [0004](0004-detekt-em-versao-alpha.md) | Detekt em versão alpha | A versão 2.0.0 estável do Detekt sair |
| [0005](0005-duas-regras-de-formatacao-desligadas.md) | Duas regras de formatação desligadas | O time preferir o estilo ktlint_official puro |
| [0006](0006-icone-e-tema-do-app-android.md) | Ícone e tema do app Android | A clonagem para o app real |
| [0007](0007-ambientes-de-build-e-segredos-fora-do-binario.md) | Ambientes de build e segredos fora do binário | A primeira chamada de rede real no clone |
| [0008](0008-ci-cd-e-os-gates-que-dependem-dela.md) | CI/CD — e os gates que dependem dela | O segundo contribuidor ativo, ou a primeira violação do gate de cobertura que ninguém notou |
| [0009](0009-as-implementacoes-de-engine-nativa-estao-fora-de-qualquer.md) | As implementações de engine nativa estão fora de qualquer gate | A primeira engine real no clone |
| [0010](0010-tres-numeros-que-o-adr-0007-assumiu-sem-medir.md) | Três números que o ADR 0007 assumiu sem medir | A primeira tela de SDK real, um relato de engasgo no gesto ou um aparelho API 34+ disponível |
| [0011](0011-o-mecanismo-de-navegacao-no-android-ficou-em-aberto.md) | O mecanismo de navegação no Android ficou em aberto | O RFC da biblioteca de navegação |
| [0012](0012-deeplink-e-push-nao-tem-caminho-de-entrada.md) | Deeplink e push não têm caminho de entrada | O primeiro deeplink ou push real no clone |
