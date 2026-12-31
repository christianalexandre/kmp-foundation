---
id: ADR-0012
title: Rede com Ktor, num módulo só
status: Approved
author: Christian Alexandre
date: 2026-12-31
---

# ADR 0012 — Rede com Ktor, num módulo só

## Contexto

Todo clone vai falar com um servidor, e o cliente HTTP tem padrões que falham em silêncio. Sem uma
configuração única, cada feature descobre os mesmos problemas:

- O Ktor não trata 404 como erro: tenta ler o corpo como se fosse a resposta.
- Campo novo no servidor derruba a leitura do JSON no app já instalado.
- Exceção de rede chega ao ViewModel, contra o ADR 0002.

Medido no simulador iOS, com o `waitsForConnectivity` do `NSURLSession`:

| Situação | Ligado | Desligado |
| --- | --- | --- |
| Host que não existe | 30 s até o erro | 10 ms |
| Conexão recusada | 30 s até o erro | 3 ms |

## Decisão

- `core:network`, com Ktor 3.5: OkHttp no Android, Darwin no iOS. A 3.6 exige `compileSdk` 37, e o
  template usa 36.
- Um `HttpClient` por app, entregue pelo `NetworkModule`. O repositório da feature o recebe no
  construtor.
- Toda chamada em `data/` passa pelo `apiCall { }`, que devolve `Outcome`. O erro é classificado
  pelo **tipo** da exceção, nunca pelo texto da mensagem.
- `waitsForConnectivity` fica desligado: falta de rede vira erro na hora, igual ao Android, e a tela
  oferece "tentar de novo".
- **Exceção ao guidelines 03, item 7:** este módulo nasce sem consumidor. O item existe para evitar
  gaveta; aqui há uma configuração certa, e ela é difícil de descobrir.

## Consequências

**A favor:** a primeira chamada de uma feature já nasce com timeout, erro tipado e teste sem rede,
com o `MockEngine`.

**Contra:** uma troca de Wi-Fi para celular no meio da chamada vira erro, e não espera. Certificado
inválido também aparece como falta de conexão.

**Passa a ser proibido:** criar `HttpClient` fora do `core:network`; exceção do Ktor passar de
`data/`; logar corpo ou cabeçalho de requisição, que carregam credencial e dado do usuário.
