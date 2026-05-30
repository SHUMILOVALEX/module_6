plugins {
    kotlin("jvm")
    id("io.ktor.plugin") version "3.0.0"
    kotlin("plugin.serialization")
}

group = "com.example"
version = "1.0.0"

application {
    mainClass.set("com.example.server.ApplicationKt")
}

dependencies {
    // Ktor Server
    implementation("io.ktor:ktor-server-core-jvm:3.0.0")
    implementation("io.ktor:ktor-server-netty-jvm:3.0.0")
    implementation("io.ktor:ktor-server-content-negotiation-jvm:3.0.0")
    implementation("io.ktor:ktor-serialization-kotlinx-json-jvm:3.0.0")
    implementation("io.ktor:ktor-server-auth-jwt-jvm:3.0.0")
    implementation("io.ktor:ktor-server-call-logging-jvm:3.0.0")
    implementation("io.ktor:ktor-server-status-pages-jvm:3.0.0")
    implementation("io.ktor:ktor-server-cors-jvm:3.0.0")
    
    // JWT
    implementation("com.auth0:java-jwt:4.4.0")
    
    // Logback
    implementation("ch.qos.logback:logback-classic:1.5.6")
    
    // Testing
    testImplementation("io.ktor:ktor-server-test-host-jvm:3.0.0")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit:2.0.21")
}

kotlin {
    jvmToolchain(17)
}
