package com.example.pokeverse.utils

import kotlin.math.max
import kotlin.random.Random

data class BattleActionResult(
    val newPlayerHp: Int,
    val newEnemyHp: Int,
    val playerHealCount: Int,
    val logMessage: String,
    val isGameOver: Boolean,
    val isPlayerWinner: Boolean?
)

object BattleCalculator {
    fun calculateAttack(
        playerHp: Int,
        enemyHp: Int,
        playerAttack: Int,
        enemyAttack: Int,
        playerHealCount: Int,
        isSpecial: Boolean = false
    ): BattleActionResult {
        val multiplier = if (isSpecial) 1.5f else 1.0f
        val playerDamage = (playerAttack * 0.25f * multiplier + Random.nextInt(3, 8)).toInt()
        val enemyDamage = (enemyAttack * 0.20f + Random.nextInt(2, 6)).toInt()

        val updatedEnemyHp = max(0, enemyHp - playerDamage)
        var updatedPlayerHp = playerHp

        val log: String
        if (updatedEnemyHp <= 0) {
            log = "Сенің шабуылың $playerDamage зиян келтірді! Қарсылас сұлап түсті! Жеңіс!"
            return BattleActionResult(
                newPlayerHp = playerHp,
                newEnemyHp = 0,
                playerHealCount = playerHealCount,
                logMessage = log,
                isGameOver = true,
                isPlayerWinner = true
            )
        } else {
            updatedPlayerHp = max(0, playerHp - enemyDamage)
            log = if (isSpecial) {
                "Арнайы соққы! Қарсыласқа $playerDamage зиян! Қарсылас жауап кайтарды: -$enemyDamage HP."
            } else {
                "Шабуыл! Қарсыласқа $playerDamage зиян! Қарсылас жауап қайтарды: -$enemyDamage HP."
            }
        }

        val isOver = updatedPlayerHp <= 0
        return BattleActionResult(
            newPlayerHp = updatedPlayerHp,
            newEnemyHp = updatedEnemyHp,
            playerHealCount = playerHealCount,
            logMessage = if (isOver) "$log Сенің Pokémon-ың жеңілді!" else log,
            isGameOver = isOver,
            isPlayerWinner = if (isOver) false else null
        )
    }

    fun calculateHeal(
        playerHp: Int,
        enemyHp: Int,
        enemyAttack: Int,
        playerHealCount: Int
    ): BattleActionResult {
        if (playerHealCount <= 0) {
            return BattleActionResult(
                newPlayerHp = playerHp,
                newEnemyHp = enemyHp,
                playerHealCount = 0,
                logMessage = "Емдеу мүмкіндігі таусылды!",
                isGameOver = false,
                isPlayerWinner = null
            )
        }

        val healAmount = 35
        val healedHp = (playerHp + healAmount).coerceAtMost(100)
        val enemyDamage = (enemyAttack * 0.18f).toInt()
        val finalHp = max(0, healedHp - enemyDamage)
        val remainingHeals = playerHealCount - 1

        val isOver = finalHp <= 0
        val log = "Денсаулық қалпына келтірілді (+ $healAmount HP)! Қарсылас соққысы: -$enemyDamage HP."

        return BattleActionResult(
            newPlayerHp = finalHp,
            newEnemyHp = enemyHp,
            playerHealCount = remainingHeals,
            logMessage = log,
            isGameOver = isOver,
            isPlayerWinner = if (isOver) false else null
        )
    }
}
