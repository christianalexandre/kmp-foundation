---
id: DEBT-0004
title: Detekt em versão alpha
status: Open
author: Christian Alexandre
date: 2026-08-11
trigger: A versão 2.0.0 estável do Detekt sair
---

# DEBT 0004 — Detekt em versão alpha

- **O quê:** usamos Detekt **2.0.0-alpha.6** (groupId novo `dev.detekt`).
- **Por quê assim, e não na "estável":** a estável (1.23.8) é oficialmente
  construída e testada contra **Gradle 8.12.1 e Kotlin 2.0.21**, enquanto o
  alpha da linha 2 é construído contra **Kotlin 2.3, Gradle 9.3 e AGP 9** — ou
  seja, exatamente esta stack. Entre um estável desalinhado e um alpha alinhado,
  escolhemos o alinhado: o gate de lint precisa entender a linguagem que analisa.
  O breaking change principal da linha 2 (a troca da API K1 pela Analysis API do
  K2) atinge quem escreve regras customizadas — nós só consumimos as embutidas.
  Isso também removeu a última chamada deprecada que bloqueava o Gradle 10
  (`ReportingExtension.file`, que vinha do plugin 1.23.8).
- **Risco aceito:** sendo alpha, pode regredir entre releases. O gate é rígido
  (`failOnSeverity = Info`), então uma regressão aparece como build vermelho, não
  como código ruim aprovado.
- **Gatilho:** trocar para a 2.0.0 estável quando sair; até lá, subir de alpha
  com o `check` como rede.
