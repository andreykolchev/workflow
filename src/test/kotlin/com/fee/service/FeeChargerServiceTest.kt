package com.fee.service

import com.fee.model.FeeCalculationResult
import org.junit.jupiter.api.Test
import kotlin.test.assertTrue

class FeeChargerServiceTest {
    @Test
    fun `charge prints fee and transaction id`() {
        val service = FeeChargerService()
        val result = FeeCalculationResult(
            transactionId = "txn_001",
            amount = 1000,
            asset = "USD",
            type = "Mobile Top Up",
            fee = 1.5,
            rate = 0.0015,
            description = "Standard fee rate of 0.15%",
            createdAt = "2023-08-30 15:42:17.610059"
        )

        val res = service.charge(result)

        assertTrue { res }
    }
}
