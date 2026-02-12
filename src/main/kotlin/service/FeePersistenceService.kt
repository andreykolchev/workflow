package com.fee.service

import com.fee.model.FeeCalculationResult
import com.fee.repository.FeeDocument
import com.fee.repository.FeeRepository

class FeePersistenceService(
    private val repo: FeeRepository
) {

    fun persist(result: FeeCalculationResult) {
        repo.save(FeeDocument.from(result))
    }
}