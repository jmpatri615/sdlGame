package com.kitcheninventory.data.repository

import com.kitcheninventory.data.local.dao.RecipeDao
import com.kitcheninventory.data.local.database.toDomain
import com.kitcheninventory.data.local.database.toEntity
import com.kitcheninventory.domain.model.Recipe
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecipeRepository @Inject constructor(
    private val recipeDao: RecipeDao
) {
    fun getAllRecipes(): Flow<List<Recipe>> =
        recipeDao.getAllRecipes().map { recipes -> recipes.map { it.toDomain() } }

    fun searchRecipes(query: String): Flow<List<Recipe>> =
        recipeDao.searchRecipes(query).map { recipes -> recipes.map { it.toDomain() } }

    fun getRecipesByDiet(dietTag: String): Flow<List<Recipe>> =
        recipeDao.getRecipesByDiet(dietTag).map { recipes -> recipes.map { it.toDomain() } }

    fun getFavoriteRecipes(): Flow<List<Recipe>> =
        recipeDao.getFavoriteRecipes().map { recipes -> recipes.map { it.toDomain() } }

    suspend fun getRecipeById(id: Long): Recipe? =
        recipeDao.getRecipeById(id)?.toDomain()

    suspend fun addRecipe(recipe: Recipe): Long =
        recipeDao.insertRecipe(recipe.toEntity())

    suspend fun addRecipes(recipes: List<Recipe>) =
        recipeDao.insertRecipes(recipes.map { it.toEntity() })

    suspend fun updateRecipe(recipe: Recipe) =
        recipeDao.updateRecipe(recipe.toEntity())

    suspend fun deleteRecipe(recipe: Recipe) =
        recipeDao.deleteRecipe(recipe.toEntity())

    suspend fun toggleFavorite(recipe: Recipe) {
        recipeDao.updateRecipe(recipe.copy(isFavorite = !recipe.isFavorite).toEntity())
    }
}
