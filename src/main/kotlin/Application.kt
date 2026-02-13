package com.fee

import com.fee.api.feesRoutes
import com.fee.api.transactionRoutes
import com.fee.config.MongoConfig
import com.fee.repository.FeeRepository
import com.fee.service.FeeCalculatorService
import com.fee.service.FeeChargerService
import com.fee.service.FeePersistenceService
import com.fee.workflow.FeesWorkflow
import dev.restate.client.Client
import dev.restate.sdk.http.vertx.RestateHttpServer
import dev.restate.sdk.kotlin.endpoint.endpoint
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json


fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {

    //json content negotiation
    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = true
        })
    }

    //mongo
    val feeRepository = FeeRepository(MongoConfig.feesCollection)

    //service configuration
    val feeCalculatorService = FeeCalculatorService()
    val feeChargerService = FeeChargerService()
    val feePersistenceService = FeePersistenceService(feeRepository)

    //restate client
    val restateClient: Client = Client.connect("http://localhost:8080")
    //http://host.docker.internal:9080 service endpoint binding
    RestateHttpServer.listen(endpoint {
        bind(FeesWorkflow(feeCalculatorService, feePersistenceService))
        bind(FeeChargerService())
    })

    //api
    routing {
        transactionRoutes(restateClient)
        feesRoutes(feeRepository)
    }

    monitor.subscribe(ApplicationStopped) {
        MongoConfig.client.close()
    }
}
