package com.fee.workflow

import com.fee.model.FeeCalculationResult
import com.fee.model.TransactionRequest
import com.fee.service.FeeCalculatorService
import com.fee.service.FeeChargerService
import com.fee.service.FeePersistenceService
import dev.restate.client.Client
import dev.restate.sdk.testing.BindService
import dev.restate.sdk.testing.RestateClient
import dev.restate.sdk.testing.RestateTest
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

@RestateTest
class FeesWorkflowTest {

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

    val feeCalculatorService = mockk<FeeCalculatorService>()
    val feeChargerService = mockk<FeeChargerService>()
    val feePersistenceService = mockk<FeePersistenceService>()

    @BeforeAll
    fun setup() {
        every { feeCalculatorService.calculate(expectedRequest) } returns expectedResponse
        every { feeChargerService.charge(expectedResponse) } returns true
        justRun { feePersistenceService.persist(expectedResponse) }
    }

    @BindService
    val workflow = FeesWorkflow(feeCalculatorService, feeChargerService, feePersistenceService)


    @Test
    fun testFeesWorkflow(@RestateClient restateClient: Client): Unit = runTest {
        val response = FeesWorkflowClient
            .fromClient(restateClient, expectedRequest.transactionId)
            .submit(expectedRequest).attach()
            .response()

        // Send a request to service and assert the response
        assertEquals(response, expectedResponse)
    }

}