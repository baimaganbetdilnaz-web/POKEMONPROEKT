package com.example.pokeverse.presentation.missions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Task
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pokeverse.domain.model.Mission
import com.example.pokeverse.presentation.theme.NeonPink
import com.example.pokeverse.presentation.theme.NeonYellow
import com.example.pokeverse.presentation.theme.PanelDark

@Composable
fun MissionsScreen() {
    var missions by remember {
        mutableStateOf(
            listOf(
                Mission("m1", "Покедекс зерттеушісі", "3 Pokémon профилін ашып қараңыз", 3, 3, 50, isCompleted = true, isClaimed = false),
                Mission("m2", "Команда құрушы", "Командаңа кемінде 2 Pokémon қос", 2, 2, 75, isCompleted = true, isClaimed = false),
                Mission("m3", "Викторина шебері", "Викторинадан 20-дан астам ұпай жинаңыз", 1, 1, 100, isCompleted = true, isClaimed = false),
                Mission("m4", "Арена чемпионы", "Шайқас аренасында 1 жеңіске жетіңіз", 0, 1, 150, isCompleted = false, isClaimed = false)
            )
        )
    }

    var totalXp by remember { mutableIntStateOf(125) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Task, contentDescription = null, tint = NeonYellow, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "КҮНДЕЛІКТІ МИССИЯЛАР МЕН ЖЕТІСТІКТЕР",
                color = NeonYellow,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black
            )
        }
        Text(
            text = "Тапсырмаларды орындап, XP жинаңыз және деңгейіңізді көтеріңіз!",
            color = Color.LightGray,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = PanelDark),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Жинаған Жалпы XP", color = Color.Gray, fontSize = 13.sp)
                    Text("$totalXp XP", color = NeonYellow, fontWeight = FontWeight.Black, fontSize = 24.sp)
                }
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = NeonPink, modifier = Modifier.size(40.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(missions) { mission ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = PanelDark),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(mission.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("+${mission.rewardXp} XP", color = NeonYellow, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(mission.description, color = Color.Gray, fontSize = 13.sp)

                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { (mission.currentProgress.toFloat() / mission.target.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = NeonYellow,
                            trackColor = Color(0xFF232B45)
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Прогресс: ${mission.currentProgress}/${mission.target}",
                                color = Color.LightGray,
                                fontSize = 12.sp
                            )

                            if (mission.isClaimed) {
                                Text("Алынды ✓", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            } else if (mission.isCompleted) {
                                Button(
                                    onClick = {
                                        missions = missions.map {
                                            if (it.id == mission.id) it.copy(isClaimed = true) else it
                                        }
                                        totalXp += mission.rewardXp
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonYellow),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("СЫЙЛЫҚТЫ АЛУ", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            } else {
                                Text("Орындалуда...", color = NeonPink, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
