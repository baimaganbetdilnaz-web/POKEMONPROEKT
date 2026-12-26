package com.example.pokeverse.domain.model

data class Pokemon(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val types: List<String>,
    val height: Int,
    val weight: Int,
    val statsMap: Map<String, Int>,
    val abilities: List<String>
) {
    val formattedId: String get() = "#" + id.toString().padStart(3, '0')
    val capitalizedName: String get() = name.replaceFirstChar { it.uppercase() }
    val heightMeters: Double get() = height / 10.0
    val weightKg: Double get() = weight / 10.0
    val totalStats: Int get() = statsMap.values.sum()
}

data class PokemonDetail(
    val pokemon: Pokemon,
    val baseExperience: Int,
    val hp: Int,
    val attack: Int,
    val defense: Int,
    val specialAttack: Int,
    val specialDefense: Int,
    val speed: Int,
    val evolutionChain: List<EvolutionNode> = emptyList()
)

data class EvolutionNode(
    val speciesId: Int,
    val name: String,
    val imageUrl: String?,
    val minLevel: Int? = null
) {
    val capitalizedName: String get() = name.replaceFirstChar { it.uppercase() }
}
