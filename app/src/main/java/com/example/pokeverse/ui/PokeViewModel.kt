package com.example.pokeverse.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.pokeverse.data.local.PokeDatabase
import com.example.pokeverse.data.local.PokemonEntity
import com.example.pokeverse.data.remote.PokeApi
import com.example.pokeverse.data.repository.PokemonRepository
import com.example.pokeverse.worker.RefreshWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

import com.example.pokeverse.domain.model.EvolutionNode
import kotlin.random.Random

data class PokeUiState(
    val loading: Boolean = true,
    val pokemon: List<PokemonEntity> = emptyList(),
    val error: String? = null,
    val selected: PokemonEntity? = null,
    val evolution: List<String> = emptyList(),
    val evolutionNodes: List<EvolutionNode> = emptyList(),
    val team: List<PokemonEntity> = emptyList(),
    val favorites: Set<Int> = emptySet(),
    val notice: String? = null,
    val hatchedPokemon: PokemonEntity? = null,
    val isHatchingEgg: Boolean = false
)

class PokeViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = PokeDatabase.get(app).pokemonDao()
    private val repo = PokemonRepository(PokeApi.create(), dao)
    private val _state = MutableStateFlow(PokeUiState())
    val state: StateFlow<PokeUiState> = _state

    init {
        // Таңдаулылар мен команда Room-нан оқылады, сондықтан қайта ашқанда жоғалмайды.
        viewModelScope.launch {
            repo.observeFavoriteIds().collect { ids ->
                _state.value = _state.value.copy(favorites = ids)
            }
        }
        viewModelScope.launch {
            repo.observeTeamIds().collect { ids ->
                val byId = _state.value.pokemon.associateBy { it.id }
                _state.value = _state.value.copy(team = ids.mapNotNull { byId[it] })
            }
        }
        viewModelScope.launch { refresh() }

        val networkConstraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<RefreshWorker>(12, TimeUnit.HOURS)
            .setConstraints(networkConstraints)
            .build()
        WorkManager.getInstance(app).enqueueUniquePeriodicWork(
            "poke_refresh",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun refresh() = viewModelScope.launch {
        _state.value = _state.value.copy(loading = true, error = null, notice = null)
        try {
            val list = repo.loadPokemon(limit = 150)
            val ids = dao.getTeamIds()
            _state.value = _state.value.copy(
                loading = false,
                pokemon = list,
                team = ids.mapNotNull { id -> list.firstOrNull { it.id == id } },
                error = if (list.isEmpty()) "Әзірге Pokémon дерегі табылмады." else null
            )
        } catch (e: Exception) {
            _state.value = _state.value.copy(
                loading = false,
                error = "Деректерді жүктеу мүмкін болмады. Интернетті тексеріңіз."
            )
        }
    }

    fun closeSelected() {
        _state.value = _state.value.copy(selected = null, evolution = emptyList(), evolutionNodes = emptyList())
    }

    fun select(pokemon: PokemonEntity) = viewModelScope.launch {
        _state.value = _state.value.copy(selected = pokemon, evolution = emptyList(), evolutionNodes = emptyList())
        runCatching { repo.getEvolutionChain(pokemon.name) }
            .onSuccess { nodes ->
                _state.value = _state.value.copy(
                    evolution = nodes.map { it.name },
                    evolutionNodes = nodes
                )
            }
            .onFailure {
                _state.value = _state.value.copy(evolution = emptyList(), evolutionNodes = emptyList())
            }
    }

    fun hatchEgg() = viewModelScope.launch {
        _state.value = _state.value.copy(isHatchingEgg = true)
        val eggPokemons = listOf(
            PokemonEntity(25, "pikachu", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/25.png", "electric", 4, 60, "hp:35,attack:55,defense:40,special-attack:50,special-defense:50,speed:90", "static,lightning-rod"),
            PokemonEntity(175, "togepi", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/175.png", "fairy", 3, 15, "hp:35,attack:20,defense:65,special-attack:40,special-defense:65,speed:20", "hustle,serene-grace"),
            PokemonEntity(133, "eevee", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/133.png", "normal", 3, 65, "hp:55,attack:55,defense:50,special-attack:45,special-defense:65,speed:55", "run-away,adaptability"),
            PokemonEntity(6, "charizard", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/6.png", "fire,flying", 17, 905, "hp:78,attack:84,defense:78,special-attack:109,special-defense:85,speed:100", "blaze,solar-power"),
            PokemonEntity(150, "mewtwo", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/150.png", "psychic", 20, 1220, "hp:106,attack:110,defense:90,special-attack:154,special-defense:90,speed:130", "pressure,unnerve"),
            PokemonEntity(143, "snorlax", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/143.png", "normal", 21, 4600, "hp:160,attack:110,defense:65,special-attack:65,special-defense:110,speed:30", "immunity,thick-fat"),
            PokemonEntity(448, "lucario", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/448.png", "fighting,steel", 12, 540, "hp:70,attack:110,defense:70,special-attack:115,special-defense:70,speed:90", "steadfast,inner-focus"),
            PokemonEntity(149, "dragonite", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/149.png", "dragon,flying", 22, 2100, "hp:91,attack:134,defense:95,special-attack:100,special-defense:100,speed:80", "inner-focus,multiscale")
        )
        val selected = _state.value.pokemon.randomOrNull() ?: eggPokemons.random()
        dao.insert(selected)
        val evoChain = runCatching { repo.getEvolutionChain(selected.name) }.getOrDefault(emptyList())
        _state.value = _state.value.copy(
            isHatchingEgg = false,
            hatchedPokemon = selected,
            selected = selected,
            evolutionNodes = evoChain,
            notice = "🎉 Жам-жаңа Pokémon покеболдан шықты: ${selected.name.replaceFirstChar { it.uppercase() }}!"
        )
    }

    fun clearHatched() {
        _state.value = _state.value.copy(hatchedPokemon = null)
    }

    fun addTeam(pokemon: PokemonEntity) = viewModelScope.launch {
        val added = repo.addTeamMember(pokemon.id)
        _state.value = _state.value.copy(
            notice = when {
                added -> "${pokemon.name} командаға қосылды."
                _state.value.team.any { it.id == pokemon.id } -> "Бұл Pokémon командада бар."
                else -> "Командада ең көбі 6 Pokémon болуы мүмкін."
            }
        )
        val ids = dao.getTeamIds()
        _state.value = _state.value.copy(
            team = ids.mapNotNull { id -> _state.value.pokemon.firstOrNull { it.id == id } }
        )
    }

    fun removeTeam(pokemon: PokemonEntity) = viewModelScope.launch {
        repo.removeTeamMember(pokemon.id)
        _state.value = _state.value.copy(
            team = _state.value.team.filterNot { it.id == pokemon.id },
            notice = "${pokemon.name} командадан өшірілді."
        )
    }

    fun toggleFavorite(pokemon: PokemonEntity) = viewModelScope.launch {
        repo.toggleFavorite(pokemon.id)
        _state.value = _state.value.copy(
            notice = if (_state.value.favorites.contains(pokemon.id)) {
                "${pokemon.name} таңдаулылардан өшірілді."
            } else {
                "${pokemon.name} таңдаулыларға қосылды."
            }
        )
    }

    fun clearNotice() {
        _state.value = _state.value.copy(notice = null)
    }
}
