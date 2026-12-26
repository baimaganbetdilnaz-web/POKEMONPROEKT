package com.example.pokeverse.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val pokemonId: Int,
    val addedAtTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "team_members")
data class TeamEntity(
    @PrimaryKey val pokemonId: Int,
    val slotOrder: Int
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val passwordHash: String,
    val name: String,
    val level: Int = 1,
    val xp: Int = 0,
    val completedMissions: Int = 0
)

@Entity(tableName = "missions")
data class MissionEntity(
    @PrimaryKey val id: String,
    val progress: Int,
    val isCompleted: Boolean,
    val isClaimed: Boolean
)
