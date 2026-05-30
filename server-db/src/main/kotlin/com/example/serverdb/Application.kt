package com.example.serverdb

import com.example.serverdb.data.database.DatabaseFactory
import com.example.serverdb.data.repository.PrizeRepositoryImpl
import com.example.serverdb.data.repository.UserRepositoryImpl
import com.example.serverdb.plugins.configurePlugins
import com.example.serverdb.routing.configureRouting
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    // Initialize database
    DatabaseFactory.init()
    
    // Create repositories
    val userRepository = UserRepositoryImpl()
    val prizeRepository = PrizeRepositoryImpl()
    
    // Configure plugins
    configurePlugins()
    
    // Configure routing
    configureRouting(userRepository, prizeRepository)
}
