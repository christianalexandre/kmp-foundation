---
id: DEBT-0014
title: O gesto de voltar não foi julgado em aparelho
status: Open
author: Christian Alexandre
date: 2026-12-31
trigger: O primeiro uso num iPhone físico, ou um aparelho Android com API 34 ou mais
---

# DEBT 0014 — O gesto de voltar não foi julgado em aparelho

- **O quê:** o ADR 0010 depende de o gesto de voltar ser interativo e cancelável. Isso foi aprovado
  num projeto irmão, em iPhone físico, mas não neste repositório. No Android faltam aparelho e
  medição.
- **Por quê adiado:** o simulador não serve: com mouse, o gesto de borda não dispara.
- **Gatilho:** o primeiro uso num iPhone físico, ou um aparelho Android com API 34 ou mais.
