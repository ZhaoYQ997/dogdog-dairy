package com.dogdogdiary.server.routes

import com.dogdogdiary.server.models.ApiResponse
import com.dogdogdiary.server.models.LoginRequest
import com.dogdogdiary.server.models.RegisterRequest
import com.dogdogdiary.server.service.AuthService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post

fun Route.authRoutes(authService: AuthService) {
    post("/api/auth/register") {
        val request = call.receive<RegisterRequest>()
        val response = authService.register(
            email = request.email,
            password = request.password,
            displayName = request.displayName,
        )
        call.respond(HttpStatusCode.Created, ApiResponse.ok(response))
    }

    post("/api/auth/login") {
        val request = call.receive<LoginRequest>()
        val response = authService.login(
            email = request.email,
            password = request.password,
        )
        call.respond(ApiResponse.ok(response))
    }
}
