package com.example.bonapp.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.bonapp.RecipeViewModel
import com.example.bonapp.data.Recipe
import java.io.File

/** r == null -> nova receita; senão edição. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditScreen(nav: NavController, r: Recipe?, vm: RecipeViewModel) {
    val ctx = LocalContext.current
    var name by remember { mutableStateOf(r?.name ?: "") }
    var minutes by remember { mutableStateOf(r?.minutes?.toString() ?: "") }
    var difficulty by remember { mutableStateOf(r?.difficulty ?: "Fácil") }
    var category by remember { mutableStateOf(r?.category ?: CATEGORIES.first().first) }
    var imagePath by remember { mutableStateOf(r?.imagePath) }
    val ingredients = remember { mutableStateListOf<String>().apply { r?.ingredients?.lines()?.filter { it.isNotBlank() }?.let(::addAll) } }
    val steps = remember { mutableStateListOf<String>().apply { r?.steps?.lines()?.filter { it.isNotBlank() }?.let(::addAll) } }
    var newIngredient by remember { mutableStateOf("") }
    var newStep by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }
    var minError by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        uri ?: return@rememberLauncherForActivityResult
        // copia para o armazenamento interno para a foto não se perder
        val file = File(ctx.filesDir, "img_${System.currentTimeMillis()}.jpg")
        ctx.contentResolver.openInputStream(uri)?.use { i -> file.outputStream().use { o -> i.copyTo(o) } }
        imagePath = file.absolutePath
    }

    fun save() {
        nameError = if (name.isBlank()) "Informe o nome da receita" else null
        val min = minutes.toIntOrNull()
        minError = if (min == null || min <= 0) "Informe o tempo em minutos" else null
        if (nameError != null || minError != null) return
        if (ingredients.isEmpty()) {
            Toast.makeText(ctx, "Adicione pelo menos um ingrediente", Toast.LENGTH_SHORT).show(); return
        }
        vm.save(Recipe(
            id = r?.id ?: 0, name = name.trim(), minutes = min!!, difficulty = difficulty, category = category,
            ingredients = ingredients.joinToString("\n"), steps = steps.joinToString("\n"),
            imagePath = imagePath, favorite = r?.favorite ?: false
        )) {
            Toast.makeText(ctx, "Receita salva!", Toast.LENGTH_SHORT).show()
            nav.popBackStack()
        }
    }

    Column(Modifier.fillMaxSize()) {
        TopBar(if (r == null) "Nova Receita" else "Editar Receita", nav)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {

            Box(Modifier.fillMaxWidth().height(160.dp).clickable {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }) {
                RecipeImage(imagePath, Modifier.fillMaxSize())
                Icon(Icons.Filled.CameraAlt, "Escolher foto", Modifier.align(Alignment.BottomEnd).padding(10.dp), tint = Terracotta)
            }
            OutlinedTextField(name, { name = it; nameError = null }, Modifier.fillMaxWidth(),
                label = { Text("Nome da receita*") }, isError = nameError != null,
                supportingText = { nameError?.let { Text(it) } }, singleLine = true)
            OutlinedTextField(minutes, { minutes = it.filter(Char::isDigit); minError = null }, Modifier.fillMaxWidth(),
                label = { Text("Tempo de preparo (min)*") }, isError = minError != null,
                supportingText = { minError?.let { Text(it) } }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))

            Text("Dificuldade*")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Fácil", "Média", "Difícil").forEach {
                    FilterChip(difficulty == it, { difficulty = it }, label = { Text(it) })
                }
            }
            Text("Categoria")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CATEGORIES.forEach { (c, _) -> FilterChip(category == c, { category = c }, label = { Text(c) }) }
            }

            Text("Ingredientes", fontFamily = Serif, fontSize = 22.sp)
            ingredients.forEachIndexed { i, text ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text, Modifier.weight(1f), fontSize = 14.sp)
                    IconButton({ ingredients.removeAt(i) }) { Icon(Icons.Filled.Delete, "Remover", tint = Terracotta) }
                }
            }
            AddRow(newIngredient, { newIngredient = it }, "Adicionar ingrediente") {
                if (newIngredient.isNotBlank()) { ingredients.add(newIngredient.trim()); newIngredient = "" }
            }

            Text("Modo de preparo", fontFamily = Serif, fontSize = 22.sp)
            steps.forEachIndexed { i, text ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${i + 1}. $text", Modifier.weight(1f), fontSize = 14.sp)
                    IconButton({ steps.removeAt(i) }) { Icon(Icons.Filled.Delete, "Remover", tint = Terracotta) }
                }
            }
            AddRow(newStep, { newStep = it }, "Adicionar passo") {
                if (newStep.isNotBlank()) { steps.add(newStep.trim()); newStep = "" }
            }
            Spacer(Modifier.height(8.dp))
        }
        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton({ nav.popBackStack() }) { Icon(Icons.Filled.Close, null); Text(" Cancelar") }
            Button(::save) { Icon(Icons.Filled.Save, null); Text(" Salvar") }
        }
    }
}

@Composable
private fun AddRow(value: String, onChange: (String) -> Unit, label: String, onAdd: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(value, onChange, Modifier.weight(1f), label = { Text(label) }, singleLine = true)
        IconButton(onAdd) { Icon(Icons.Filled.AddCircle, "Adicionar", tint = Green) }
    }
}
