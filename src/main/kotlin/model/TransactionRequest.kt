package com.fee.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TransactionRequest(
    @SerialName("transaction_id")
    val transactionId: String,
    val amount: Long,
    val asset: String,
    @SerialName("asset_type")
    val assetType: String,
    val type: String,
    val state: String,
    @SerialName("created_at")
    val createdAt: String
)