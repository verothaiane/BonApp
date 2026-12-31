package com.example.bonapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.bonapp.RecipeViewModel

private val mainRoutes = listOf("home", "categories", "favorites", "search?cat={cat}")

@Composable
fun BonAppRoot() {
    val nav = rememberNavController()
    val vm: RecipeViewModel = viewModel()
    val recipes by vm.recipes.collectAsState()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route

    Scaffold(
        containerColor = Cream,
        bottomBar = { if (route in mainRoutes) BottomBar(nav, route) }
    ) { padding ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") { HomeScreen(nav, recipes, vm) }
            composable("categories") { CategoriesScreen(nav) }
            composable("favorites") { FavoritesScreen(nav, recipes.filter { it.favorite }, vm) }
            composable(
                "search?cat={cat}",
                arguments = listOf(navArgument("cat") { type = NavType.StringType; defaultValue = "" })
            ) { SearchScreen(nav, recipes, it.arguments?.getString("cat").orEmpty()) }
            composable("detail/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) {
                val id = it.arguments!!.getInt("id")
                DetailScreen(nav, recipes.find { r -> r.id == id }, vm)
            }
            composable("edit/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) {
                val id = it.arguments!!.getInt("id")
                EditScreen(nav, recipes.find { r -> r.id == id }, vm)
            }
        }
    }
}

@Composable
private fun BottomBar(nav: NavController, current: String?) {
    Surface(color = Color.White, shadowElevation = 8.dp) {
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem("Início", Icons.Filled.Home, current == "home") { go(nav, "home") }
            NavItem("Categorias", Icons.Filled.GridView, current == "categories") { go(nav, "categories") }
            FilledIconButton(
                onClick = { nav.navigate("edit/0") },
                modifier = Modifier.size(56.dp), shape = CircleShape
            ) { Icon(Icons.Filled.Add, "Nova receita") }
            NavItem("Favoritos", Icons.Outlined.FavoriteBorder, current == "favorites") { go(nav, "favorites") }
            NavItem("Buscar", Icons.Filled.Search, current?.startsWith("search") == true) { go(nav, "search") }
        }
    }
}

private fun go(nav: NavController, route: String) = nav.navigate(route) {
    popUpTo("home"); launchSingleTop = true
}

@Composable
private fun NavItem(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val color = if (selected) Green else Terracotta.copy(alpha = .8f)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick) { Icon(icon, label, tint = color) }
        Text(label, fontSize = 11.sp, color = color)
    }
}
