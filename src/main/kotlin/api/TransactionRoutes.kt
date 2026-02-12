package com.fee.api

import com.fee.model.FeeCalculationResult
import com.fee.model.TransactionRequest
import com.fee.workflow.FeesWorkflowClient
import dev.restate.client.Client
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*


fun Route.transactionRoutes(
    restateClient: Client,
    runWorkflow: suspend (TransactionRequest) -> FeeCalculationResult = { request ->
        FeesWorkflowClient
            .fromClient(restateClient, request.transactionId)
            .submit(request).attach()
            .response()
    }
) {

    post("/transaction/fee") {

        val request = call.receive<TransactionRequest>()

        val response: FeeCalculationResult = runWorkflow(request)

        call.respond(response)
    }
}
