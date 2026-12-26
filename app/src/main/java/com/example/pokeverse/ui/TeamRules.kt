package com.example.pokeverse.ui

import com.example.pokeverse.data.local.PokemonEntity

object TeamRules {
    const val MAX_TEAM_SIZE = 6
    fun add(team: List<PokemonEntity>, pokemon: PokemonEntity): List<PokemonEntity> {
        if (team.any { it.id == pokemon.id } || team.size >= MAX_TEAM_SIZE) return team
        return team + pokemon
    }
    fun totalStats(pokemon: PokemonEntity): Int = pokemon.stats.split(",").sumOf { it.substringAfter(":").toIntOrNull() ?: 0 }
}
