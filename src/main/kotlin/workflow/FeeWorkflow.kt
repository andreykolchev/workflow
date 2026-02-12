package com.fee.workflow

import com.fee.model.FeeCalculationResult
import com.fee.model.TransactionRequest
import com.fee.service.FeeCalculatorService
import com.fee.service.FeeChargerService
import com.fee.service.FeePersistenceService
import dev.restate.sdk.annotation.Workflow
import dev.restate.sdk.kotlin.WorkflowContext
import dev.restate.sdk.kotlin.runAsync
import dev.restate.sdk.kotlin.runBlock

@Workflow
class FeesWorkflow(
    private val feeCalculatorService: FeeCalculatorService,
    private val feeChargerService: FeeChargerService,
    private val feePersistenceService: FeePersistenceService
) {

    @Workflow
    suspend fun run(ctx: WorkflowContext, request: TransactionRequest): FeeCalculationResult {

        //  Step 1 — Calculate fee (durable)
        val result: FeeCalculationResult = ctx.runBlock("calculate-fee") { feeCalculatorService.calculate(request) }

        // Step 2 — Charge fee
        ctx.runBlock("charge-fee") { feeChargerService.charge(result) }

        // Step 3 — Persist to Mongo (durable)
        ctx.runBlock("persist-fee") { feePersistenceService.persist(result) }

        return result
    }
}