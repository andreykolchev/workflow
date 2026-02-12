package com.fee.service

import com.fee.model.FeeCalculationResult
import com.fee.repository.FeeDocument
import com.fee.repository.FeeRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class FeePersistenceServiceTest {
    @Test
    fun `persist saves a FeeDocument converted from result`() {
        val repo = mock<FeeRepository>()
        val service = FeePersistenceService(repo)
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
        val docCaptor = argumentCaptor<FeeDocument>()

        service.persist(result)

        verify(repo).save(docCaptor.capture())
        assertEquals(FeeDocument.from(result), docCaptor.firstValue)
    }
}
