package com.dogdogdiary.server.models

import java.time.Instant
import java.util.UUID

data class UserRecord(
    val id: UUID,
    val email: String,
    val passwordHash: String,
    val displayName: String,
    val coupleId: UUID?,
    val createdAt: Instant,
)

data class CoupleRecord(
    val id: UUID,
    val createdAt: Instant,
)
