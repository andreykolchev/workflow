package com.fee.service

import com.fee.model.FeeCalculationResult

class FeeChargerService {

    fun charge(result: FeeCalculationResult): Boolean {
        // Simulate payment call
        println("Charging ${result.fee} for ${result.transactionId}")
        return true
    }
}