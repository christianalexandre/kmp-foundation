# kmp-foundation — instruções para agentes

Fonte única de contexto para qualquer assistente de código. `CLAUDE.md`, `GEMINI.md` e
`.github/copilot-instructions.md` são symlinks para cá. Edite **este** arquivo.

## O que é este projeto

Template de apps **Kotlin Multiplatform + Compose Multiplatform** (Android e iOS). Não é um app:
é a base que um app real herda ao ser clonado. O valor dele é ser lido e entendido, então código
de exemplo que ninguém alcança é defeito.

O repositório é **público**: nada de nome de cliente, segredo, chave ou código de terceiros.

## A documentação

| Onde | O quê |
| --- | --- |
| [`docs/sdd/`](docs/sdd/README.md) | O que o sistema **é**: arquitetura, módulos, mapa de código. |
| [`docs/guidelines/`](docs/guidelines/README.md) | **Como escrever**: estilo, módulos, telas, testes, commits. |
| [`docs/adr/`](docs/adr/README.md) | Por que uma decisão foi tomada. Imutável. |
| [`docs/rfc/`](docs/rfc/README.md) | O que ainda está em discussão. |
| [`docs/tech-debt/`](docs/tech-debt/README.md) | O que falta, **com gatilho**. |

**Leia o SDD e o guidelines antes de escrever código.** Se descreve como é, é SDD; se manda
fazer, é guidelines.

## Regras que não se quebram

- **Mudou o desenho → `docs/sdd/` muda no mesmo PR.**
- **Não há exceção silenciosa a regra escrita.** Ou é defeito, ou a regra muda no guidelines.
- **Evidência antes de conclusão.** Teste, log ou documentação oficial, nunca memória do modelo.
  Versão de biblioteca vem da fonte oficial.
- **Ficou algo por fazer?** Vira item em `docs/tech-debt/`, com um evento como gatilho.
- **Diga o que você de fato rodou.** `make check` verde não prova que o app abre.

## Decisões

**O agente decide** o que segue o desenho do SDD e as regras do guidelines: onde um arquivo mora,
nome, forma de um estado, teste. Decisão nova de arquitetura vira ADR `Approved`, listada no PR.

**O agente para e pergunta** (ADR `Draft`) só nestes casos:

1. Módulo `core:*` novo, ou dependência que o [guidelines 03](docs/guidelines/03_modulos_e_camadas.md)
   não permite.
2. Biblioteca ou plugin de Gradle novo.
3. Regra do guidelines que muda, sai ou ganha exceção.
4. Segredo, dado pessoal ou permissão de sistema.

## Comentário no código

Comentário diz **o que quebra se mexerem aqui**, em até 4 linhas por bloco, e aponta
(`ADR 0010`, `DEBT-0009`) em vez de repetir. Regra inteira no
[guidelines 06](docs/guidelines/06_comentarios.md).

## Git

Branch `<tipo>/<kebab-slug>`, Conventional Commits em português, tudo por PR. **Nunca** adicionar
`Co-Authored-By`. Regra inteira no [guidelines 08](docs/guidelines/08_commits_e_pr.md).

## Comandos

| O quê | Comando |
| --- | --- |
| Listar alvos | `make help` |
| Todos os gates | `make check` |
| Só a documentação | `make docs-check` |
| Só as dependências entre módulos | `make modules-check` |
| Só o tamanho dos comentários | `make comments-check` |
| Só os testes | `make test` |
| Antes do PR, além do `check` | `make android` e `make ios` |

`make check` e `make ios` exigem macOS com Xcode.

## Idioma

Código em inglês, inclusive nome de teste. Documentação, comentário, commit, PR e texto de tela em
português.
