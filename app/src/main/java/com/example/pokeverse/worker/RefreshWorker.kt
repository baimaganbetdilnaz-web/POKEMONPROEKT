package com.example.pokeverse.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.pokeverse.data.local.PokeDatabase
import com.example.pokeverse.data.remote.PokeApi
import com.example.pokeverse.data.repository.PokemonRepository

class RefreshWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        val repo = PokemonRepository(PokeApi.create(), PokeDatabase.get(applicationContext).pokemonDao())
        repo.loadPokemon()
        Result.success()
    } catch (e: Exception) {
        if (runAttemptCount < 3) Result.retry() else Result.failure()
    }
}
