package com.example.pokeverse.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pokemon_cache")
data class PokemonEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val image: String?,
    val types: String,
    val height: Int,
    val weight: Int,
    val stats: String,
    val abilities: String
)
