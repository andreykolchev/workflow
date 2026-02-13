package com.fee.workflow

import com.fee.model.FeeCalculationResult
import com.fee.model.TransactionRequest
import com.fee.service.FeeCalculatorService
import com.fee.service.FeePersistenceService
import dev.restate.common.Request
import dev.restate.common.Target
import dev.restate.sdk.annotation.Workflow
import dev.restate.sdk.kotlin.WorkflowContext
import dev.restate.sdk.kotlin.runBlock
import dev.restate.serde.TypeTag

@Workflow
class FeesWorkflow(
    private val feeCalculatorService: FeeCalculatorService,
    private val feePersistenceService: FeePersistenceService
) {

    @Workflow
    suspend fun run(ctx: WorkflowContext, request: TransactionRequest): FeeCalculationResult {

        //  Step 1 — Calculate fee (durable)
        val result: FeeCalculationResult = ctx.runBlock("calculate-fee") { feeCalculatorService.calculate(request) }

        // Step 2 — Charge fee  (Generic service call)
        ctx.call(
            Request.of(
                Target.service("FeeChargerService", "charge"),
                TypeTag.of(FeeCalculationResult::class.java),
                TypeTag.of(Boolean::class.java),
                result
            )
        ).await()

        // Step 3 — Persist to Mongo (durable)
        ctx.runBlock("persist-fee") { feePersistenceService.persist(result) }

        return result
    }
}