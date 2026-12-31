# Dívidas técnicas conscientes

Uma dívida por arquivo, `NNNN-titulo-curto.md`, a partir de [`_template.md`](_template.md).
O número é identidade: nunca muda nem se reaproveita, e é como o código a cita
(`DEBT-0004`).

**Dívida consciente é decisão; dívida esquecida é defeito.** O que separa as duas é o
gatilho, o *evento* que obriga a pagar. O `make docs-check` recusa dívida sem gatilho.

**Dívida paga sai da pasta**, no mesmo PR que a paga, junto com as referências a ela. O
texto fica no histórico do git. O que tem dono e prazo é issue, não dívida.

**Próximo número:** o maior já usado, mais um (já pagas: 0002, 0003, 0010, 0011).

## Índice

| # | Dívida | Gatilho |
| --- | --- | --- |
| [0001](0001-gate-de-regressao-visual-para-ui-snapshot-tests.md) | Gate de regressão visual para `ui/` (snapshot tests) | A primeira tela real com layout que valha proteger |
| [0004](0004-detekt-em-versao-alpha.md) | Detekt em versão alpha | A versão 2.0.0 estável do Detekt sair |
| [0005](0005-duas-regras-de-formatacao-desligadas.md) | Duas regras de formatação desligadas | O time preferir o estilo ktlint_official puro |
| [0006](0006-icone-e-tema-do-app-android.md) | Ícone e tema do app Android | A clonagem para o app real |
| [0007](0007-ambientes-de-build-e-segredos-fora-do-binario.md) | Ambientes de build e segredos fora do binário | A primeira chamada de rede real no clone |
| [0008](0008-ci-cd-e-os-gates-que-dependem-dela.md) | CI/CD — e os gates que dependem dela | O segundo contribuidor ativo, ou a primeira violação do gate de cobertura que ninguém notou |
| [0009](0009-as-implementacoes-de-engine-nativa-estao-fora-de-qualquer.md) | As implementações de engine nativa estão fora de qualquer gate | A primeira engine real no clone |
| [0012](0012-deeplink-e-push-nao-tem-caminho-de-entrada.md) | Deeplink e push não têm caminho de entrada | O primeiro deeplink ou push real no clone |
| [0013](0013-testes-de-tela-nao-rodam-na-jvm.md) | Testes de tela não rodam na JVM | O Robolectric ativar no host test do AGP 9, ou a CI passar a rodar o simulador iOS |
| [0014](0014-gesto-de-voltar-nao-julgado-em-aparelho.md) | O gesto de voltar não foi julgado em aparelho | O primeiro uso num iPhone físico, ou um aparelho Android com API 34 ou mais |
| [0015](0015-kotlin-fora-da-lista-do-plugin-do-koin.md) | O Kotlin 2.3.21 não está na lista do plugin do Koin | A próxima subida de Kotlin ou do plugin do Koin |
| [0016](0016-rede-sem-consumidor.md) | A camada de rede ainda não tem consumidor | A primeira chamada de rede real no clone |
