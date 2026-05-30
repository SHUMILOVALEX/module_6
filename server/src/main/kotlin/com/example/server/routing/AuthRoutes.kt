package com.example.server.routing

import com.example.server.domain.model.ErrorResponse
import com.example.server.domain.model.LoginRequest
import com.example.server.domain.model.LoginResponse
import com.example.server.domain.model.UserData
import com.example.server.domain.repository.UserRepository
import com.example.server.security.JwtConfig
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.authRoutes(userRepository: UserRepository) {
    route("/auth") {
        post("/login") {
            val request = call.receive<LoginRequest>()
            
            val user = userRepository.findByUsername(request.username)
            
            if (user == null || !userRepository.validatePassword(user, request.password)) {
                call.respond(
                    HttpStatusCode.Unauthorized,
                    ErrorResponse(
                        message = "Invalid username or password",
                        code = 401
                    )
                )
                return@post
            }
            
            val token = JwtConfig.generateToken(user.username, user.role)
            
            call.respond(
                HttpStatusCode.OK,
                LoginResponse(
                    token = token,
                    expiresIn = 30 * 60 * 1000L
                )
            )
        }
    }
}
