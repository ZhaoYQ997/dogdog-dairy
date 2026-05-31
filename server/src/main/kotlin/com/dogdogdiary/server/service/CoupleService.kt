package com.dogdogdiary.server.service

import com.dogdogdiary.server.auth.InviteCodeGenerator
import com.dogdogdiary.server.database.CoupleInvites
import com.dogdogdiary.server.database.CouplesRepository
import com.dogdogdiary.server.database.InvitesRepository
import com.dogdogdiary.server.database.UsersRepository
import com.dogdogdiary.server.database.toDto
import com.dogdogdiary.server.models.InviteResponse
import com.dogdogdiary.server.models.JoinCoupleResponse
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

class CoupleService {
    fun createInvite(userId: UUID): InviteResponse {
        val user = UsersRepository.findById(userId)
            ?: unauthorized()

        val couple = if (user.coupleId == null) {
            val created = CouplesRepository.create(user.id)
            UsersRepository.attachCouple(user.id, created.id)
            created
        } else {
            CouplesRepository.findById(user.coupleId)
                ?: notFound("COUPLE_NOT_FOUND", "Current couple does not exist.")
        }

        if (UsersRepository.countByCoupleId(couple.id) >= 2) {
            conflict("COUPLE_ALREADY_FULL", "This couple already has two members.")
        }

        val code = generateUniqueInviteCode()
        val expiresAt = Instant.now().plus(7, ChronoUnit.DAYS)
        InvitesRepository.create(
            coupleId = couple.id,
            createdByUserId = user.id,
            code = code,
            expiresAt = expiresAt,
        )

        return InviteResponse(
            code = code,
            coupleId = couple.id.toString(),
            expiresAt = expiresAt.toString(),
        )
    }

    fun joinInvite(userId: UUID, code: String): JoinCoupleResponse {
        val normalizedCode = code.trim().uppercase()
        if (!normalizedCode.matches(Regex("^[A-Z2-9]{6,16}$"))) {
            badRequest("INVALID_INVITE_CODE", "Invite code format is invalid.")
        }

        val user = UsersRepository.findById(userId)
            ?: unauthorized()
        if (user.coupleId != null) {
            conflict("USER_ALREADY_IN_COUPLE", "Current user already belongs to a couple.")
        }

        val invite = InvitesRepository.findUsable(normalizedCode)
            ?: notFound("INVITE_NOT_FOUND", "Invite code does not exist.")

        val expiresAt = invite[CoupleInvites.expiresAt]
        if (expiresAt.isBefore(Instant.now())) {
            conflict("INVITE_EXPIRED", "Invite code has expired.")
        }
        if (invite[CoupleInvites.usedAt] != null) {
            conflict("INVITE_ALREADY_USED", "Invite code has already been used.")
        }
        if (invite[CoupleInvites.createdByUserId] == user.id) {
            conflict("CANNOT_JOIN_OWN_INVITE", "You cannot join your own invite.")
        }

        val coupleId = invite[CoupleInvites.coupleId]
        if (UsersRepository.countByCoupleId(coupleId) >= 2) {
            conflict("COUPLE_ALREADY_FULL", "This couple already has two members.")
        }

        val partner = UsersRepository.findById(invite[CoupleInvites.createdByUserId])
            ?: notFound("INVITE_OWNER_NOT_FOUND", "Invite owner does not exist.")
        val couple = CouplesRepository.findById(coupleId)
            ?: notFound("COUPLE_NOT_FOUND", "Invite couple does not exist.")

        UsersRepository.attachCouple(user.id, coupleId)
        InvitesRepository.markUsed(normalizedCode, user.id)

        return JoinCoupleResponse(
            couple = couple.toDto(),
            partner = partner.toDto(),
        )
    }

    private fun generateUniqueInviteCode(): String {
        repeat(10) {
            val code = InviteCodeGenerator.generate()
            if (!InvitesRepository.codeExists(code)) {
                return code
            }
        }
        conflict("INVITE_CODE_GENERATION_FAILED", "Failed to generate an invite code. Please retry.")
    }
}
