package com.fee.config

import com.fee.repository.FeeDocument
import com.mongodb.MongoClientSettings
import com.mongodb.client.MongoClients
import org.bson.codecs.configuration.CodecRegistries
import org.bson.codecs.pojo.PojoCodecProvider

object MongoConfig {

    private val connectionString = System.getenv("MONGO_URI")
        ?: "mongodb://mongo_user:mongo_pass@localhost:27017/?authSource=admin"

    val client = MongoClients.create(connectionString)!!

    // Configure POJO codec registry for MongoDB
    private val pojoCodecRegistry = CodecRegistries.fromRegistries(
        MongoClientSettings.getDefaultCodecRegistry(),
        CodecRegistries.fromProviders(PojoCodecProvider.builder().automatic(true).build())
    )

    val feesCollection = client
        .getDatabase("feesdb")
        .getCollection("fees", FeeDocument::class.java)
        .withCodecRegistry(pojoCodecRegistry)!!

}