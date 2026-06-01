package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "prompts")
data class Prompt(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val title: String,
    val content: String,
    val categoryName: String,
    val tagsString: String = "", // Comma-separated tags, e.g., "Blog,SEO"
    val notes: String = "",
    val aiTool: String = "Generic", // "ChatGPT", "Gemini", "Claude", etc.
    val isFavorite: Boolean = false,
    val copyCount: Int = 0,
    val shareCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: String = "Synced" // "Synced", "Syncing", "Offline"
) {
    val tagsList: List<String>
        get() = if (tagsString.isBlank()) emptyList() else tagsString.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val iconName: String, // e.g. "School", "Code", "Create", "Work"
    val colorHex: String, // e.g. "#673AB7"
    val isCustom: Boolean = false
)

@Dao
interface PromptDao {
    @Query("SELECT * FROM prompts WHERE userId = :userId ORDER BY updatedAt DESC")
    fun getAllPrompts(userId: String): Flow<List<Prompt>>

    @Query("SELECT * FROM prompts WHERE id = :id AND userId = :userId")
    suspend fun getPromptById(id: Int, userId: String): Prompt?

    @Query("SELECT * FROM prompts WHERE isFavorite = 1 AND userId = :userId ORDER BY updatedAt DESC")
    fun getFavoritePrompts(userId: String): Flow<List<Prompt>>

    @Query("SELECT * FROM prompts WHERE categoryName = :categoryName AND userId = :userId ORDER BY updatedAt DESC")
    fun getPromptsByCategory(categoryName: String, userId: String): Flow<List<Prompt>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrompt(prompt: Prompt): Long

    @Update
    suspend fun updatePrompt(prompt: Prompt)

    @Delete
    suspend fun deletePrompt(prompt: Prompt)

    @Query("DELETE FROM prompts WHERE id = :id AND userId = :userId")
    suspend fun deletePromptById(id: Int, userId: String)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY id ASC")
    fun getAllCategories(): Flow<List<Category>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: Category): Long

    @Update
    suspend fun updateCategory(category: Category)

    @Delete
    suspend fun deleteCategory(category: Category)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteCategoryById(id: Int)

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun getCategoryCount(): Int
}

@Database(entities = [Prompt::class, Category::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun promptDao(): PromptDao
    abstract fun categoryDao(): CategoryDao
}
