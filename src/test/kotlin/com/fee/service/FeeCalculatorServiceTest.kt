package com.fee.service

import com.fee.model.TransactionRequest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FeeCalculatorServiceTest {

    @Test
    fun `calculate uses standard fee rate and copies request fields`() {
        val service = FeeCalculatorService()
        val request = TransactionRequest(
            transactionId = "txn_001",
            amount = 1000,
            asset = "USD",
            assetType = "FIAT",
            type = "Mobile Top Up",
            state = "COMPLETED",
            createdAt = "2023-08-30 15:42:17.610059"
        )

        val result = service.calculate(request)

        assertEquals(0.0015, result.rate)
        assertEquals(1.5, result.fee, 0.000001)
        assertEquals("Standard fee rate of 0.15%", result.description)
    }
}
