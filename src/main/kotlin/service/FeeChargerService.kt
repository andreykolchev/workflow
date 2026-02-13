package com.fee.service

import com.fee.model.FeeCalculationResult
import dev.restate.sdk.annotation.Handler
import dev.restate.sdk.annotation.Service
import dev.restate.sdk.kotlin.Context

@Service
class FeeChargerService {

    @Handler
    fun charge(ctx: Context, result: FeeCalculationResult): Boolean {
        // Simulate payment call
        println("Charging ${result.fee} for ${result.transactionId}")
        return true
    }
}