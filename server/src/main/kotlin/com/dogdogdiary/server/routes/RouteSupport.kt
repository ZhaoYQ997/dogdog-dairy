package com.dogdogdiary.server.routes

import com.dogdogdiary.server.service.unauthorized
import com.auth0.jwt.exceptions.JWTVerificationException
import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.principal
import io.ktor.server.auth.jwt.JWTPrincipal
import java.util.UUID

fun ApplicationCall.currentUserId(): UUID {
    val principal = principal<JWTPrincipal>()
        ?: unauthorized()
    val subject = principal.payload.subject
        ?: unauthorized("INVALID_TOKEN", "JWT subject is missing.")

    return try {
        UUID.fromString(subject)
    } catch (_: IllegalArgumentException) {
        throw JWTVerificationException("JWT subject is not a UUID.")
    }
}
