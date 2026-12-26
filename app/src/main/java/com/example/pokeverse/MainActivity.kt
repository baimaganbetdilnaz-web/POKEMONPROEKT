package com.example.pokeverse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pokeverse.data.local.PokemonEntity
import com.example.pokeverse.navigation.AppNavGraph
import com.example.pokeverse.presentation.auth.AuthViewModel
import com.example.pokeverse.presentation.comparison.ComparisonScreen
import com.example.pokeverse.presentation.favorites.FavoritesScreen
import com.example.pokeverse.presentation.missions.MissionsScreen
import com.example.pokeverse.presentation.components.PokemonImage
import com.example.pokeverse.presentation.theme.PokeVerseTheme
import com.example.pokeverse.ui.PokeUiState
import com.example.pokeverse.ui.PokeViewModel
import com.example.pokeverse.utils.pokemonTypeName
import com.example.pokeverse.utils.pokemonStatName

private val Bg = Color(0xFF090B16)
private val Panel = Color(0xFF171B2D)
private val Neon = Color(0xFFFFD447)
private val Pink = Color(0xFFFF5577)
private val Muted = Color(0xFF9AA3BD)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            PokeVerseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PokeVerseAppRoot()
                }
            }
        }
    }
}

@Composable
fun PokeVerseAppRoot(
    authVm: AuthViewModel = viewModel(),
    pokeVm: PokeViewModel = viewModel()
) {
    AppNavGraph(authVm = authVm) {
        PokeVerseMainContent(pokeVm = pokeVm, authVm = authVm)
    }
}

@Composable
fun PokeVerseMainContent(
    pokeVm: PokeViewModel,
    authVm: AuthViewModel
) {
    val state by pokeVm.state.collectAsState()
    val authState by authVm.uiState.collectAsState()
    var page by remember { mutableStateOf("Басты бет") }
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Барлығы") }
    var question by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var quizDone by remember { mutableStateOf(false) }
    var battleHp by remember { mutableIntStateOf(100) }
    var enemyHp by remember { mutableIntStateOf(100) }
    var battleMessage by remember { mutableStateOf("Жекпе-жекке дайынсың ба?") }

    Scaffold(
        containerColor = Bg,
        bottomBar = {
            NavigationBar(containerColor = Panel, contentColor = Color.White) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("Басты бет", "Покедекс", "Команда", "Ойындар", "Профиль").forEach { item ->
                        val icon = when (item) {
                            "Басты бет" -> Icons.Default.Home
                            "Покедекс" -> Icons.Default.Search
                            "Команда" -> Icons.Default.Groups
                            "Ойындар" -> Icons.Default.SportsEsports
                            else -> Icons.Default.Person
                        }
                        val selected = page == item ||
                            (page == "Таңдаулы" && item == "Команда") ||
                            (page == "Салыстыру" && item == "Покедекс") ||
                            (page == "Миссиялар" && item == "Профиль")

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { page = item }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(icon, contentDescription = item, tint = if (selected) Neon else Muted)
                            Text(
                                item,
                                maxLines = 1,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) Neon else Muted
                            )
                        }
                    }
                }
            }
        }
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .background(Brush.verticalGradient(listOf(Bg, Color(0xFF11152A))))
        ) {
            Header(onRefresh = pokeVm::refresh)
            state.notice?.let { notice ->
                Text(
                    text = notice,
                    color = Neon,
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth().clickable { pokeVm.clearNotice() }.padding(horizontal = 18.dp, vertical = 4.dp)
                )
            }
            when (page) {
                "Басты бет" -> HomeScreen(state, authState.userName, onGo = { page = it }, onRefresh = pokeVm::refresh)
                "Покедекс" -> PokedexScreen(state, search, { search = it }, filter, { filter = it }, pokeVm, onGoToCompare = { page = "Салыстыру" })
                "Команда" -> TeamScreen(state, pokeVm, onGoToCompare = { page = "Салыстыру" })
                "Таңдаулы" -> FavoritesScreen(state, pokeVm)
                "Салыстыру" -> ComparisonScreen(state)
                "Ойындар" -> GamesScreen(state, pokeVm, question, { question = it }, score, { score = it }, quizDone, { quizDone = it }, battleHp, { battleHp = it }, enemyHp, { enemyHp = it }, battleMessage, { battleMessage = it })
                "Миссиялар" -> MissionsScreen()
                else -> ProfileScreen(state, authState.userName, authState.userEmail, authState.isGuest, onLogout = { authVm.logout() }, onGo = { page = it })
            }
        }
    }
    if (state.selected != null) DetailDialog(state, pokeVm, onDismiss = pokeVm::closeSelected)
}

