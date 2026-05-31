package com.dogdogdiary.server.config

data class AppConfig(
    val serverPort: Int,
    val database: DatabaseConfig,
    val jwt: JwtConfig,
)

data class DatabaseConfig(
    val jdbcUrl: String,
    val username: String,
    val password: String,
)

data class JwtConfig(
    val secret: String,
    val issuer: String,
    val audience: String,
    val realm: String,
    val expiresDays: Long,
)

object Env {
    fun load(): AppConfig {
        val jwtSecret = required("JWT_SECRET")
        require(jwtSecret.length >= 32) {
            "JWT_SECRET must be at least 32 characters long."
        }

        return AppConfig(
            serverPort = optional("SERVER_PORT", "8080").toInt(),
            database = DatabaseConfig(
                jdbcUrl = required("DATABASE_URL"),
                username = required("DATABASE_USER"),
                password = required("DATABASE_PASSWORD"),
            ),
            jwt = JwtConfig(
                secret = jwtSecret,
                issuer = optional("JWT_ISSUER", "dogdog-diary"),
                audience = optional("JWT_AUDIENCE", "dogdog-diary-android"),
                realm = optional("JWT_REALM", "dogdog-diary"),
                expiresDays = optional("JWT_EXPIRES_DAYS", "30").toLong(),
            ),
        )
    }

    private fun required(name: String): String =
        System.getenv(name)?.takeIf { it.isNotBlank() }
            ?: error("Missing required environment variable: $name")

    private fun optional(name: String, default: String): String =
        System.getenv(name)?.takeIf { it.isNotBlank() } ?: default
}
