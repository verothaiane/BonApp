package com.example.bonapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "recipe")
data class Recipe(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val minutes: Int,
    val difficulty: String,      // Fácil | Média | Difícil
    val category: String,        // Massas, Carnes, ...
    val ingredients: String,     // um por linha
    val steps: String,           // um por linha
    val imagePath: String? = null,
    val favorite: Boolean = false
)

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipe ORDER BY id DESC")
    fun all(): Flow<List<Recipe>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(recipe: Recipe): Long

    @Delete
    suspend fun delete(recipe: Recipe)

    @Query("UPDATE recipe SET favorite = NOT favorite WHERE id = :id")
    suspend fun toggleFavorite(id: Int)
}

@Database(entities = [Recipe::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): RecipeDao

    companion object {
        @Volatile private var instance: AppDatabase? = null
        fun get(context: android.content.Context): AppDatabase =
            instance ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "bonapp.db")
                    .build().also { instance = it }
            }
    }
}
