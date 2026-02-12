package com.fee.api

import com.fee.repository.FeeDocument
import com.fee.repository.FeeRepository
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.routing.*
import io.ktor.server.testing.*
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class FeesRoutesTest {
    @Test
    fun `get fee by id returns document`() {
        val repo = mock<FeeRepository>()
        val expected = FeeDocument(
            transactionId = "txn_001",
            amount = 1000,
            asset = "USD",
            type = "Mobile Top Up",
            fee = 1.5,
            rate = 0.0015,
            description = "Standard fee rate of 0.15%",
            createdAt = "2023-08-30 15:42:17.610059"
        )
        val json = Json { ignoreUnknownKeys = true }

        whenever(repo.findById("txn_001")).thenReturn(expected)

        testApplication {
            application {
                install(ContentNegotiation) {
                    json(json)
                }
                routing {
                    feesRoutes(repo)
                }
            }

            val response = client.get("/fees/txn_001")

            assertEquals(HttpStatusCode.OK, response.status)
            val body = json.decodeFromString(FeeDocument.serializer(), response.bodyAsText())
            assertEquals(expected, body)
        }

        verify(repo).findById("txn_001")
    }

    @Test
    fun `get fee by id returns 404 when missing`() {
        val repo = mock<FeeRepository>()

        whenever(repo.findById("missing")).thenReturn(null)

        testApplication {
            application {
                routing {
                    feesRoutes(repo)
                }
            }

            val response = client.get("/fees/missing")

            assertEquals(HttpStatusCode.NotFound, response.status)
        }

        verify(repo).findById("missing")
    }
}
