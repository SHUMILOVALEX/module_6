package com.example.server.routing

import com.example.server.domain.model.ErrorResponse
import com.example.server.domain.repository.PrizeRepository
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.prizeRoutes(prizeRepository: PrizeRepository) {
    authenticate("auth-jwt") {
        route("/api/prizes") {
            get {
                val prizes = prizeRepository.getAllPrizes()
                call.respond(HttpStatusCode.OK, prizes)
            }
            
            get("/{year}/{category}") {
                val year = call.parameters["year"]?.toIntOrNull()
                val category = call.parameters["category"]
                
                if (year == null || category == null) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorResponse(
                            message = "Invalid year or category",
                            code = 400
                        )
                    )
                    return@get
                }
                
                val prize = prizeRepository.getPrizeByYearAndCategory(year, category)
                
                if (prize == null) {
                    call.respond(
                        HttpStatusCode.NotFound,
                        ErrorResponse(
                            message = "Prize not found for year $year and category $category",
                            code = 404
                        )
                    )
                    return@get
                }
                
                call.respond(HttpStatusCode.OK, prize)
            }
            
            get("/{year}/{category}/laureates") {
                val year = call.parameters["year"]?.toIntOrNull()
                val category = call.parameters["category"]
                
                if (year == null || category == null) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorResponse(
                            message = "Invalid year or category",
                            code = 400
                        )
                    )
                    return@get
                }
                
                val laureates = prizeRepository.getLaureatesByPrize(year, category)
                
                if (laureates.isEmpty()) {
                    call.respond(
                        HttpStatusCode.NotFound,
                        ErrorResponse(
                            message = "No laureates found for year $year and category $category",
                            code = 404
                        )
                    )
                    return@get
                }
                
                call.respond(HttpStatusCode.OK, laureates)
            }
        }
    }
}
