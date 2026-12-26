package com.example.pokeverse.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.pokeverse.utils.Constants

@Database(
    entities = [
        PokemonEntity::class,
        FavoriteEntity::class,
        TeamEntity::class,
        UserEntity::class,
        MissionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PokeDatabase : RoomDatabase() {
    abstract fun pokemonDao(): PokemonDao

    companion object {
        @Volatile
        private var INSTANCE: PokeDatabase? = null

        fun get(context: Context): PokeDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                PokeDatabase::class.java,
                Constants.DATABASE_NAME
            )
                .fallbackToDestructiveMigration()
                .build()
                .also { INSTANCE = it }
        }
    }
}
