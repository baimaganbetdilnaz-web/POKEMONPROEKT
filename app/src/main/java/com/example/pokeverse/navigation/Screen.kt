package com.example.pokeverse.navigation

sealed class Screen(val route: String, val titleKazakh: String) {
    object Welcome : Screen("welcome", "Қош келдіңіз")
    object Login : Screen("login", "Кіру")
    object Register : Screen("register", "Тіркелу")
    object Main : Screen("main", "Басты")
}

sealed class BottomTab(val route: String, val title: String) {
    object Home : BottomTab("home", "Басты бет")
    object Pokedex : BottomTab("pokedex", "Покедекс")
    object Team : BottomTab("team", "Команда")
    object Favorites : BottomTab("favorites", "Таңдаулы")
    object Comparison : BottomTab("comparison", "Салыстыру")
    object Games : BottomTab("games", "Ойындар")
    object Missions : BottomTab("missions", "Миссиялар")
    object Profile : BottomTab("profile", "Профиль")
}
