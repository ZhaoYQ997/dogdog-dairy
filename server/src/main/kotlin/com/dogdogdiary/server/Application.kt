package com.dogdogdiary.server

import com.dogdogdiary.server.auth.JwtService
import com.dogdogdiary.server.config.Env
import com.dogdogdiary.server.database.DatabaseFactory
import com.dogdogdiary.server.models.ApiResponse
import com.dogdogdiary.server.models.HealthResponse
import com.dogdogdiary.server.models.apiError
import com.dogdogdiary.server.routes.authRoutes
import com.dogdogdiary.server.routes.coupleRoutes
import com.dogdogdiary.server.routes.meRoutes
import com.dogdogdiary.server.service.ApiException
import com.dogdogdiary.server.service.AuthService
import com.dogdogdiary.server.service.CoupleService
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.callloging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json
import org.slf4j.event.Level

fun main() {
    val config = Env.load()
    embeddedServer(Netty, port = config.serverPort, host = "0.0.0.0") {
        module(config)
    }.start(wait = true)
}

fun Application.module(config: com.dogdogdiary.server.config.AppConfig = Env.load()) {
    DatabaseFactory.init(config.database)

    val appLog = environment.log
    val jwtService = JwtService(config.jwt)
    val authService = AuthService(jwtService)
    val coupleService = CoupleService()

    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
            },
        )
    }

    install(CallLogging) {
        level = Level.INFO
    }

    install(StatusPages) {
        exception<ApiException> { call, cause ->
            call.respond(cause.status, apiError(cause.code, cause.message))
        }
        exception<Throwable> { call, cause ->
            appLog.error("Unhandled server error", cause)
            call.respond(
                HttpStatusCode.InternalServerError,
                apiError("INTERNAL_SERVER_ERROR", "Unexpected server error."),
            )
        }
        status(HttpStatusCode.Unauthorized) { call, _ ->
            call.respond(
                HttpStatusCode.Unauthorized,
                apiError("UNAUTHORIZED", "Authentication is required."),
            )
        }
    }

    install(Authentication) {
        jwt("auth-jwt") {
            realm = config.jwt.realm
            verifier(jwtService.verifier())
            validate { credential ->
                if (credential.payload.subject != null) {
                    io.ktor.server.auth.jwt.JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
        }
    }

    routing {
        get("/health") {
            call.respond(ApiResponse.ok(HealthResponse(status = "ok", service = "dogdog-diary-server")))
        }
        authRoutes(authService)
        meRoutes()
        coupleRoutes(coupleService)
    }
}
