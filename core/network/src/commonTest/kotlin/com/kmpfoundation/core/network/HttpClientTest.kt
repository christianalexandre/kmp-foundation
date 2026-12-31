package com.kmpfoundation.core.network

import com.kmpfoundation.core.common.result.AppError
import com.kmpfoundation.core.common.result.Outcome
import com.kmpfoundation.core.network.di.NetworkModule
import io.ktor.client.call.body
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

@Serializable
private data class Payload(val id: Int, val name: String?)

class HttpClientTest {

    @Test
    fun readsTheJsonBody() = runTest {
        assertEquals(Outcome.Success(Payload(7, "sete")), request("""{"id":7,"name":"sete"}"""))
    }

    @Test
    fun aNewOrMissingFieldDoesNotBreakTheInstalledApp() = runTest {
        assertEquals(Outcome.Success(Payload(7, null)), request("""{"id":7,"extra":true}"""))
    }

    @Test
    fun acceptsJsonServedAsPlainText() = runTest {
        assertEquals(
            Outcome.Success(Payload(7, "sete")),
            request("""{"id":7,"name":"sete"}""", contentType = ContentType.Text.Plain),
        )
    }

    /** O corpo é um JSON válido de propósito: sem o `expectSuccess`, viraria sucesso. */
    @Test
    fun errorStatusNeverBecomesSuccess() = runTest {
        val body = """{"id":7,"name":"sete"}"""

        assertEquals(Outcome.Failure(AppError.NotFound), request(body, HttpStatusCode.NotFound))
        assertEquals(Outcome.Failure(AppError.Unauthorized), request(body, HttpStatusCode.Unauthorized))
        assertEquals(Outcome.Failure(AppError.Unauthorized), request(body, HttpStatusCode.Forbidden))
        assertEquals(Outcome.Failure(AppError.Connectivity), request(body, HttpStatusCode.BadGateway))
        assertUnexpected(request(body, HttpStatusCode.BadRequest))
    }

    @Test
    fun aBrokenBodyIsNotAConnectionProblem() = runTest {
        assertUnexpected(request("não é json"))
    }

    @Test
    fun noNetworkOffersARetry() = runTest {
        val outcome = apiCall<Unit> { throw IOException("sem rede") }

        assertEquals(Outcome.Failure(AppError.Connectivity), outcome)
    }

    @Test
    fun leavingTheScreenIsNotAnError() = runTest {
        assertFailsWith<CancellationException> {
            apiCall<Unit> { throw CancellationException("saiu da tela") }
        }
    }

    @Test
    fun thePlatformEngineAcceptsTheConfiguration() {
        NetworkModule().httpClient().close()
    }

    private suspend fun request(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
        contentType: ContentType = ContentType.Application.Json,
    ): Outcome<Payload> {
        val engine = MockEngine {
            respond(body, status, headersOf(HttpHeaders.ContentType, contentType.toString()))
        }
        return apiCall { createHttpClient(engine).get("https://example.test/").body<Payload>() }
    }

    private fun assertUnexpected(outcome: Outcome<Payload>) {
        assertIs<AppError.Unexpected>(assertIs<Outcome.Failure>(outcome).error)
    }
}
