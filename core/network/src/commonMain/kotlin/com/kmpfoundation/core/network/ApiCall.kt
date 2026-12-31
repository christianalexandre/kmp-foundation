package com.kmpfoundation.core.network

import com.kmpfoundation.core.common.result.AppError
import com.kmpfoundation.core.common.result.Outcome
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException

/**
 * Onde exceção de rede vira [AppError]: toda chamada em `data/` passa por aqui (ADR 0012).
 * Cancelamento é relançado; engolido, sair da tela viraria uma mensagem de erro.
 */
suspend fun <T> apiCall(block: suspend () -> T): Outcome<T> = try {
    Outcome.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (@Suppress("TooGenericExceptionCaught") e: Exception) {
    Outcome.Failure(appErrorOf(e))
}

/** Fechado pelo que a tela oferece (ADR 0002): 5xx e falta de rede pedem "tentar de novo". */
private fun appErrorOf(error: Exception): AppError = when (error) {
    is ClientRequestException -> when (error.response.status) {
        HttpStatusCode.NotFound -> AppError.NotFound
        HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden -> AppError.Unauthorized
        else -> AppError.Unexpected(error)
    }

    is ServerResponseException, is IOException -> AppError.Connectivity

    else -> AppError.Unexpected(error)
}
