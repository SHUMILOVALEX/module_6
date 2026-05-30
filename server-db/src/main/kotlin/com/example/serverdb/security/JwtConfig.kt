package com.example.serverdb.security

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.interfaces.JWTVerifier
import java.util.*

object JwtConfig {
    private val SECRET = System.getenv("JWT_SECRET") ?: "your-super-secret-key-at-least-32-chars"
    private const val ISSUER = "nobel-prize-api-db"
    private const val AUDIENCE = "nobel-prize-client"
    private const val VALIDITY_IN_MS = 30 * 60 * 1000L // 30 minutes
    
    private val algorithm = Algorithm.HMAC256(SECRET)
    
    val verifier: JWTVerifier = JWT
        .require(algorithm)
        .withIssuer(ISSUER)
        .withAudience(AUDIENCE)
        .build()
    
    fun generateToken(userId: Int, username: String, role: String): String {
        return JWT.create()
            .withIssuer(ISSUER)
            .withAudience(AUDIENCE)
            .withClaim("userId", userId)
            .withClaim("username", username)
            .withClaim("role", role)
            .withExpiresAt(Date(System.currentTimeMillis() + VALIDITY_IN_MS))
            .sign(algorithm)
    }
    
    fun getIssuer() = ISSUER
    fun getAudience() = AUDIENCE
    fun getRealm() = "Nobel Prize API with Database"
}
