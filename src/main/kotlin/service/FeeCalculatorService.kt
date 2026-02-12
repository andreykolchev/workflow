package com.fee.service

import com.fee.model.FeeCalculationResult
import com.fee.model.TransactionRequest

class FeeCalculatorService {

    fun calculate(request: TransactionRequest): FeeCalculationResult {

        val rate = 0.0015
        val fee = request.amount * rate

        return FeeCalculationResult(
            transactionId = request.transactionId,
            amount = request.amount,
            asset = request.asset,
            type = request.type,
            fee = fee,
            rate = rate,
            description = "Standard fee rate of 0.15%",
            createdAt = request.createdAt
        )
    }
}