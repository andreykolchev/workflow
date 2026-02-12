package com.fee.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FeeCalculationResult(
    @SerialName("transaction_id")
    val transactionId: String,
    val amount: Long,
    val asset: String,
    val type: String,
    val fee: Double,
    val rate: Double,
    val description: String,
    val createdAt: String,

)