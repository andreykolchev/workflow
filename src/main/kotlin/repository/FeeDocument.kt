package com.fee.repository

import com.fee.model.FeeCalculationResult
import kotlinx.serialization.Serializable
import org.bson.codecs.pojo.annotations.BsonId

@Serializable
data class FeeDocument(
    @BsonId
    var transactionId: String = "",
    var amount: Long = 0L,
    var asset: String = "",
    var type: String = "",
    var fee: Double = 0.0,
    var rate: Double = 0.0,
    var description: String = "",
    var createdAt: String = "",
) {
    companion object {
        fun from(result: FeeCalculationResult) =
            FeeDocument(
                transactionId = result.transactionId,
                amount = result.amount,
                asset = result.asset,
                type = result.type,
                fee = result.fee,
                rate = result.rate,
                description = result.description,
                createdAt = result.createdAt
            )
    }
}