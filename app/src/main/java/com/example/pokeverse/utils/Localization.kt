package com.example.pokeverse.utils

fun pokemonTypeName(type: String): String = when (type.lowercase()) {
    "normal" -> "Қалыпты"
    "fire" -> "От"
    "water" -> "Су"
    "electric" -> "Электр"
    "grass" -> "Өсімдік"
    "ice" -> "Мұз"
    "fighting" -> "Жауынгерлік"
    "poison" -> "Улы"
    "ground" -> "Жер"
    "flying" -> "Ұшатын"
    "psychic" -> "Психикалық"
    "bug" -> "Жәндік"
    "rock" -> "Тас"
    "ghost" -> "Елес"
    "dragon" -> "Айдаһар"
    "dark" -> "Қараңғы"
    "steel" -> "Болат"
    "fairy" -> "Пері"
    else -> type.replaceFirstChar { it.uppercase() }
}

fun pokemonStatName(stat: String): String = when (stat.lowercase()) {
    "hp" -> "Денсаулық"
    "attack" -> "Шабуыл"
    "defense" -> "Қорғаныс"
    "special-attack" -> "Арнайы шабуыл"
    "special-defense" -> "Арнайы қорғаныс"
    "speed" -> "Жылдамдық"
    else -> stat.replace("-", " ").replaceFirstChar { it.uppercase() }
}
