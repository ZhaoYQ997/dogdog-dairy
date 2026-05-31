package com.dogdogdiary.server.routes

import com.dogdogdiary.server.models.ApiResponse
import com.dogdogdiary.server.models.JoinCoupleRequest
import com.dogdogdiary.server.service.CoupleService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post

fun Route.coupleRoutes(coupleService: CoupleService) {
    authenticate("auth-jwt") {
        post("/api/couple/invite") {
            val response = coupleService.createInvite(call.currentUserId())
            call.respond(HttpStatusCode.Created, ApiResponse.ok(response))
        }

        post("/api/couple/join") {
            val request = call.receive<JoinCoupleRequest>()
            val response = coupleService.joinInvite(call.currentUserId(), request.code)
            call.respond(ApiResponse.ok(response))
        }
    }
}
