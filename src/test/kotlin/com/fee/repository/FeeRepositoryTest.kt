package com.fee.repository

import com.mongodb.MongoClientSettings
import com.mongodb.client.MongoClients
import com.mongodb.client.MongoCollection
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.bson.codecs.configuration.CodecRegistries
import org.bson.codecs.pojo.PojoCodecProvider
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.testcontainers.containers.MongoDBContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@Testcontainers
class FeeRepositoryTest {

    companion object {
        @Container
        val mongoContainer: MongoDBContainer = MongoDBContainer("mongo:7")
            .withExposedPorts(27017)
    }

    private lateinit var repository: FeeRepository
    private lateinit var collection: MongoCollection<FeeDocument>

    @BeforeEach
    fun setup() {
        val pojoCodecRegistry = CodecRegistries.fromRegistries(
            MongoClientSettings.getDefaultCodecRegistry(),
            CodecRegistries.fromProviders(PojoCodecProvider.builder().automatic(true).build())
        )

        val mongoClient = MongoClients.create(mongoContainer.replicaSetUrl)
        val database = mongoClient.getDatabase("test")

        collection = database
            .getCollection("fees", FeeDocument::class.java)
            .withCodecRegistry(pojoCodecRegistry)

        repository = FeeRepository(collection)
    }

    @AfterEach
    fun tearDown() {
        collection.drop()
    }

    @Test
    fun `should save and find fee document by id`() {
        // Given
        val feeDocument = FeeDocument(
            transactionId = "tx-123",
            amount = 1000L,
            asset = "BTC",
            type = "WITHDRAWAL",
            fee = 5.0,
            rate = 0.005,
            description = "Withdrawal fee",
            createdAt = "2026-02-12T10:00:00Z"
        )

        // When
        val saveResult = repository.save(feeDocument)
        val foundDocument = repository.findById("tx-123")

        // Then
        saveResult.wasAcknowledged() shouldBe true
        foundDocument.shouldNotBeNull()
        foundDocument.transactionId shouldBe "tx-123"
        foundDocument.amount shouldBe 1000L
        foundDocument.asset shouldBe "BTC"
        foundDocument.type shouldBe "WITHDRAWAL"
        foundDocument.fee shouldBe 5.0
        foundDocument.rate shouldBe 0.005
        foundDocument.description shouldBe "Withdrawal fee"
    }

    @Test
    fun `should return null when document not found`() {
        // When
        val result = repository.findById("non-existent-id")

        // Then
        result.shouldBeNull()
    }
}