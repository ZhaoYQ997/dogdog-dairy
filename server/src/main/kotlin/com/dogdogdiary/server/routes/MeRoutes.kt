package com.dogdogdiary.server.routes

import com.dogdogdiary.server.database.CouplesRepository
import com.dogdogdiary.server.database.UsersRepository
import com.dogdogdiary.server.database.toDto
import com.dogdogdiary.server.models.ApiResponse
import com.dogdogdiary.server.models.MeResponse
import com.dogdogdiary.server.service.unauthorized
import io.ktor.server.application.call
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get

fun Route.meRoutes() {
    authenticate("auth-jwt") {
        get("/api/me") {
            val user = UsersRepository.findById(call.currentUserId())
                ?: unauthorized()
            val couple = user.coupleId?.let { CouplesRepository.findById(it) }
            val partner = UsersRepository.findPartner(user)

            call.respond(
                ApiResponse.ok(
                    MeResponse(
                        user = user.toDto(),
                        couple = couple?.toDto(),
                        partner = partner?.toDto(),
                    ),
                ),
            )
        }
    }
}
