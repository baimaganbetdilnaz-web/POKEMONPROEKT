package com.example.pokeverse.data.remote

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class PokemonListResponse(val results: List<PokemonNameUrl> = emptyList())
data class PokemonNameUrl(val name: String, val url: String)
data class PokemonDto(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val sprites: SpritesDto,
    val types: List<TypeSlotDto>,
    val abilities: List<AbilitySlotDto>,
    val stats: List<StatSlotDto>
)
data class SpritesDto(val front_default: String?)
data class TypeSlotDto(val type: NamedDto)
data class AbilitySlotDto(val ability: NamedDto)
data class StatSlotDto(val base_stat: Int, val stat: NamedDto)
data class NamedDto(val name: String, val url: String)
data class EvolutionChainDto(val chain: ChainLinkDto)
data class ChainLinkDto(val species: NamedDto, val evolves_to: List<ChainLinkDto> = emptyList())
data class SpeciesDto(val evolution_chain: NamedDto)

interface PokeApi {
    @GET("pokemon") suspend fun getPokemonList(@Query("limit") limit: Int = 80, @Query("offset") offset: Int = 0): PokemonListResponse
    @GET("pokemon/{name}") suspend fun getPokemon(@Path("name") name: String): PokemonDto
    @GET("pokemon-species/{name}") suspend fun getSpecies(@Path("name") name: String): SpeciesDto
    @GET("evolution-chain/{id}") suspend fun getEvolution(@Path("id") id: Int): EvolutionChainDto
    companion object {
        fun create(): PokeApi {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl("https://pokeapi.co/api/v2/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(PokeApi::class.java)
        }
    }
}
