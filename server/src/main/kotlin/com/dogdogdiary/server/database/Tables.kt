package com.dogdogdiary.server.database

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.timestamp

object Couples : Table("couples") {
    val id = uuid("id")
    val createdByUserId = uuid("created_by_user_id")
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")

    override val primaryKey = PrimaryKey(id)
}

object Users : Table("users") {
    val id = uuid("id")
    val email = varchar("email", 255).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val displayName = varchar("display_name", 80)
    val avatarUrl = varchar("avatar_url", 1024).nullable()
    val coupleId = optReference("couple_id", Couples.id)
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")

    override val primaryKey = PrimaryKey(id)
}

object CoupleInvites : Table("couple_invites") {
    val id = uuid("id")
    val coupleId = uuid("couple_id").references(Couples.id)
    val code = varchar("code", 16).uniqueIndex()
    val createdByUserId = uuid("created_by_user_id").references(Users.id)
    val expiresAt = timestamp("expires_at")
    val usedByUserId = optReference("used_by_user_id", Users.id)
    val usedAt = timestamp("used_at").nullable()
    val createdAt = timestamp("created_at")

    override val primaryKey = PrimaryKey(id)
}
