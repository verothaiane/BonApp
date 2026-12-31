package com.example.bonapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.bonapp.data.Recipe
import java.io.File

val Serif = FontFamily.Serif

@Composable
fun TopBar(title: String, nav: NavController, trailing: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = Green) }
        Text(title, fontFamily = Serif, fontSize = 26.sp, modifier = Modifier.weight(1f).padding(start = 8.dp))
        trailing()
    }
}

@Composable
fun RecipeImage(path: String?, modifier: Modifier) {
    if (path != null && File(path).exists()) {
        AsyncImage(File(path), null, modifier.clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
    } else {
        Box(modifier.clip(RoundedCornerShape(12.dp)).background(Beige), contentAlignment = Alignment.Center) {
            Text("🍲", fontSize = 32.sp)
        }
    }
}

@Composable
fun HeartButton(fav: Boolean, onClick: () -> Unit) {
    IconButton(onClick) {
        Icon(
            if (fav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            "Favoritar", tint = Terracotta
        )
    }
}

@Composable
fun InfoChip(text: String) {
    Text(text, Modifier.clip(CircleShape).background(Green).padding(horizontal = 12.dp, vertical = 4.dp),
        color = androidx.compose.ui.graphics.Color.White, fontSize = 13.sp)
}

/** Card em grade usado em Favoritos e na Home */
@Composable
fun RecipeCard(r: Recipe, width: Dp, onFav: () -> Unit, onClick: () -> Unit) {
    Column(
        Modifier.width(width).clip(RoundedCornerShape(12.dp)).background(Beige).clickable(onClick = onClick)
    ) {
        Box {
            RecipeImage(r.imagePath, Modifier.fillMaxWidth().height(110.dp))
            Box(Modifier.align(Alignment.TopEnd)) { HeartButton(r.favorite, onFav) }
        }
        Column(Modifier.padding(10.dp)) {
            Text(r.name, fontSize = 14.sp, maxLines = 2)
            Text("⏱ ${r.minutes} min · ${r.difficulty}", fontSize = 12.sp, color = Green)
        }
    }
}

/** Linha usada na busca */
@Composable
fun RecipeRow(r: Recipe, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Beige)
            .clickable(onClick = onClick).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RecipeImage(r.imagePath, Modifier.size(72.dp))
        Column(Modifier.padding(start = 12.dp)) {
            Text(r.name, fontFamily = Serif, fontSize = 17.sp)
            Text("⏱ ${r.minutes} min", fontSize = 13.sp, color = Green)
        }
    }
}
