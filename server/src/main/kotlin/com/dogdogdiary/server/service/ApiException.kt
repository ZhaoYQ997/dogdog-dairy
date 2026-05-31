package com.dogdogdiary.server.service

import io.ktor.http.HttpStatusCode

class ApiException(
    val status: HttpStatusCode,
    val code: String,
    override val message: String,
) : RuntimeException(message)

fun badRequest(code: String, message: String): Nothing =
    throw ApiException(HttpStatusCode.BadRequest, code, message)

fun unauthorized(code: String = "UNAUTHORIZED", message: String = "Authentication is required."): Nothing =
    throw ApiException(HttpStatusCode.Unauthorized, code, message)

fun forbidden(code: String, message: String): Nothing =
    throw ApiException(HttpStatusCode.Forbidden, code, message)

fun conflict(code: String, message: String): Nothing =
    throw ApiException(HttpStatusCode.Conflict, code, message)

fun notFound(code: String, message: String): Nothing =
    throw ApiException(HttpStatusCode.NotFound, code, message)
