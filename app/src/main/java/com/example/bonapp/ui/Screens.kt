package com.example.bonapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.bonapp.RecipeViewModel
import com.example.bonapp.data.Recipe
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import com.example.bonapp.R

val CATEGORIES = listOf(
    "Massas" to "🍝", "Carnes" to "🥩", "Outros" to "🍽️",
    "Sobremesas" to "🧁", "Sopas" to "🍜", "Bebidas" to "🧃"
)

// ---------- INÍCIO ----------
@Composable
fun HomeScreen(nav: NavController, recipes: List<Recipe>, vm: RecipeViewModel) {
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Image(painterResource(R.drawable.logo), "Bon App", Modifier.height(90.dp)) }
        item {
            Row(Modifier.fillMaxWidth().clip(CircleShape).background(Beige)
                .clickable { nav.navigate("search") }.padding(16.dp)) {
                Icon(Icons.Filled.Search, null, tint = Green)
                Text("  Buscar receitas...", color = Green, fontSize = 14.sp)
            }
        }
        item { SectionTitle("Minhas receitas") { nav.navigate("search") } }
        item {
            if (recipes.isEmpty()) Text("Nenhuma receita ainda. Toque no + para criar a primeira!", color = Green)
            else LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                items(recipes.take(6)) { r ->
                    RecipeCard(r, 170.dp, { vm.toggleFavorite(r.id) }) { nav.navigate("detail/${r.id}") }
                }
            }
        }
        item { SectionTitle("Categorias") { nav.navigate("categories") } }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CATEGORIES.take(3).forEach { (name, emoji) ->
                    CategoryTile(name, emoji, Modifier.weight(1f).height(90.dp)) { nav.navigate("search?cat=$name") }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String, onSeeAll: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text, fontFamily = Serif, fontSize = 17.sp)
        Text("Ver todas →", fontSize = 12.sp, modifier = Modifier.clickable(onClick = onSeeAll))
    }
}

@Composable
private fun CategoryTile(name: String, emoji: String, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(Beige).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(emoji, fontSize = 30.sp)
        Text(name, fontSize = 14.sp, color = Green)
    }
}

// ---------- CATEGORIAS ----------
@Composable
fun CategoriesScreen(nav: NavController) {
    Column(Modifier.fillMaxSize()) {
        TopBar("Categorias", nav)
        LazyVerticalGrid(GridCells.Fixed(2), contentPadding = PaddingValues(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(CATEGORIES) { (name, emoji) ->
                CategoryTile(name, emoji, Modifier.fillMaxWidth().height(140.dp)) { nav.navigate("search?cat=$name") }
            }
        }
    }
}

// ---------- BUSCAR (também filtra por categoria) ----------
@Composable
fun SearchScreen(nav: NavController, recipes: List<Recipe>, category: String) {
    var query by remember { mutableStateOf("") }
    val result = recipes.filter {
        it.name.contains(query, ignoreCase = true) && (category.isEmpty() || it.category == category)
    }
    Column(Modifier.fillMaxSize()) {
        TopBar(if (category.isEmpty()) "Buscar" else category, nav)
        OutlinedTextField(
            query, { query = it }, Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            placeholder = { Text("Buscar receitas...") }, singleLine = true, shape = CircleShape,
            leadingIcon = { Icon(Icons.Filled.Search, null) }
        )
        Text("Receitas encontradas", Modifier.padding(20.dp), fontFamily = Serif)
        if (result.isEmpty()) Text("Nenhuma receita encontrada.", Modifier.padding(horizontal = 20.dp), color = Green)
        LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(result) { r -> RecipeRow(r) { nav.navigate("detail/${r.id}") } }
        }
    }
}

// ---------- FAVORITOS ----------
@Composable
fun FavoritesScreen(nav: NavController, favs: List<Recipe>, vm: RecipeViewModel) {
    Column(Modifier.fillMaxSize()) {
        TopBar("Favoritos", nav)
        if (favs.isEmpty()) Text("Você ainda não favoritou nenhuma receita.", Modifier.padding(20.dp), color = Green)
        LazyVerticalGrid(GridCells.Fixed(2), contentPadding = PaddingValues(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(favs) { r -> RecipeCard(r, Dp.Unspecified, { vm.toggleFavorite(r.id) }) { nav.navigate("detail/${r.id}") } }
        }
    }
}

// ---------- DETALHE ----------
@Composable
fun DetailScreen(nav: NavController, r: Recipe?, vm: RecipeViewModel) {
    if (r == null) { LaunchedEffect(Unit) { nav.popBackStack() }; return }
    var confirmDelete by remember { mutableStateOf(false) }
    val checked = remember { mutableStateMapOf<Int, Boolean>() }

    Column(Modifier.fillMaxSize()) {
        TopBar(r.name, nav) { HeartButton(r.favorite) { vm.toggleFavorite(r.id) } }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { RecipeImage(r.imagePath, Modifier.fillMaxWidth().height(200.dp)) }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    InfoChip("⏱ ${r.minutes} min"); InfoChip("${r.difficulty} · ${r.category}")
                }
            }
            item { Text("Ingredientes", fontFamily = Serif, fontSize = 24.sp) }
            items(r.ingredients.lines().filter { it.isNotBlank() }.withIndex().toList()) { (i, text) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked[i] == true, { checked[i] = it })
                    Text(text, fontSize = 14.sp)
                }
            }
            item { Text("Modo de preparo", fontFamily = Serif, fontSize = 24.sp) }
            items(r.steps.lines().filter { it.isNotBlank() }.withIndex().toList()) { (i, text) ->
                Row {
                    Text("${i + 1}", Modifier.clip(CircleShape).background(Terracotta).padding(horizontal = 8.dp, vertical = 2.dp), color = Color.White)
                    Text(text, Modifier.padding(start = 10.dp), fontSize = 14.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton({ nav.navigate("edit/${r.id}") }) { Icon(Icons.Filled.Edit, null); Text(" Editar") }
            Button({ confirmDelete = true }, colors = ButtonDefaults.buttonColors(containerColor = Terracotta)) {
                Icon(Icons.Filled.Delete, null); Text(" Excluir")
            }
        }
    }
    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text("Excluir receita?") },
        text = { Text("\"${r.name}\" será removida permanentemente.") },
        confirmButton = { TextButton({ confirmDelete = false; vm.delete(r) { nav.popBackStack() } }) { Text("Excluir") } },
        dismissButton = { TextButton({ confirmDelete = false }) { Text("Cancelar") } }
    )
}
