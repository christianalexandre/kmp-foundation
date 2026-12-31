# ADR — por que se decidiu assim

Registro **imutável** depois de `Approved`: para mudar, escreva outro e marque o antigo como
`Deprecated`. Por isso caminhos e nomes citados num ADR são os da época dele; os de hoje estão
no [SDD](../sdd/README.md). `Draft` é decisão esperando resposta.

Nasce de [`_template.md`](_template.md), como `NNNN-titulo-curto.md`. O número nunca se reaproveita.

## Índice

| ADR | Decisão |
| --- | --- |
| [`0001-injecao-de-dependencia-manual.md`](0001-injecao-de-dependencia-manual.md) | Injeção de dependência manual, com grafo por feature. **Substituído pelo 0009** |
| [`0002-tratamento-de-erro.md`](0002-tratamento-de-erro.md) | Tratamento de erro com resultado tipado |
| [`0003-tempo-de-vida-do-composition-root.md`](0003-tempo-de-vida-do-composition-root.md) | O composition root vive no ciclo da aplicação, não no da tela |
| [`0004-cancelamento-por-chamada-na-fronteira-nativa.md`](0004-cancelamento-por-chamada-na-fronteira-nativa.md) | Cancelamento por chamada na fronteira nativa |
| [`0005-mvvm-enxuto-sem-camada-de-use-case.md`](0005-mvvm-enxuto-sem-camada-de-use-case.md) | MVVM enxuto — o ViewModel fala com o repositório, sem camada de use case |
| [`0006-callhandle-e-escopo-do-padrao-de-engine.md`](0006-callhandle-e-escopo-do-padrao-de-engine.md) | CallHandle e o escopo real do padrão de engine nativa |
| [`0007-container-nativo-dono-da-pilha.md`](0007-container-nativo-dono-da-pilha.md) | O container nativo é dono da pilha, com uma raiz Compose por destino. **Substituído pelo 0010** |
| [`0008-modulos-gradle-por-feature-e-core.md`](0008-modulos-gradle-por-feature-e-core.md) | Um módulo Gradle por feature e por assunto de core |
| [`0009-koin-com-plugin-de-compilador.md`](0009-koin-com-plugin-de-compilador.md) | Injeção de dependência com Koin e plugin de compilador |
| [`0010-compose-dono-da-pilha.md`](0010-compose-dono-da-pilha.md) | O Compose é dono da pilha, com navigation-compose |
| [`0011-cobertura-exclui-composable-nao-pasta.md`](0011-cobertura-exclui-composable-nao-pasta.md) | A cobertura exclui a função @Composable, não a pasta ui/ |
| [`0012-rede-com-ktor.md`](0012-rede-com-ktor.md) | Rede com Ktor, num módulo só |
