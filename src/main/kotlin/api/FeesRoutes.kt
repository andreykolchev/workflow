package com.fee.api

import com.fee.repository.FeeRepository
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*


fun Route.feesRoutes(feeRepository: FeeRepository) {

    route("/fees") {

        get("/{transactionId}") {
            val transactionId = call.parameters["transactionId"]
                ?: return@get call.respond(HttpStatusCode.BadRequest)
            val fee = feeRepository.findById(transactionId)
                ?: return@get call.respond(HttpStatusCode.NotFound)
            call.respond(fee)
        }
    }
}
