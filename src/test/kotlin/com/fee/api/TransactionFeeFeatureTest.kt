package com.fee.api

import com.fee.model.FeeCalculationResult
import com.fee.model.TransactionRequest
import dev.restate.client.Client
import io.kotest.core.spec.style.FeatureSpec
import io.kotest.matchers.shouldBe
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.routing.*
import io.ktor.server.testing.*
import kotlinx.serialization.json.Json

class TransactionFeeFeatureTest : FeatureSpec({

    feature("Transaction fee calculation") {

        scenario("Submitting a settled transaction returns the standard fee response") {
            val json = Json { ignoreUnknownKeys = true }
            val expectedRequest = TransactionRequest(
                transactionId = "txn_001",
                amount = 1000,
                asset = "USD",
                assetType = "FIAT",
                type = "Mobile Top Up",
                state = "SETTLED - PENDING FEE",
                createdAt = "2023-08-30 15:42:17.610059"
            )
            val expectedResponse = FeeCalculationResult(
                transactionId = "txn_001",
                amount = 1000,
                asset = "USD",
                type = "Mobile Top Up",
                fee = 1.5,
                rate = 0.0015,
                description = "Standard fee rate of 0.15%",
                createdAt = "2023-08-30 15:42:17.610059"
            )
            val requestBody = """
                {
                  "transaction_id": "txn_001",
                  "amount": 1000,
                  "asset": "USD",
                  "asset_type": "FIAT",
                  "type": "Mobile Top Up",
                  "state": "SETTLED - PENDING FEE",
                  "created_at": "2023-08-30 15:42:17.610059"
                }
            """.trimIndent()

            testApplication {
                application {
                    install(ContentNegotiation) {
                        json(json)
                    }
                    routing {
                        transactionRoutes(
                            restateClient = Client.connect("http://localhost:1111"),
                            runWorkflow = { request ->
                                request shouldBe expectedRequest
                                expectedResponse
                            }
                        )
                    }
                }

                val response = client.post("/transaction/fee") {
                    contentType(ContentType.Application.Json)
                    setBody(requestBody)
                }

                response.status shouldBe HttpStatusCode.OK
                val actualResponse = json.decodeFromString(
                    FeeCalculationResult.serializer(),
                    response.bodyAsText()
                )
                actualResponse shouldBe expectedResponse
            }
        }
    }
})
