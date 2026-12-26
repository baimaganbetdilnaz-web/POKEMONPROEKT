package com.example.pokeverse

import com.example.pokeverse.data.local.PokemonEntity
import com.example.pokeverse.ui.TeamRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class TeamRulesTest {
    private fun pokemon(id: Int) = PokemonEntity(id, "poke$id", null, "electric", 5, 60, "hp:40,attack:55", "static")

    @Test fun teamCannotContainMoreThanSixPokemon() {
        val full = (1..6).map { pokemon(it) }
        assertEquals(6, TeamRules.add(full, pokemon(7)).size)
    }

    @Test fun duplicatePokemonIsNotAdded() {
        val team = listOf(pokemon(1))
        assertEquals(1, TeamRules.add(team, pokemon(1)).size)
    }

    @Test fun totalStatsAreCalculated() {
        assertEquals(95, TeamRules.totalStats(pokemon(1)))
    }
}
