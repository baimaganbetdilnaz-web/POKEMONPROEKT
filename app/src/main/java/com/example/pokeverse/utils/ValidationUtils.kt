package com.example.pokeverse.utils

object ValidationUtils {
    fun validateEmail(email: String): String? {
        if (email.isBlank()) return "Электрондық поштаны енгізіңіз."
        val emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        if (!email.trim().matches(emailRegex)) return "Электрондық пошта пішімі қате."
        return null
    }

    fun validatePassword(password: String): String? {
        if (password.isBlank()) return "Құпиясөзді енгізіңіз."
        if (password.length < 6) return "Құпиясөз кемінде 6 таңбадан тұруы керек."
        return null
    }

    fun validatePasswordsMatch(pass1: String, pass2: String): String? {
        if (pass1 != pass2) return "Құпиясөздер сәйкес келмейді."
        return null
    }

    fun validateName(name: String): String? {
        if (name.isBlank()) return "Жаттықтырушының атын енгізіңіз."
        if (name.length < 2) return "Есім тым қысқа."
        return null
    }
}
