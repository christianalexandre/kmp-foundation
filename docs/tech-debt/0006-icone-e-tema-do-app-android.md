---
id: DEBT-0006
title: Ícone e tema do app Android
status: Open
author: Christian Alexandre
date: 2026-08-11
trigger: A clonagem para o app real
---

# DEBT 0006 — Ícone e tema do app Android

- **O quê:** o `androidApp` não declara `android:icon` (lint emite warning) nem
  tema próprio — usa `Theme.Material.Light.NoActionBar` do sistema.
- **Por quê adiado:** o template não tem identidade visual; o clone terá.
- **Gatilho:** clonagem para o app real.
