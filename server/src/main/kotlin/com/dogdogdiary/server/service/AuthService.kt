package com.dogdogdiary.server.service

import com.dogdogdiary.server.auth.JwtService
import com.dogdogdiary.server.auth.PasswordHasher
import com.dogdogdiary.server.database.UsersRepository
import com.dogdogdiary.server.database.normalizedEmail
import com.dogdogdiary.server.database.toDto
import com.dogdogdiary.server.models.AuthResponse

class AuthService(private val jwtService: JwtService) {
    fun register(email: String, password: String, displayName: String): AuthResponse {
        validateEmail(email)
        validatePassword(password)
        validateDisplayName(displayName)

        val normalizedEmail = email.normalizedEmail()
        if (UsersRepository.findByEmail(normalizedEmail) != null) {
            conflict("EMAIL_ALREADY_EXISTS", "This email has already been registered.")
        }

        val user = UsersRepository.create(
            email = normalizedEmail,
            passwordHash = PasswordHasher.hash(password),
            displayName = displayName,
        )
        return AuthResponse(token = jwtService.generate(user.id), user = user.toDto())
    }

    fun login(email: String, password: String): AuthResponse {
        validateEmail(email)
        val user = UsersRepository.findByEmail(email)
            ?: unauthorized("INVALID_CREDENTIALS", "Email or password is incorrect.")

        if (!PasswordHasher.verify(password, user.passwordHash)) {
            unauthorized("INVALID_CREDENTIALS", "Email or password is incorrect.")
        }

        return AuthResponse(token = jwtService.generate(user.id), user = user.toDto())
    }

    private fun validateEmail(email: String) {
        if (!email.normalizedEmail().matches(Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))) {
            badRequest("INVALID_EMAIL", "Email format is invalid.")
        }
    }

    private fun validatePassword(password: String) {
        if (password.length < 8) {
            badRequest("WEAK_PASSWORD", "Password must be at least 8 characters long.")
        }
    }

    private fun validateDisplayName(displayName: String) {
        val length = displayName.trim().length
        if (length !in 1..40) {
            badRequest("INVALID_DISPLAY_NAME", "Display name must be 1 to 40 characters long.")
        }
    }
}