@Composable
private fun Header(onRefresh: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("POKÉVERSE", color = Neon, fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineSmall)
            Text("ӨЗ ӘЛЕМІҢДІ ЖИНА", color = Muted, style = MaterialTheme.typography.labelSmall, letterSpacing = 2.sp)
        }
        IconButton(onClick = onRefresh) { Icon(Icons.Default.Refresh, "Жаңарту", tint = Neon) }
    }
}

@Composable
private fun HomeScreen(state: PokeUiState, trainerName: String, onGo: (String) -> Unit, onRefresh: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(26.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("ҚОШ КЕЛДІҢ, $trainerName!", color = Neon, style = MaterialTheme.typography.labelLarge)
                    Text("Өз командаңды құр.\nАңызға айнал!", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(12.dp))
                    Text("PokéAPI деректері • Offline кэш • Эволюциялар", color = Muted)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { onGo("Покедекс") }, colors = ButtonDefaults.buttonColors(containerColor = Neon)) {
                        Text("ПОКЕДЕКСКЕ ӨТУ", color = Bg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("КАТАЛОГ", state.pokemon.size.toString(), Modifier.weight(1f))
                StatTile("КОМАНДА", "${state.team.size}/6", Modifier.weight(1f))
                StatTile("ТАҢДАУЛЫ", state.favorites.size.toString(), Modifier.weight(1f))
            }
        }
        item { Text("Жылдам бөлімдер", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge) }
        item { FeatureRow("⚔", "Шайқас аренасы", "Өз Pokémon-ыңмен шайқас", onGo, "Ойындар") }
        item { FeatureRow("🧠", "Білім викторинасы", "Pokémon туралы біліміңді тексер", onGo, "Ойындар") }
        item { FeatureRow("📊", "Статистиканы салыстыру", "Кейіпкерлерді салыстыр", onGo, "Салыстыру") }
        item { FeatureRow("🏆", "Жетістіктер мен Миссиялар", "Тапсырмаларды орында", onGo, "Миссиялар") }
        if (state.loading) item { LinearProgressIndicator(Modifier.fillMaxWidth(), color = Neon) }
        state.error?.let { item { Text(it, color = Pink) } }
        item { OutlinedButton(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) { Text("ДЕРЕКТЕРДІ ЖАҢАРТУ") } }
    }
}

@Composable
private fun StatTile(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text(title, color = Muted, style = MaterialTheme.typography.labelSmall)
            Text(value, color = Neon, fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Composable
private fun FeatureRow(emoji: String, title: String, desc: String, go: (String) -> Unit, page: String) {
    Card(
        Modifier
            .fillMaxWidth()
            .clickable { go(page) },
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold)
                Text(desc, color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Neon)
        }
    }
}

