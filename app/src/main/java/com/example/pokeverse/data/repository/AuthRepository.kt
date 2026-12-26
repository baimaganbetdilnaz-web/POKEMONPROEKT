package com.example.pokeverse.data.repository

import com.example.pokeverse.data.local.PokemonDao
import com.example.pokeverse.data.local.UserEntity
import com.example.pokeverse.domain.model.User
import java.security.SecureRandom
import java.security.MessageDigest
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Құпиясөзді тұз (salt) қосып PBKDF2 арқылы хэштеу.
 * Құпиясөздің өзі дерекқорда сақталмайды.
 */
object PasswordHasher {
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH = 256
    private const val SALT_LENGTH = 16
    private val random = SecureRandom()

    fun hash(password: String): String {
        val salt = ByteArray(SALT_LENGTH)
        random.nextBytes(salt)
        // Android 6.0+ құрылғыларымен үйлесімді алгоритм.
        val algorithm = "PBKDF2WithHmacSHA1"
        val hash = derive(password, salt, algorithm)
        return "$algorithm:${salt.toHex()}:${hash.toHex()}"
    }

    fun verify(password: String, stored: String): Boolean {
        val parts = stored.split(":")
        if (parts.size != 3) return false
        if (parts[0] !in setOf("PBKDF2WithHmacSHA256", "PBKDF2WithHmacSHA1")) return false
        return runCatching {
            val salt = parts[1].hexToBytes()
            val expected = parts[2].hexToBytes()
            val actual = derive(password, salt, parts[0])
            MessageDigest.isEqual(actual, expected)
        }.getOrDefault(false)
    }

    private fun derive(password: String, salt: ByteArray, algorithm: String): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        return try {
            SecretKeyFactory.getInstance(algorithm)
                .generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun ByteArray.toHex(): String = joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') }

    private fun String.hexToBytes(): ByteArray {
        require(length % 2 == 0)
        return chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }
}

class AuthRepository(
    private val dao: PokemonDao,
    private val userPrefs: UserPreferencesRepository
) {
    suspend fun register(name: String, email: String, pass: String): Result<User> = runCatching {
        val cleanName = name.trim()
        val normalizedEmail = email.trim().lowercase()
        require(cleanName.isNotBlank()) { "Аты-жөніңізді енгізіңіз." }
        require(normalizedEmail.isNotBlank()) { "Электрондық поштаңызды енгізіңіз." }

        val existing = dao.getUserByEmail(normalizedEmail)
        check(existing == null) { "Бұл электрондық пошта тіркелген." }

        val userEntity = UserEntity(
            email = normalizedEmail,
            passwordHash = PasswordHasher.hash(pass),
            name = cleanName
        )
        dao.insertUser(userEntity)
        userPrefs.saveSession(normalizedEmail, cleanName, isGuest = false)
        User(email = normalizedEmail, name = cleanName)
    }

    suspend fun login(email: String, pass: String): Result<User> = runCatching {
        val normalizedEmail = email.trim().lowercase()
        val userEntity = dao.getUserByEmail(normalizedEmail)
            ?: error("Пайдаланушы табылмады немесе құпиясөз қате.")

        check(PasswordHasher.verify(pass, userEntity.passwordHash)) {
            "Пайдаланушы табылмады немесе құпиясөз қате."
        }

        userPrefs.saveSession(userEntity.email, userEntity.name, isGuest = false)
        User(
            email = userEntity.email,
            name = userEntity.name,
            level = userEntity.level,
            xp = userEntity.xp,
            completedMissions = userEntity.completedMissions
        )
    }

    suspend fun loginAsGuest() {
        userPrefs.saveSession(email = "guest@pokeverse.kz", name = "Қонақ Жаттықтырушы", isGuest = true)
    }

    suspend fun logout() {
        userPrefs.clearSession()
    }

    suspend fun getCurrentUser(email: String): User? {
        val entity = dao.getUserByEmail(email.lowercase()) ?: return null
        return User(
            email = entity.email,
            name = entity.name,
            level = entity.level,
            xp = entity.xp,
            completedMissions = entity.completedMissions
        )
    }
}
