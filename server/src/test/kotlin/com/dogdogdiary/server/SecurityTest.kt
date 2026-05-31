package com.dogdogdiary.server

import com.dogdogdiary.server.auth.InviteCodeGenerator
import com.dogdogdiary.server.auth.PasswordHasher
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SecurityTest {
    @Test
    fun `password hash verifies original password only`() {
        val hash = PasswordHasher.hash("password123")

        assertTrue(PasswordHasher.verify("password123", hash))
        assertFalse(PasswordHasher.verify("wrong-password", hash))
    }

    @Test
    fun `invite code uses readable uppercase alphabet`() {
        val code = InviteCodeGenerator.generate()

        assertTrue(code.matches(Regex("^[A-Z2-9]{8}$")))
        assertFalse(code.contains("I"))
        assertFalse(code.contains("O"))
        assertFalse(code.contains("0"))
        assertFalse(code.contains("1"))
    }
}