@Composable
private fun PokedexScreen(
    state: PokeUiState,
    search: String,
    onSearch: (String) -> Unit,
    filter: String,
    onFilter: (String) -> Unit,
    vm: PokeViewModel,
    onGoToCompare: () -> Unit
) {
    val types = listOf(
        "Барлығы", "normal", "fire", "water", "electric", "grass", "ice",
        "fighting", "poison", "ground", "flying", "psychic", "bug", "rock",
        "ghost", "dragon", "dark", "steel", "fairy"
    )
    val shown = state.pokemon.filter {
        it.name.contains(search, true) && (filter == "Барлығы" || it.types.split(",").contains(filter))
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = onSearch,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                placeholder = { Text("Pokémon іздеу...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true
            )
            IconButton(
                onClick = onGoToCompare,
                modifier = Modifier.background(Panel, shape = RoundedCornerShape(12.dp))
            ) {
                Icon(Icons.Default.CompareArrows, contentDescription = "Салыстыру", tint = Neon)
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            items(types) { t ->
                FilterChip(
                    selected = filter == t,
                    onClick = { onFilter(t) },
                    label = { Text(if (t == "Барлығы") t else pokemonTypeName(t)) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        if (state.loading && state.pokemon.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = Neon) }
        } else if (shown.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.error ?: "Pokémon табылмады", color = Muted, textAlign = TextAlign.Center)
                    if (state.error != null) {
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = vm::refresh, colors = ButtonDefaults.buttonColors(containerColor = Neon)) {
                            Text("ҚАЙТА ЖҮКТЕУ", color = Bg)
                        }
                    }
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(shown, key = { it.id }) { p ->
                    PokemonRow(
                        p = p,
                        favorite = state.favorites.contains(p.id),
                        open = { vm.select(p) },
                        fav = { vm.toggleFavorite(p) },
                        add = { vm.addTeam(p) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PokemonRow(p: PokemonEntity, favorite: Boolean, open: () -> Unit, fav: () -> Unit, add: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { open() }
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PokemonImage(imageUrl = p.image, pokemonId = p.id, contentDescription = p.name, modifier = Modifier.size(76.dp))
            Column(Modifier.weight(1f)) {
                Text("#${p.id.toString().padStart(3, '0')} ${p.name.replaceFirstChar { it.uppercase() }}", color = Color.White, fontWeight = FontWeight.Bold)
                Text(p.types.split(",").joinToString(" • ") { pokemonTypeName(it) }, color = Neon, style = MaterialTheme.typography.bodySmall)
                Text("Бойы: ${p.height / 10.0} м • Салмағы: ${p.weight / 10.0} кг", color = Muted, style = MaterialTheme.typography.labelSmall)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = fav) {
                    Icon(if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "Таңдаулы", tint = Pink)
                }
                IconButton(onClick = add) {
                    Icon(Icons.Default.AddCircle, "Командаға қосу", tint = Neon)
                }
            }
        }
    }
}

@Composable
fun PokeballGraphic(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Top half (Red)
        drawArc(
            color = Color(0xFFE53935),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            size = Size(size.width, size.height)
        )
        // Bottom half (Cream/White)
        drawArc(
            color = Color(0xFFF5F5F5),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            size = Size(size.width, size.height)
        )
        // Middle black line
        drawLine(
            color = Color(0xFF1E1E1E),
            start = Offset(0f, center.y),
            end = Offset(size.width, center.y),
            strokeWidth = radius * 0.16f
        )
        // Outer black circle border
        drawCircle(
            color = Color(0xFF1E1E1E),
            radius = radius - (radius * 0.05f),
            style = Stroke(width = radius * 0.1f)
        )
        // Center button outer black circle
        drawCircle(
            color = Color(0xFF1E1E1E),
            radius = radius * 0.32f,
            center = center
        )
        // Center button inner white circle
        drawCircle(
            color = Color.White,
            radius = radius * 0.22f,
            center = center
        )
        // Center button inner ring
        drawCircle(
            color = Color(0xFFFFB300),
            radius = radius * 0.12f,
            center = center
        )
    }
}

fun pokemonDescription(name: String): String {
    return when (name.lowercase()) {
        "pikachu" -> "When several of these POKÉMON gather, their electricity could build and cause lightning storms."
        "bulbasaur" -> "There is a plant seed on its back right from the day this POKÉMON is born. The seed slowly grows larger."
        "charmander" -> "The flame that burns at the tip of its tail is an indication of its emotions. The flame wavers when Charmander is enjoying itself."
        "squirtle" -> "Squirtle's shell is not merely used for protection. The shell's rounded shape and the grooves on its surface help minimize resistance in water."
        "charizard" -> "It spits fire that is hot enough to melt boulders. It may cause forest fires by blowing flames unintentionally."
        "mewtwo" -> "Its DNA was almost the same as Mew's. However, its size and disposition were vastly different."
        "snorlax" -> "Its stomach is so strong that it can even eat moldy or rotten food without any stomach ache."
        "eevee" -> "It has the ability to alter the composition of its body to suit its surrounding environment."
        "togepi" -> "A proverb claims that happiness will come to anyone who can make a sleeping Togepi stand up."
        "lucario" -> "By catching the aura emanating from others, it can read their thoughts and movements."
        "gengar" -> "To steal the life of its target, it slips into the prey's shadow and silently waits for an opportunity."
        "dragonite" -> "It is said to make its home somewhere in the sea. It guides drowned and shipwrecked crews to safety."
        else -> "Жұмбақ әрі қуатты Pokémon кейіпкері. Табиғаттың тылсым күштерін меңгерген."
    }
}

@Composable
private fun DetailDialog(state: PokeUiState, vm: PokeViewModel, onDismiss: () -> Unit) {
    val p = state.selected ?: return

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF181310),
            border = BorderStroke(1.dp, Color(0xFF423423))
        ) {
            Box(Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .background(Color(0xFF152238), CircleShape)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            PokemonImage(
                                imageUrl = p.image,
                                pokemonId = p.id,
                                contentDescription = p.name,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "POKÉDEX №${p.id.toString().padStart(3, '0')}",
                                color = Color(0xFFA0907A),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                p.name.replaceFirstChar { it.uppercase() },
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold
                            )

                            Spacer(Modifier.height(4.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                p.types.split(",").forEach { typeStr ->
                                    Surface(
                                        color = Color(0xFFFFC107),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            pokemonTypeName(typeStr).uppercase(),
                                            color = Color.Black,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))

                            Text(
                                pokemonDescription(p.name),
                                color = Color(0xFFC0B09A),
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(
                                "Бойы: ${p.height / 10.0} м · Салмағы: ${p.weight / 10.0} кг",
                                color = Color(0xFFE0D0BA),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )

                            Text(
                                "Қабілеттері: ${p.abilities.replace(",", ", ")}",
                                color = Color(0xFFC0B09A),
                                fontSize = 11.sp
                            )

                            Spacer(Modifier.height(10.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { vm.addTeam(p) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text("+ Командаға қосу", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                val isFav = state.favorites.contains(p.id)
                                OutlinedButton(
                                    onClick = { vm.toggleFavorite(p) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0xFFFFB300)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isFav) Color(0xFF322612) else Color.Transparent,
                                        contentColor = Color(0xFFFFB300)
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(if (isFav) "♥ Таңдаулыда" else "♥ Таңдаулы", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    HorizontalDivider(color = Color(0xFF2E241A), thickness = 1.dp)
                    Spacer(Modifier.height(16.dp))

                    Text("Негізгі статистика", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))

                    val statsPairs = remember(p.stats) {
                        p.stats.split(",").mapNotNull { line ->
                            val parts = line.split(":")
                            if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: 0) else null
                        }
                    }

                    val leftStats = statsPairs.take(3)
                    val rightStats = statsPairs.drop(3)

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            leftStats.forEach { (statKey, statVal) ->
                                StatBarItem(label = pokemonStatName(statKey), value = statVal)
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            rightStats.forEach { (statKey, statVal) ->
                                StatBarItem(label = pokemonStatName(statKey), value = statVal)
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    HorizontalDivider(color = Color(0xFF2E241A), thickness = 1.dp)
                    Spacer(Modifier.height(16.dp))

                    Text("Эволюция тармағы", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Суретті басып, сол Покемонның мәліметін ашуға болады.", color = Color(0xFF8A7A66), fontSize = 11.sp)
                    Spacer(Modifier.height(14.dp))

                    val evoList = remember(p.id, p.name, state.evolutionNodes) {
                        if (state.evolutionNodes.size >= 2) {
                            state.evolutionNodes.map { node ->
                                val matchingEntity = state.pokemon.firstOrNull { it.name.equals(node.name, true) || it.id == node.speciesId }
                                Triple(
                                    node.speciesId,
                                    node.capitalizedName,
                                    matchingEntity?.image ?: node.imageUrl ?: "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/${node.speciesId}.png"
                                )
                            }
                        } else {
                            listOf(
                                Triple(p.id, p.name.replaceFirstChar { it.uppercase() }, p.image)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        evoList.forEachIndexed { index, (evoId, evoName, evoImg) ->
                            val isCurrent = evoId == p.id || evoName.equals(p.name, true)

                            Card(
                                modifier = Modifier
                                    .width(160.dp)
                                    .clickable {
                                        val matching = state.pokemon.firstOrNull { it.id == evoId || it.name.equals(evoName, true) }
                                        if (matching != null) {
                                            vm.select(matching)
                                        }
                                    },
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF221A15)),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, if (isCurrent) Color(0xFFFFB300) else Color(0xFF382A1D))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    PokemonImage(
                                        imageUrl = evoImg,
                                        pokemonId = evoId,
                                        contentDescription = evoName,
                                        modifier = Modifier.size(64.dp)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        evoName,
                                        color = if (isCurrent) Color(0xFFFFB300) else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        "#${evoId.toString().padStart(3, '0')}",
                                        color = Color(0xFF8A7A66),
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            if (index < evoList.size - 1) {
                                Box(
                                    modifier = Modifier
                                        .padding(vertical = 4.dp)
                                        .width(2.dp)
                                        .height(18.dp)
                                        .background(Color(0xFF5A4835))
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(Color(0xFF28201B), CircleShape)
                        .size(32.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Жабу", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun StatBarItem(label: String, value: Int) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Color(0xFFB0A08A), fontSize = 11.sp)
            Text(value.toString(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { (value / 150f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = Color(0xFFFFB300),
            trackColor = Color(0xFF2C221A),
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
private fun TeamScreen(state: PokeUiState, vm: PokeViewModel, onGoToCompare: () -> Unit) {
    var subTab by remember { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TabRow(
            selectedTabIndex = subTab,
            containerColor = Panel,
            contentColor = Neon
        ) {
            Tab(selected = subTab == 0, onClick = { subTab = 0 }) {
                Text("👥 Команда (${state.team.size}/6)", modifier = Modifier.padding(10.dp), fontWeight = FontWeight.Bold)
            }
            Tab(selected = subTab == 1, onClick = { subTab = 1 }) {
                Text("⭐ Таңдаулылар (${state.favorites.size})", modifier = Modifier.padding(10.dp), fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(12.dp))

        if (subTab == 0) {
            if (state.team.isEmpty()) {
                Text("Покедекстен Pokémon қосыңыз.", color = Muted)
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f, fill = false)) {
                items(state.team, key = { it.id }) { p ->
                    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                        Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            PokemonImage(imageUrl = p.image, pokemonId = p.id, contentDescription = p.name, modifier = Modifier.size(65.dp))
                            Column(Modifier.weight(1f)) {
                                Text(p.name.replaceFirstChar { it.uppercase() }, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(p.types.split(",").joinToString(" • ") { pokemonTypeName(it) }, color = Neon)
                            }
                            TextButton(onClick = { vm.removeTeam(p) }) { Text("ӨШІРУ", color = Pink) }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            val totals = state.team.sumOf { p -> p.stats.split(",").sumOf { it.substringAfter(":").toIntOrNull() ?: 0 } }
            Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                Column(Modifier.padding(14.dp)) {
                    Text("КОМАНДАНЫҢ ЖАЛПЫ КҮШІ", color = Muted, fontSize = 12.sp)
                    Text(totals.toString(), color = Neon, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                }
            }
            if (state.team.size >= 2) {
                Spacer(Modifier.height(10.dp))
                Button(onClick = onGoToCompare, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Neon)) {
                    Text("POKÉMON-ДАРДЫ САЛЫСТЫРУ ➔", color = Bg, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            FavoritesScreen(state = state, vm = vm)
        }
    }
}

private data class QuizItem(
    val title: String,
    val imageUrl: String,
    val options: List<String>,
    val correctIndex: Int
)

@Composable
private fun GamesScreen(
    state: PokeUiState,
    pokeVm: PokeViewModel,
    question: Int,
    setQuestion: (Int) -> Unit,
    score: Int,
    setScore: (Int) -> Unit,
    done: Boolean,
    setDone: (Boolean) -> Unit,
    hp: Int,
    setHp: (Int) -> Unit,
    enemy: Int,
    setEnemy: (Int) -> Unit,
    message: String,
    setMessage: (String) -> Unit
) {
    var eggClicks by remember { mutableIntStateOf(0) }
    var selectedTab by remember { mutableIntStateOf(0) }

    val quizList = remember {
        listOf(
            QuizItem(
                "Суретте қай Pokémon көрсетілген?",
                "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/25.png",
                listOf("Pikachu", "Raichu", "Pichu"),
                0
            ),
            QuizItem(
                "Бұл аңызға айналған отты Pokémon-ның аты кім?",
                "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/6.png",
                listOf("Charizard", "Moltres", "Arcanine"),
                0
            ),
            QuizItem(
                "Бұл мықты Pokémon-ның аты кім?",
                "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/150.png",
                listOf("Mewtwo", "Mew", "Alakazam"),
                0
            ),
            QuizItem(
                "Суреттегі Pokémon-ның типі (түрі) қандай?",
                "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/1.png",
                listOf("Grass & Poison", "Fire & Dragon", "Water & Ice"),
                0
            ),
            QuizItem(
                "Бұл алып Pokémon-ның атын тап:",
                "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/143.png",
                listOf("Snorlax", "Slaking", "Gengar"),
                0
            )
        )
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Panel,
            contentColor = Neon
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text("🧠 Викторина", modifier = Modifier.padding(10.dp), fontWeight = FontWeight.Bold)
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text("🎁 Сыйлық", modifier = Modifier.padding(10.dp), fontWeight = FontWeight.Bold)
            }
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) {
                Text("⚔ Шайқас", modifier = Modifier.padding(10.dp), fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(14.dp))

        when (selectedTab) {
            0 -> {
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🧠 СУРЕТТІ БІЛІМ ВИКТОРИНАСЫ", color = Neon, fontWeight = FontWeight.Black)
                        Spacer(Modifier.height(8.dp))
                        if (!done) {
                            val current = quizList[question.coerceIn(0, quizList.size - 1)]
                            Text("${question + 1}/${quizList.size} сұрақ • Ұпай: $score", color = Muted)
                            Spacer(Modifier.height(10.dp))

                            PokemonImage(
                                imageUrl = current.imageUrl,
                                contentDescription = "Quiz Image",
                                modifier = Modifier
                                    .size(140.dp)
                                    .background(Color(0xFF0F1222), shape = RoundedCornerShape(16.dp))
                                    .padding(8.dp)
                            )

                            Spacer(Modifier.height(10.dp))
                            Text(current.title, color = Color.White, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(12.dp))

                            current.options.forEachIndexed { index, option ->
                                OutlinedButton(
                                    onClick = {
                                        if (index == current.correctIndex) setScore(score + 10)
                                        if (question + 1 >= quizList.size) setDone(true) else setQuestion(question + 1)
                                    },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                ) {
                                    Text(option, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Text("🎉 Викторина аяқталды!", color = Neon, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text("Нәтижеңіз: $score / ${quizList.size * 10} ұпай", color = Color.White, fontSize = 18.sp)
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = { setQuestion(0); setScore(0); setDone(false) },
                                colors = ButtonDefaults.buttonColors(containerColor = Neon)
                            ) {
                                Text("ҚАЙТА ОЙНАУ", color = Bg, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            1 -> {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = tween(400)) + scaleIn(initialScale = 0.92f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF14100E)),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color(0xFF4A3820))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "КҮТІЛМЕГЕН СЫЙЛЫҚ",
                                color = Color(0xFF8A7A6A),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "ҚҰПИЯ ПОКЕМОН",
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Покеболды ашып, бүгінгі кездейсоқ Покемоныңды тап.",
                                color = Color(0xFFB0A08A),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )

                            Spacer(Modifier.height(20.dp))

                            // Glowing Pokéball Center Container with Shaking Animation
                            val infiniteTransition = rememberInfiniteTransition(label = "pokeball_shake")
                            val shakeRotation by infiniteTransition.animateFloat(
                                initialValue = -12f,
                                targetValue = 12f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(100, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "shake"
                            )
                            val pokeballModifier = if (state.isHatchingEgg) {
                                Modifier.size(80.dp).graphicsLayer(rotationZ = shakeRotation, scaleX = 1.1f, scaleY = 1.1f)
                            } else {
                                Modifier.size(80.dp)
                            }

                            Box(
                                modifier = Modifier
                                    .size(220.dp)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                Color(0x66FF8F00),
                                                Color(0x33E53935),
                                                Color.Transparent
                                            )
                                        ),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(modifier = pokeballModifier, contentAlignment = Alignment.Center) {
                                        PokeballGraphic(modifier = Modifier.fillMaxSize())
                                    }

                                    Spacer(Modifier.height(8.dp))

                                    Text(
                                        "СЕНІ ҚАНДАЙ ПОКЕМОН КҮТІП ТҰР?",
                                        color = Color(0xFFFFB300),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        if (state.isHatchingEgg) "Покебол ашылуда..." else "Құпияны ашуға дайынсың ба?",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "Төмендегі батырманы бас.",
                                        color = Color(0xFF8A7A6A),
                                        fontSize = 10.sp
                                    )

                                    Spacer(Modifier.height(10.dp))

                                    Button(
                                        onClick = {
                                            if (!state.isHatchingEgg) pokeVm.hatchEgg()
                                        },
                                        enabled = !state.isHatchingEgg,
                                        shape = RoundedCornerShape(20.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                        contentPadding = PaddingValues()
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(Color(0xFFE53935), Color(0xFFFF9800))
                                                    ),
                                                    shape = RoundedCornerShape(20.dp)
                                                )
                                                .padding(horizontal = 20.dp, vertical = 9.dp)
                                        ) {
                                            Text(
                                                if (state.isHatchingEgg) "АШУДЫҢ ҮСТІНДЕ..." else "ПОКЕБОЛДЫ АШУ ➔",
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))
                            HorizontalDivider(color = Color(0xFF2E241A), thickness = 1.dp)
                            Spacer(Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("© 2026 POKÉVERSE", color = Color(0xFF6A5A4A), fontSize = 9.sp)
                                Text("Pokémon деректері PokéAPI арқылы алынады.", color = Color(0xFF8A7A6A), fontSize = 9.sp)
                            }
                        }
                    }
                }

                state.hatchedPokemon?.let { hatched ->
                    AlertDialog(
                        onDismissRequest = { pokeVm.clearHatched() },
                        containerColor = Panel,
                        title = {
                            Text("🎉 Құпия Покемон Ашылды!", color = Neon, fontWeight = FontWeight.Bold)
                        },
                        text = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                PokemonImage(
                                    imageUrl = hatched.image,
                                    pokemonId = hatched.id,
                                    contentDescription = hatched.name,
                                    modifier = Modifier.size(130.dp)
                                )
                                Spacer(Modifier.height(12.dp))
                                Text(hatched.name.replaceFirstChar { it.uppercase() }, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                                Spacer(Modifier.height(4.dp))
                                Text("Типтері: ${hatched.types}", color = Muted, fontSize = 14.sp)
                                Spacer(Modifier.height(8.dp))
                                Text("Бұл сирек Pokémon сіздің жинағыңызға қосылды!", color = Color(0xFFB0A08A), fontSize = 12.sp, textAlign = TextAlign.Center)
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    pokeVm.addTeam(hatched)
                                    pokeVm.clearHatched()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Neon)
                            ) {
                                Text("Командаға қосу", color = Bg, fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            OutlinedButton(onClick = { pokeVm.clearHatched() }) {
                                Text("Жабу", color = Color.White)
                            }
                        }
                    )
                }
            }
            else -> {
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("⚔ ШАЙҚАС АРЕНАСЫ", color = Pink, fontWeight = FontWeight.Black)
                        Spacer(Modifier.height(8.dp))
                        val myPokemon = state.team.firstOrNull() ?: state.pokemon.firstOrNull()
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                myPokemon?.let { PokemonImage(imageUrl = it.image, pokemonId = it.id, contentDescription = it.name, modifier = Modifier.size(60.dp)) }
                                Text("Сенің Pokémon-ың", color = Neon, fontSize = 12.sp)
                            }
                            Text("VS", color = Pink, fontWeight = FontWeight.Black, fontSize = 24.sp)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                val enemyPoke = state.pokemon.lastOrNull()
                                enemyPoke?.let { PokemonImage(imageUrl = it.image, pokemonId = it.id, contentDescription = it.name, modifier = Modifier.size(60.dp)) }
                                Text("Қарсылас", color = Pink, fontSize = 12.sp)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Сенің HP: $hp / 100", color = Color.White)
                        LinearProgressIndicator(progress = { hp / 100f }, color = Neon, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        Text("Қарсылас HP: $enemy / 100", color = Color.White)
                        LinearProgressIndicator(progress = { enemy / 100f }, color = Pink, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        Text(message, color = Muted, fontSize = 13.sp)
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (hp > 0 && enemy > 0) {
                                        setEnemy((enemy - 20).coerceAtLeast(0))
                                        setHp((hp - 12).coerceAtLeast(0))
                                        setMessage("Соққы жасалды! Қарсыласқа 20 зиян, саған 12 зиян.")
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("ШАБУЫЛ") }
                            OutlinedButton(
                                onClick = {
                                    setHp(100)
                                    setEnemy(100)
                                    setMessage("Жаңа шайқас басталды!")
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("ҚАЙТА БАСТАУ") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(
    state: PokeUiState,
    trainerName: String,
    userEmail: String?,
    isGuest: Boolean,
    onLogout: () -> Unit,
    onGo: (String) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("ЖАТТЫҚТЫРУШЫ ПРОФИЛІ", color = Neon, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(trainerName.uppercase(), color = Color.White, style = MaterialTheme.typography.titleLarge)
                    Surface(
                        color = if (isGuest) Color(0xFFFF9800) else Color(0xFF4CAF50),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isGuest) "Қонақ" else "Тіркелген",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                userEmail?.takeIf { it.isNotBlank() }?.let { Text(it, color = Muted, style = MaterialTheme.typography.bodySmall) }
                Spacer(Modifier.height(6.dp))
                Text("Деңгей: 1 • XP: 125", color = Neon)
                Text("Команда: ${state.team.size}/6 • Таңдаулы: ${state.favorites.size}", color = Muted)
            }
        }
        FeatureRow("⭐", "Таңдаулылар", "Сақталған Pokémon: ${state.favorites.size}", onGo, "Таңдаулы")
        FeatureRow("👥", "Менің командам", "Командаңды басқар", onGo, "Команда")
        FeatureRow("🏆", "Миссиялар мен Жетістіктер", "Орындалған тапсырмалар", onGo, "Миссиялар")

        Spacer(Modifier.weight(1f))

        if (isGuest) {
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Neon)
            ) {
                Text("ТІРКЕЛУ / КІРУ", color = Bg, fontWeight = FontWeight.Bold)
            }
        } else {
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Pink)
            ) {
                Text("ЖҮЙЕДЕН ШЫҒУ (LOGOUT)", fontWeight = FontWeight.Bold)
            }
        }
    }
}
