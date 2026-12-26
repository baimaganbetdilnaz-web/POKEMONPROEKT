package com.example.pokeverse.data.repository

import com.example.pokeverse.data.local.FavoriteEntity
import com.example.pokeverse.data.local.PokemonDao
import com.example.pokeverse.data.local.PokemonEntity
import com.example.pokeverse.data.local.TeamEntity
import com.example.pokeverse.data.remote.ChainLinkDto
import com.example.pokeverse.data.remote.PokeApi
import com.example.pokeverse.domain.model.EvolutionNode
import com.example.pokeverse.domain.model.Pokemon
import com.example.pokeverse.domain.model.PokemonDetail
import com.example.pokeverse.utils.Constants
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class PokemonRepository(
    private val api: PokeApi,
    private val dao: PokemonDao
) {
    private val fallbackPokemons = listOf(
        PokemonEntity(1, "bulbasaur", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/1.png", "grass,poison", 7, 69, "hp:45,attack:49,defense:49,special-attack:65,special-defense:65,speed:45", "overgrow,chlorophyll"),
        PokemonEntity(2, "ivysaur", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/2.png", "grass,poison", 10, 130, "hp:60,attack:62,defense:63,special-attack:80,special-defense:80,speed:60", "overgrow,chlorophyll"),
        PokemonEntity(3, "venusaur", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/3.png", "grass,poison", 20, 1000, "hp:80,attack:82,defense:83,special-attack:100,special-defense:100,speed:80", "overgrow,chlorophyll"),
        PokemonEntity(4, "charmander", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/4.png", "fire", 6, 85, "hp:39,attack:52,defense:43,special-attack:60,special-defense:50,speed:65", "blaze,solar-power"),
        PokemonEntity(5, "charmeleon", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/5.png", "fire", 11, 190, "hp:58,attack:64,defense:58,special-attack:80,special-defense:65,speed:80", "blaze,solar-power"),
        PokemonEntity(6, "charizard", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/6.png", "fire,flying", 17, 905, "hp:78,attack:84,defense:78,special-attack:109,special-defense:85,speed:100", "blaze,solar-power"),
        PokemonEntity(7, "squirtle", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/7.png", "water", 5, 90, "hp:44,attack:48,defense:65,special-attack:50,special-defense:64,speed:43", "torrent,rain-dish"),
        PokemonEntity(8, "wartortle", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/8.png", "water", 10, 225, "hp:59,attack:63,defense:80,special-attack:65,special-defense:80,speed:58", "torrent,rain-dish"),
        PokemonEntity(9, "blastoise", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/9.png", "water", 16, 855, "hp:79,attack:83,defense:100,special-attack:85,special-defense:105,speed:78", "torrent,rain-dish"),
        PokemonEntity(25, "pikachu", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/25.png", "electric", 4, 60, "hp:35,attack:55,defense:40,special-attack:50,special-defense:50,speed:90", "static,lightning-rod"),
        PokemonEntity(26, "raichu", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/26.png", "electric", 8, 300, "hp:60,attack:90,defense:55,special-attack:90,special-defense:80,speed:110", "static,lightning-rod"),
        PokemonEntity(94, "gengar", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/94.png", "ghost,poison", 15, 405, "hp:60,attack:65,defense:60,special-attack:130,special-defense:75,speed:110", "cursed-body"),
        PokemonEntity(133, "eevee", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/133.png", "normal", 3, 65, "hp:55,attack:55,defense:50,special-attack:45,special-defense:65,speed:55", "run-away,adaptability"),
        PokemonEntity(143, "snorlax", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/143.png", "normal", 21, 4600, "hp:160,attack:110,defense:65,special-attack:65,special-defense:110,speed:30", "immunity,thick-fat"),
        PokemonEntity(149, "dragonite", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/149.png", "dragon,flying", 22, 2100, "hp:91,attack:134,defense:95,special-attack:100,special-defense:100,speed:80", "inner-focus,multiscale"),
        PokemonEntity(150, "mewtwo", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/150.png", "psychic", 20, 1220, "hp:106,attack:110,defense:90,special-attack:154,special-defense:90,speed:130", "pressure,unnerve"),
        PokemonEntity(151, "mew", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/151.png", "psychic", 4, 40, "hp:100,attack:100,defense:100,special-attack:100,special-defense:100,speed:100", "synchronize"),
        PokemonEntity(175, "togepi", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/175.png", "fairy", 3, 15, "hp:35,attack:20,defense:65,special-attack:40,special-defense:65,speed:20", "hustle,serene-grace"),
        PokemonEntity(448, "lucario", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/448.png", "fighting,steel", 12, 540, "hp:70,attack:110,defense:70,special-attack:115,special-defense:70,speed:90", "steadfast,inner-focus")
    )

    suspend fun loadPokemon(limit: Int = 60, offset: Int = 0): List<PokemonEntity> {
        val cached = dao.getAll()
        if (cached.isEmpty()) {
            dao.insertAll(fallbackPokemons)
        }
        return try {
            val response = api.getPokemonList(limit = limit.coerceIn(1, 100), offset = offset.coerceAtLeast(0))
            val fresh = coroutineScope {
                val semaphore = Semaphore(5)
                response.results.map { item ->
                    async {
                        semaphore.withPermit {
                            runCatching {
                            val p = api.getPokemon(item.name)
                            PokemonEntity(
                                id = p.id,
                                name = p.name,
                                image = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/${p.id}.png",
                                types = p.types.joinToString(",") { it.type.name },
                                height = p.height,
                                weight = p.weight,
                                stats = p.stats.joinToString(",") { "${it.stat.name}:${it.base_stat}" },
                                abilities = p.abilities.joinToString(",") { it.ability.name }
                            )
                            }.getOrNull()
                        }
                    }
                }.awaitAll().filterNotNull()
            }
            if (fresh.isNotEmpty()) {
                dao.insertAll(fresh)
                val all = dao.getAll()
                (all + fresh + fallbackPokemons).associateBy { it.id }.values.sortedBy { it.id }
            } else {
                val current = dao.getAll()
                if (current.isNotEmpty()) current else fallbackPokemons
            }
        } catch (e: Exception) {
            val current = dao.getAll()
            if (current.isNotEmpty()) current else fallbackPokemons
        }
    }

    suspend fun loadPokemonList(limit: Int = 80, offset: Int = 0): List<Pokemon> {
        return loadPokemon(limit, offset).map { it.toDomain() }
    }

    suspend fun evolutionNames(name: String): List<String> {
        return getEvolutionChain(name).map { it.name }
    }

    suspend fun getPokemonDetail(nameOrId: String): PokemonDetail {
        val entity = try {
            val p = api.getPokemon(nameOrId.lowercase())
            PokemonEntity(
                id = p.id,
                name = p.name,
                image = p.sprites.front_default ?: "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${p.id}.png",
                types = p.types.joinToString(",") { it.type.name },
                height = p.height,
                weight = p.weight,
                stats = p.stats.joinToString(",") { "${it.stat.name}:${it.base_stat}" },
                abilities = p.abilities.joinToString(",") { it.ability.name }
            ).also { dao.insert(it) }
        } catch (e: Exception) {
            dao.getAll().firstOrNull { it.name.equals(nameOrId, true) || it.id.toString() == nameOrId }
                ?: throw e
        }

        val pokemon = entity.toDomain()
        val statsMap = pokemon.statsMap
        val evoChain = runCatching { getEvolutionChain(pokemon.name) }.getOrDefault(emptyList())

        return PokemonDetail(
            pokemon = pokemon,
            baseExperience = statsMap["base_experience"] ?: 64,
            hp = statsMap["hp"] ?: 45,
            attack = statsMap["attack"] ?: 49,
            defense = statsMap["defense"] ?: 49,
            specialAttack = statsMap["special-attack"] ?: 65,
            specialDefense = statsMap["special-defense"] ?: 65,
            speed = statsMap["speed"] ?: 45,
            evolutionChain = evoChain
        )
    }

    suspend fun getEvolutionChain(pokemonName: String): List<EvolutionNode> {
        val species = api.getSpecies(pokemonName.lowercase())
        val chainId = species.evolution_chain.url.trimEnd('/').substringAfterLast('/').toInt()
        val chainRoot = api.getEvolution(chainId).chain

        val nodes = mutableListOf<EvolutionNode>()
        fun traverse(node: ChainLinkDto) {
            val speciesName = node.species.name
            val speciesId = node.species.url.trimEnd('/').substringAfterLast('/').toInt()
            val imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$speciesId.png"
            nodes.add(EvolutionNode(speciesId = speciesId, name = speciesName, imageUrl = imageUrl))
            node.evolves_to.forEach { traverse(it) }
        }
        traverse(chainRoot)
        return nodes
    }

    // Favorites Room Flow
    fun observeFavoriteIds(): Flow<Set<Int>> = dao.observeFavoriteIds().map { it.toSet() }

    suspend fun toggleFavorite(pokemonId: Int) {
        val favs = dao.getFavoriteIds()
        if (favs.contains(pokemonId)) {
            dao.removeFavorite(pokemonId)
        } else {
            dao.addFavorite(FavoriteEntity(pokemonId = pokemonId))
        }
    }

    // Team Room Flow
    fun observeTeamIds(): Flow<List<Int>> = dao.observeTeamIds()

    suspend fun addTeamMember(pokemonId: Int): Boolean {
        val current = dao.getTeamIds()
        if (current.contains(pokemonId) || current.size >= Constants.MAX_TEAM_SIZE) {
            return false
        }
        dao.addTeamMember(TeamEntity(pokemonId = pokemonId, slotOrder = current.size))
        return true
    }

    suspend fun removeTeamMember(pokemonId: Int) {
        dao.removeTeamMember(pokemonId)
    }

    fun PokemonEntity.toDomain(): Pokemon {
        val statsMap = stats.split(",")
            .mapNotNull { line ->
                val parts = line.split(":")
                if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: 0) else null
            }.toMap()

        return Pokemon(
            id = id,
            name = name,
            imageUrl = image,
            types = types.split(",").filter { it.isNotBlank() },
            height = height,
            weight = weight,
            statsMap = statsMap,
            abilities = abilities.split(",").filter { it.isNotBlank() }
        )
    }
}
