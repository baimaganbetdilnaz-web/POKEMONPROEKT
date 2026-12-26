package com.example.pokeverse.presentation.comparison

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pokeverse.data.local.PokemonEntity
import com.example.pokeverse.presentation.components.PokemonImage
import com.example.pokeverse.presentation.theme.ElectricBlue
import com.example.pokeverse.presentation.theme.NeonPink
import com.example.pokeverse.presentation.theme.NeonYellow
import com.example.pokeverse.presentation.theme.PanelDark
import com.example.pokeverse.ui.PokeUiState
import com.example.pokeverse.utils.pokemonTypeName
import com.example.pokeverse.utils.pokemonStatName

@Composable
fun ComparisonScreen(state: PokeUiState) {
    var selectedFirst by remember(state.pokemon) { mutableStateOf<PokemonEntity?>(state.pokemon.getOrNull(0)) }
    var selectedSecond by remember(state.pokemon) { mutableStateOf<PokemonEntity?>(state.pokemon.getOrNull(1)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CompareArrows, contentDescription = null, tint = NeonYellow, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "СТАТИСТИКАНЫ САЛЫСТЫРУ",
                color = NeonYellow,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black
            )
        }
        Text(
            text = "Екі Pokémon-ды таңдап, базалық сипаттамаларын салыстырыңыз",
            color = Color.LightGray,
            fontSize = 13.sp
        )

        if (state.pokemon.isEmpty()) {
            Spacer(modifier = Modifier.height(18.dp))
            Text("Салыстыру үшін алдымен Покедекс деректерін жүктеңіз.", color = Color.LightGray)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(text = "1-ші Pokémon-ды таңдаңыз:", color = NeonYellow, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.pokemon.take(20)) { p ->
                FilterChip(
                    selected = selectedFirst?.id == p.id,
                    onClick = { selectedFirst = p },
                    label = { Text(p.name.replaceFirstChar { it.uppercase() }) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(text = "2-ші Pokémon-ды таңдаңыз:", color = NeonPink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.pokemon.take(20)) { p ->
                FilterChip(
                    selected = selectedSecond?.id == p.id,
                    onClick = { selectedSecond = p },
                    label = { Text(p.name.replaceFirstChar { it.uppercase() }) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val p1 = selectedFirst
        val p2 = selectedSecond

        if (p1 != null && p2 != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = PanelDark),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            PokemonImage(imageUrl = p1.image, pokemonId = p1.id, contentDescription = p1.name, modifier = Modifier.size(90.dp))
                            Text(p1.name.replaceFirstChar { it.uppercase() }, color = NeonYellow, fontWeight = FontWeight.Bold)
                            Text(p1.types.split(",").joinToString(" • ") { pokemonTypeName(it) }, color = Color.Gray, fontSize = 12.sp)
                        }

                        Text("VS", color = NeonPink, fontWeight = FontWeight.Black, fontSize = 24.sp)

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            PokemonImage(imageUrl = p2.image, pokemonId = p2.id, contentDescription = p2.name, modifier = Modifier.size(90.dp))
                            Text(p2.name.replaceFirstChar { it.uppercase() }, color = ElectricBlue, fontWeight = FontWeight.Bold)
                            Text(p2.types.split(",").joinToString(" • ") { pokemonTypeName(it) }, color = Color.Gray, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    val stats1 = parseStats(p1.stats)
                    val stats2 = parseStats(p2.stats)

                    val allKeys = (stats1.keys + stats2.keys).distinct()

                    allKeys.forEach { statKey ->
                        val val1 = stats1[statKey] ?: 0
                        val val2 = stats2[statKey] ?: 0

                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "$val1", color = NeonYellow, fontWeight = FontWeight.Bold)
                                Text(text = pokemonStatName(statKey).uppercase(), color = Color.White, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                                Text(text = "$val2", color = ElectricBlue, fontWeight = FontWeight.Bold)
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .background(Color(0xFF20263E), RoundedCornerShape(5.dp))
                            ) {
                                val total = (val1 + val2).coerceAtLeast(1)
                                Box(
                                    modifier = Modifier
                                        .weight((val1.toFloat() / total).coerceAtLeast(0.01f))
                                        .fillMaxHeight()
                                        .background(NeonYellow, RoundedCornerShape(topStart = 5.dp, bottomStart = 5.dp))
                                )
                                Box(
                                    modifier = Modifier
                                        .weight((val2.toFloat() / total).coerceAtLeast(0.01f))
                                        .fillMaxHeight()
                                        .background(ElectricBlue, RoundedCornerShape(topEnd = 5.dp, bottomEnd = 5.dp))
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val sum1 = stats1.values.sum()
                    val sum2 = stats2.values.sum()

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF101424)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Жалпы күш: $sum1", color = NeonYellow, fontWeight = FontWeight.Bold)
                            Text("Жалпы күш: $sum2", color = ElectricBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun parseStats(raw: String): Map<String, Int> {
    return raw.split(",")
        .mapNotNull {
            val parts = it.split(":")
            if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: 0) else null
        }
        .toMap()
}
