package com.example.pokeverse.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CatchingPokemon
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent

/**
 * Pokémon суретін бірнеше дереккөзден кезекпен жүктейді.
 * Негізгі сурет ашылмаса, стандартты sprite сілтемелерін тексереді.
 */
@Composable
fun PokemonImage(
    imageUrl: String?,
    pokemonId: Int? = null,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    val id = remember(imageUrl, pokemonId) {
        pokemonId ?: Regex("/(\\\\d+)\\\\.png(?:$|[?])")
            .find(imageUrl.orEmpty())?.groupValues?.getOrNull(1)?.toIntOrNull()
    }

    val imageSources = remember(imageUrl, id) {
        buildList {
            if (!imageUrl.isNullOrBlank()) add(imageUrl)
            if (id != null) {
                add("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png")
                add("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/home/$id.png")
                add("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png")
            }
        }.distinct()
    }

    var sourceIndex by remember(imageUrl, id) { mutableIntStateOf(0) }

    if (imageSources.isEmpty() || sourceIndex >= imageSources.size) {
        Box(
            modifier = modifier
                .background(Color(0xFF20263E), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CatchingPokemon,
                contentDescription = contentDescription ?: "Pokémon суреті жоқ",
                tint = Color(0xFFFFC107),
                modifier = Modifier.fillMaxSize(0.55f)
            )
        }
    } else {
        SubcomposeAsyncImage(
            model = imageSources[sourceIndex],
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            loading = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF20263E)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CatchingPokemon,
                        contentDescription = null,
                        tint = Color(0xFF777777),
                        modifier = Modifier.fillMaxSize(0.45f)
                    )
                }
            },
            error = {
                // Келесі дереккөзге ауысу.
                androidx.compose.runtime.LaunchedEffect(sourceIndex, imageSources.size) {
                    if (sourceIndex < imageSources.lastIndex) {
                        sourceIndex++
                    } else {
                        sourceIndex = imageSources.size
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF20263E)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CatchingPokemon,
                        contentDescription = contentDescription ?: "Сурет жүктелмеді",
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.fillMaxSize(0.55f)
                    )
                }
            },
            success = { SubcomposeAsyncImageContent() }
        )
    }
}
