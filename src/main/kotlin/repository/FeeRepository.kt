package com.fee.repository

import com.mongodb.client.MongoCollection
import com.mongodb.client.model.Filters
import com.mongodb.client.model.ReplaceOptions
import com.mongodb.client.result.UpdateResult

class FeeRepository(
    private val collection: MongoCollection<FeeDocument>
) {
    fun save(doc: FeeDocument): UpdateResult =
        collection.replaceOne(
            Filters.eq("_id", doc.transactionId),
            doc,
            ReplaceOptions().upsert(true)
        )

    fun findById(transactionId: String): FeeDocument? =
        collection.find(
            Filters.eq("_id", transactionId)
        ).firstOrNull()
}