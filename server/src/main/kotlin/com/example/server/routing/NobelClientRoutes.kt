package com.example.server.routing

import com.example.server.data.repository.InMemoryPrizeRepository
import com.example.server.data.repository.InMemoryUserRepository
import com.example.server.domain.model.*
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

fun Route.nobelClientRoutes(
    userRepository: InMemoryUserRepository,
    prizeRepository: InMemoryPrizeRepository
) {
    // Login endpoint for Nobel Client (matches client's /login path)
    post("/login") {
        val request = call.receive<LoginRequest>()

        val user = userRepository.findByUsername(request.username)

        if (user == null || !userRepository.validatePassword(user, request.password)) {
            call.respond(
                HttpStatusCode.Unauthorized,
                ErrorResponse(message = "Invalid username or password", code = 401)
            )
            return@post
        }

        val token = com.example.server.security.JwtConfig.generateToken(user.username, user.role)

        call.respond(
            HttpStatusCode.OK,
            LoginResponseWithUser(
                token = token,
                expiresIn = 30 * 60 * 1000L,
                user = UserInfo(id = user.id, username = user.username, role = user.role)
            )
        )
    }

    // Authenticated routes
    authenticate("auth-jwt") {
        // Get current user info
        get("/users/me") {
            val username = call.principal<JWTPrincipal>()!!.payload.getClaim("username").asString()
            val user = userRepository.findByUsername(username)

            if (user == null) {
                call.respond(HttpStatusCode.NotFound, ErrorResponse(message = "User not found", code = 404))
                return@get
            }

            call.respond(UserInfo(id = user.id, username = user.username, role = user.role))
        }

        // Prizes list (public within authenticated context)
        get("/prizes") {
            val prizes = prizeRepository.getAllPrizes().map { prize ->
                PrizeListItem(
                    id = prize.id,
                    awardYear = prize.awardYear,
                    category = prize.category,
                    fullName = prize.categoryFullName,
                    motivation = prize.laureates.firstOrNull()?.motivation ?: ""
                )
            }
            call.respond(prizes)
        }

        // User's favorite prizes
        get("/users/me/prizes") {
            val username = call.principal<JWTPrincipal>()!!.payload.getClaim("username").asString()
            val favoriteIds = userRepository.getFavoritePrizeIds(username)
            val prizes = prizeRepository.getAllPrizes()
                .filter { it.id in favoriteIds }
                .map { prize ->
                    PrizeListItem(
                        id = prize.id,
                        awardYear = prize.awardYear,
                        category = prize.category,
                        fullName = prize.categoryFullName,
                        motivation = prize.laureates.firstOrNull()?.motivation ?: ""
                    )
                }
            call.respond(prizes)
        }

        // Add favorite
        post("/users/me/prizes/{prizeId}") {
            val username = call.principal<JWTPrincipal>()!!.payload.getClaim("username").asString()
            val prizeId = call.parameters["prizeId"]?.toIntOrNull()

            if (prizeId == null) {
                call.respond(HttpStatusCode.BadRequest, ErrorResponse(message = "Invalid prize ID", code = 400))
                return@post
            }

            if (prizeRepository.getPrizeById(prizeId) == null) {
                call.respond(HttpStatusCode.NotFound, ErrorResponse(message = "Prize not found", code = 404))
                return@post
            }

            userRepository.addFavoritePrize(username, prizeId)
            call.respond(MessageResponse(message = "Added to favorites"))
        }

        // Remove favorite
        delete("/users/me/prizes/{prizeId}") {
            val username = call.principal<JWTPrincipal>()!!.payload.getClaim("username").asString()
            val prizeId = call.parameters["prizeId"]?.toIntOrNull()

            if (prizeId == null) {
                call.respond(HttpStatusCode.BadRequest, ErrorResponse(message = "Invalid prize ID", code = 400))
                return@delete
            }

            userRepository.removeFavoritePrize(username, prizeId)
            call.respond(MessageResponse(message = "Removed from favorites"))
        }
    }
}

@Serializable
data class LoginResponseWithUser(
    val token: String,
    val expiresIn: Long,
    val user: UserInfo
)

@Serializable
data class MessageResponse(
    val message: String
)
