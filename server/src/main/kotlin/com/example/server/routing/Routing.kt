package com.example.server.routing

import com.example.server.data.repository.InMemoryPrizeRepository
import com.example.server.data.repository.InMemoryUserRepository
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting(
    userRepository: InMemoryUserRepository,
    prizeRepository: InMemoryPrizeRepository
) {
    routing {
        get("/") {
            call.respondText("Nobel Prize API Server - Ktor")
        }

        get("/health") {
            call.respondText("OK")
        }

        authRoutes(userRepository)
        prizeRoutes(prizeRepository)
        nobelClientRoutes(userRepository, prizeRepository)
    }
}
