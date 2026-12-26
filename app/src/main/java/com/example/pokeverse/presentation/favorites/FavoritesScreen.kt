package com.example.pokeverse.presentation.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pokeverse.data.local.PokemonEntity
import com.example.pokeverse.presentation.components.PokemonImage
import com.example.pokeverse.presentation.theme.NeonPink
import com.example.pokeverse.presentation.theme.NeonYellow
import com.example.pokeverse.presentation.theme.PanelDark
import com.example.pokeverse.ui.PokeUiState
import com.example.pokeverse.ui.PokeViewModel
import com.example.pokeverse.utils.pokemonTypeName

@Composable
fun FavoritesScreen(
    state: PokeUiState,
    vm: PokeViewModel
) {
    val favPokemonList = state.pokemon.filter { state.favorites.contains(it.id) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Favorite, contentDescription = null, tint = NeonPink, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "ТАҢДАУЛЫ POKÉMON-ДАР",
                color = NeonYellow,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black
            )
        }
        Text(
            text = "Сақталғандар саны: ${favPokemonList.size}",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (favPokemonList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Таңдаулы Pokémon-дар әлі қосылмаған.\nПокедекстен 💖 түймесін басыңыз!",
                    color = Color.Gray,
                    fontSize = 16.sp
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(favPokemonList, key = { it.id }) { p ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PanelDark),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { vm.select(p) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PokemonImage(
                                imageUrl = p.image,
                                pokemonId = p.id,
                                contentDescription = p.name,
                                modifier = Modifier.size(70.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "#${p.id.toString().padStart(3, '0')} ${p.name.replaceFirstChar { it.uppercase() }}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = p.types.split(",").joinToString(" • ") { pokemonTypeName(it) },
                                    color = NeonYellow,
                                    fontSize = 13.sp
                                )
                            }
                            IconButton(onClick = { vm.toggleFavorite(p) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Өшіру", tint = NeonPink)
                            }
                        }
                    }
                }
            }
        }
    }
}
