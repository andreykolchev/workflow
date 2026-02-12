plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ktor)
    alias(libs.plugins.kotlin.plugin.serialization)
    id("com.google.devtools.ksp") version "2.3.0"
}

group = "com.fee"
version = "0.0.1"
val restateVersion = "2.6.0"

application {
    mainClass = "io.ktor.server.netty.EngineMain"
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    //SERVER
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.server.config.yaml)
    //LOGBACK
    implementation(libs.logback.classic)
    //TEST
    testImplementation(libs.ktor.server.test.host)
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.kotest.runner.junit5)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.mockk)
    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.junit.jupiter)
    testImplementation(libs.mockito.kotlin)
    testImplementation(libs.testcontainers)
    testImplementation(libs.testcontainers.junit.jupiter)
    testImplementation(libs.testcontainers.mongodb)
    //MONGO
    implementation(libs.mongodb.driver.sync)
    //RESTATE
    // Annotation processor
    ksp("dev.restate:sdk-api-kotlin-gen:$restateVersion")
    // Restate SDK
    implementation("dev.restate:sdk-kotlin-http:$restateVersion")
    // Restate testing
    testImplementation("dev.restate:sdk-testing:$restateVersion")
}

tasks.test {
    useJUnitPlatform()
}
