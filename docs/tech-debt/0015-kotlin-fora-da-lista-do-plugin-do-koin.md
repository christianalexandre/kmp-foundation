---
id: DEBT-0015
title: O Kotlin 2.3.21 não está na lista do plugin do Koin
status: Open
author: Christian Alexandre
date: 2026-12-31
trigger: A próxima subida de Kotlin ou do plugin do Koin
---

# DEBT 0015 — O Kotlin 2.3.21 não está na lista do plugin do Koin

- **O quê:** o plugin 1.2.4 lista 2.3.20, 2.4.0, 2.4.10 e 2.4.20. Com o 2.3.21 ele avisa e usa o
  adaptador do 2.3.20.
- **Por quê adiado:** funciona: compila nos dois alvos, reprova grafo quebrado e passa na build de
  release do Android. Trocar o Kotlin arrasta Compose, Detekt e Kover, e merece PR próprio.
- **Gatilho:** a próxima subida de Kotlin ou do plugin do Koin. Escolher uma versão da lista.
