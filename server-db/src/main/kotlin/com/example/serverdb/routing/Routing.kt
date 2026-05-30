package com.example.serverdb.routing

import com.example.serverdb.domain.model.*
import com.example.serverdb.domain.repository.PrizeRepository
import com.example.serverdb.domain.repository.UserRepository
import com.example.serverdb.security.JwtConfig
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting(
    userRepository: UserRepository,
    prizeRepository: PrizeRepository
) {
    routing {
        get("/") {
            call.respondText("Nobel Prize API Server with PostgreSQL - Ktor")
        }
        
        get("/health") {
            call.respondText("OK")
        }
        
        // Auth routes (public)
        route("/login") {
            post {
                val request = call.receive<LoginRequest>()
                
                val isValid = userRepository.validatePassword(request.username, request.password)
                if (!isValid) {
                    call.respond(
                        HttpStatusCode.Unauthorized,
                        ErrorResponse("Invalid username or password", 401)
                    )
                    return@post
                }
                
                val user = userRepository.findByUsername(request.username)!!
                val token = JwtConfig.generateToken(user.id, user.username, user.role)
                
                call.respond(
                    HttpStatusCode.OK,
                    LoginResponse(
                        token = token,
                        expiresIn = 30 * 60 * 1000L,
                        user = user
                    )
                )
            }
        }
        
        // Public prizes endpoint
        route("/prizes") {
            get {
                val prizes = prizeRepository.getAllPrizes()
                call.respond(HttpStatusCode.OK, prizes)
            }
            
            get("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid prize ID", 400))
                    return@get
                }
                
                val prize = prizeRepository.getPrizeById(id)
                if (prize == null) {
                    call.respond(HttpStatusCode.NotFound, ErrorResponse("Prize not found", 404))
                    return@get
                }
                
                call.respond(HttpStatusCode.OK, prize)
            }
        }
        
        // Protected routes
        authenticate("auth-jwt") {
            route("/users/me") {
                get {
                    val principal = call.principal<JWTPrincipal>()
                    val userId = principal?.payload?.getClaim("userId")?.asInt()
                    
                    if (userId == null) {
                        call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Invalid token", 401))
                        return@get
                    }
                    
                    val user = userRepository.findById(userId)
                    if (user == null) {
                        call.respond(HttpStatusCode.NotFound, ErrorResponse("User not found", 404))
                        return@get
                    }
                    
                    call.respond(HttpStatusCode.OK, user)
                }
                
                // User's favorite prizes
                route("/prizes") {
                    get {
                        val principal = call.principal<JWTPrincipal>()
                        val userId = principal?.payload?.getClaim("userId")?.asInt()!!
                        
                        val prizes = prizeRepository.getUserFavoritePrizes(userId)
                        call.respond(HttpStatusCode.OK, prizes)
                    }
                    
                    post("/{prizeId}") {
                        val principal = call.principal<JWTPrincipal>()
                        val userId = principal?.payload?.getClaim("userId")?.asInt()!!
                        val prizeId = call.parameters["prizeId"]?.toIntOrNull()
                        
                        if (prizeId == null) {
                            call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid prize ID", 400))
                            return@post
                        }
                        
                        val prize = prizeRepository.getPrizeById(prizeId)
                        if (prize == null) {
                            call.respond(HttpStatusCode.NotFound, ErrorResponse("Prize not found", 404))
                            return@post
                        }
                        
                        val added = prizeRepository.addUserFavoritePrize(userId, prizeId)
                        if (added) {
                            call.respond(HttpStatusCode.Created, MessageResponse("Prize added to favorites"))
                        } else {
                            call.respond(HttpStatusCode.Conflict, ErrorResponse("Prize already in favorites", 409))
                        }
                    }
                    
                    delete("/{prizeId}") {
                        val principal = call.principal<JWTPrincipal>()
                        val userId = principal?.payload?.getClaim("userId")?.asInt()!!
                        val prizeId = call.parameters["prizeId"]?.toIntOrNull()
                        
                        if (prizeId == null) {
                            call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid prize ID", 400))
                            return@delete
                        }
                        
                        val removed = prizeRepository.removeUserFavoritePrize(userId, prizeId)
                        if (removed) {
                            call.respond(HttpStatusCode.OK, MessageResponse("Prize removed from favorites"))
                        } else {
                            call.respond(HttpStatusCode.NotFound, ErrorResponse("Prize not in favorites", 404))
                        }
                    }
                }
            }
        }
    }
}
