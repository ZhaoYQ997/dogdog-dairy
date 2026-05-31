package com.dogdogdiary.server.database

import com.dogdogdiary.server.models.CoupleDto
import com.dogdogdiary.server.models.CoupleRecord
import com.dogdogdiary.server.models.UserDto
import com.dogdogdiary.server.models.UserRecord
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import java.time.Instant
import java.util.UUID

object UsersRepository {
    fun findByEmail(email: String): UserRecord? = transaction {
        Users.selectAll()
            .where { Users.email eq email.normalizedEmail() }
            .singleOrNull()
            ?.toUserRecord()
    }

    fun findById(id: UUID): UserRecord? = transaction {
        Users.selectAll()
            .where { Users.id eq id }
            .singleOrNull()
            ?.toUserRecord()
    }

    fun findPartner(user: UserRecord): UserRecord? = transaction {
        val coupleId = user.coupleId ?: return@transaction null
        Users.selectAll()
            .where { (Users.coupleId eq coupleId) and (Users.id neq user.id) }
            .singleOrNull()
            ?.toUserRecord()
    }

    fun countByCoupleId(coupleId: UUID): Long = transaction {
        Users.selectAll()
            .where { Users.coupleId eq coupleId }
            .count()
    }

    fun create(email: String, passwordHash: String, displayName: String): UserRecord = transaction {
        val now = Instant.now()
        val id = UUID.randomUUID()
        Users.insert {
            it[Users.id] = id
            it[Users.email] = email.normalizedEmail()
            it[Users.passwordHash] = passwordHash
            it[Users.displayName] = displayName.trim()
            it[Users.createdAt] = now
            it[Users.updatedAt] = now
        }
        UserRecord(
            id = id,
            email = email.normalizedEmail(),
            passwordHash = passwordHash,
            displayName = displayName.trim(),
            coupleId = null,
            createdAt = now,
        )
    }

    fun attachCouple(userId: UUID, coupleId: UUID): UserRecord = transaction {
        Users.update({ Users.id eq userId }) {
            it[Users.coupleId] = coupleId
            it[Users.updatedAt] = Instant.now()
        }
        Users.selectAll()
            .where { Users.id eq userId }
            .single()
            .toUserRecord()
    }
}

object CouplesRepository {
    fun findById(id: UUID): CoupleRecord? = transaction {
        Couples.selectAll()
            .where { Couples.id eq id }
            .singleOrNull()
            ?.toCoupleRecord()
    }

    fun create(createdByUserId: UUID): CoupleRecord = transaction {
        val now = Instant.now()
        val id = UUID.randomUUID()
        Couples.insert {
            it[Couples.id] = id
            it[Couples.createdByUserId] = createdByUserId
            it[Couples.createdAt] = now
            it[Couples.updatedAt] = now
        }
        CoupleRecord(id = id, createdAt = now)
    }
}

object InvitesRepository {
    fun create(coupleId: UUID, createdByUserId: UUID, code: String, expiresAt: Instant) = transaction {
        val now = Instant.now()
        CoupleInvites.insert {
            it[CoupleInvites.id] = UUID.randomUUID()
            it[CoupleInvites.coupleId] = coupleId
            it[CoupleInvites.code] = code
            it[CoupleInvites.createdByUserId] = createdByUserId
            it[CoupleInvites.expiresAt] = expiresAt
            it[CoupleInvites.createdAt] = now
        }
    }

    fun codeExists(code: String): Boolean = transaction {
        CoupleInvites.selectAll()
            .where { CoupleInvites.code eq code }
            .count() > 0
    }

    fun findUsable(code: String): ResultRow? = transaction {
        CoupleInvites.selectAll()
            .where { CoupleInvites.code eq code.uppercase() }
            .singleOrNull()
    }

    fun markUsed(code: String, usedByUserId: UUID) = transaction {
        CoupleInvites.update({ CoupleInvites.code eq code.uppercase() }) {
            it[CoupleInvites.usedByUserId] = usedByUserId
            it[CoupleInvites.usedAt] = Instant.now()
        }
    }
}

fun String.normalizedEmail(): String = trim().lowercase()

fun ResultRow.toUserRecord(): UserRecord =
    UserRecord(
        id = this[Users.id],
        email = this[Users.email],
        passwordHash = this[Users.passwordHash],
        displayName = this[Users.displayName],
        coupleId = this[Users.coupleId],
        createdAt = this[Users.createdAt],
    )

fun ResultRow.toCoupleRecord(): CoupleRecord =
    CoupleRecord(
        id = this[Couples.id],
        createdAt = this[Couples.createdAt],
    )

fun UserRecord.toDto(): UserDto =
    UserDto(
        id = id.toString(),
        email = email,
        displayName = displayName,
        coupleId = coupleId?.toString(),
        createdAt = createdAt.toString(),
    )

fun CoupleRecord.toDto(): CoupleDto =
    CoupleDto(
        id = id.toString(),
        createdAt = createdAt.toString(),
    )
