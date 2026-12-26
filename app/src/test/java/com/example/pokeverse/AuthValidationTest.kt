package com.example.pokeverse

import com.example.pokeverse.utils.ValidationUtils
import com.example.pokeverse.data.repository.PasswordHasher
import org.junit.Assert.*
import org.junit.Test

class AuthValidationTest {

    @Test
    fun validEmailReturnsNullError() {
        assertNull(ValidationUtils.validateEmail("trainer@pokeverse.kz"))
    }

    @Test
    fun invalidEmailReturnsKazakhError() {
        assertEquals("Электрондық пошта пішімі қате.", ValidationUtils.validateEmail("invalid-email"))
    }

    @Test
    fun shortPasswordReturnsError() {
        assertEquals("Құпиясөз кемінде 6 таңбадан тұруы керек.", ValidationUtils.validatePassword("12345"))
    }

    @Test
    fun passwordMismatchReturnsError() {
        assertEquals("Құпиясөздер сәйкес келмейді.", ValidationUtils.validatePasswordsMatch("pass123", "pass456"))
    }

    @Test
    fun validNameReturnsNull() {
        assertNull(ValidationUtils.validateName("Ash Ketchum"))
    }

    @Test
    fun passwordHashCanBeVerified() {
        val stored = PasswordHasher.hash("pikachu123")
        assertTrue(PasswordHasher.verify("pikachu123", stored))
        assertFalse(PasswordHasher.verify("wrong-password", stored))
    }

    @Test
    fun samePasswordGetsDifferentSaltedHashes() {
        val first = PasswordHasher.hash("pikachu123")
        val second = PasswordHasher.hash("pikachu123")
        assertNotEquals(first, second)
    }
}
