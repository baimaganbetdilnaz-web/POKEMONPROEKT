package com.example.pokeverse.domain.model

data class User(
    val email: String,
    val name: String,
    val level: Int = 1,
    val xp: Int = 0,
    val capturedCount: Int = 0,
    val completedMissions: Int = 0
)

data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class Mission(
    val id: String,
    val title: String,
    val description: String,
    val currentProgress: Int,
    val target: Int,
    val rewardXp: Int,
    val isCompleted: Boolean = false,
    val isClaimed: Boolean = false
)
