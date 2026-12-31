package com.example.bonapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bonapp.data.AppDatabase
import com.example.bonapp.data.Recipe
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecipeViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).dao()

    val recipes = dao.all().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun save(recipe: Recipe, onDone: () -> Unit = {}) = viewModelScope.launch {
        dao.upsert(recipe); onDone()
    }
    fun delete(recipe: Recipe, onDone: () -> Unit = {}) = viewModelScope.launch {
        dao.delete(recipe); onDone()
    }
    fun toggleFavorite(id: Int) = viewModelScope.launch { dao.toggleFavorite(id) }
}
