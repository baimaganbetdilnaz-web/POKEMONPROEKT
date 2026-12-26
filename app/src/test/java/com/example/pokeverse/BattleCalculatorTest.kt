package com.example.pokeverse

import com.example.pokeverse.utils.BattleCalculator
import org.junit.Assert.*
import org.junit.Test

class BattleCalculatorTest {

    @Test
    fun playerAttackReducesEnemyHp() {
        val result = BattleCalculator.calculateAttack(
            playerHp = 100,
            enemyHp = 100,
            playerAttack = 55,
            enemyAttack = 40,
            playerHealCount = 3,
            isSpecial = false
        )
        assertTrue(result.newEnemyHp < 100)
    }

    @Test
    fun healingRestoresHpAndDecrementsHealCount() {
        val result = BattleCalculator.calculateHeal(
            playerHp = 50,
            enemyHp = 80,
            enemyAttack = 20,
            playerHealCount = 3
        )
        assertEquals(2, result.playerHealCount)
        assertTrue(result.newPlayerHp >= 50)
    }
}
