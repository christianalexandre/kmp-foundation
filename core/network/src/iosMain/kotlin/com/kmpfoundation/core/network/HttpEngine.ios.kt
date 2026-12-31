package com.kmpfoundation.core.network

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin

/** Sem `waitsForConnectivity`: com ele, a falta de rede levou 30 s para virar erro (ADR 0012). */
internal actual fun platformHttpEngine(): HttpClientEngine = Darwin.create()
