package com.example.server

import com.example.server.data.repository.InMemoryPrizeRepository
import com.example.server.data.repository.InMemoryUserRepository
import com.example.server.plugins.*
import com.example.server.routing.configureRouting
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    val userRepository = InMemoryUserRepository()
    val prizeRepository = InMemoryPrizeRepository()
    
    configureCallLogging()
    configureContentNegotiation()
    configureCORS()
    configureStatusPages()
    configureAuthentication()
    configureRouting(userRepository, prizeRepository)
}
