package com.example.pokeverse.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonDao {
    @Query("SELECT * FROM pokemon_cache ORDER BY id ASC")
    suspend fun getAll(): List<PokemonEntity>

    @Query("SELECT * FROM pokemon_cache ORDER BY id ASC")
    fun observeAll(): Flow<List<PokemonEntity>>

    @Query("SELECT * FROM pokemon_cache WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): PokemonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PokemonEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PokemonEntity)

    @Query("DELETE FROM pokemon_cache")
    suspend fun clear()

    // Favorites
    @Query("SELECT pokemonId FROM favorites")
    fun observeFavoriteIds(): Flow<List<Int>>

    @Query("SELECT pokemonId FROM favorites")
    suspend fun getFavoriteIds(): List<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(fav: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE pokemonId = :pokemonId")
    suspend fun removeFavorite(pokemonId: Int)

    // Team
    @Query("SELECT pokemonId FROM team_members ORDER BY slotOrder ASC")
    fun observeTeamIds(): Flow<List<Int>>

    @Query("SELECT pokemonId FROM team_members ORDER BY slotOrder ASC")
    suspend fun getTeamIds(): List<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addTeamMember(team: TeamEntity)

    @Query("DELETE FROM team_members WHERE pokemonId = :pokemonId")
    suspend fun removeTeamMember(pokemonId: Int)

    // Users
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    // Missions
    @Query("SELECT * FROM missions")
    fun observeMissions(): Flow<List<MissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveMission(mission: MissionEntity)
}
