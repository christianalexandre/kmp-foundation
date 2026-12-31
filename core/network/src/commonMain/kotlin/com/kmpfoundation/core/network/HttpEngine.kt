package com.kmpfoundation.core.network

import io.ktor.client.engine.HttpClientEngine

/** OkHttp no Android, `NSURLSession` no iOS. */
internal expect fun platformHttpEngine(): HttpClientEngine
