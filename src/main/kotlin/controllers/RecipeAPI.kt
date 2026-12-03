package ie.setu.controllers

import ie.setu.models.Recipe
import ie.setu.models.RecipeIngredient
import ie.setu.persistence.Serializer
import ie.setu.utils.isValidRecipe
import ie.setu.utils.isValidRecipeQuantity

/**
 * Manages recipes and their relationships
 * with ingredients and potions.
 */
class RecipeAPI(
    private val ingredientAPI: IngredientAPI,
    private val potionAPI: PotionAPI,
    private val serializer: Serializer? = null,
) {
    private var recipes = ArrayList<Recipe>()
    private var lastId = 0

    private fun getId(): Int = lastId++

    private fun formatRecipe(recipe: Recipe): String =
        "${recipe.id}: ${recipe.name} | " +
            "Potion ID: ${recipe.potionId} | " +
            "Ingredients: ${recipe.ingredients.size}"

    fun add(recipe: Recipe): Boolean {
        if (!isValidRecipe(recipe) ||
            !potionAPI.isValidId(recipe.potionId) ||
            !recipe.ingredients.all { ingredient ->
                ingredientAPI.isValidId(ingredient.ingredientId)
            }
        ) {
            return false
        }

        recipe.id = getId()
        return recipes.add(recipe)
    }

    fun numberOfRecipes(): Int = recipes.size

    fun listAllRecipes(): String =
        if (recipes.isEmpty()) {
            "No recipes stored"
        } else {
            recipes.joinToString("\n") { recipe ->
                formatRecipe(recipe)
            }
        }

    fun findRecipe(id: Int): Recipe? = recipes.find { recipe -> recipe.id == id }

    fun isValidId(id: Int): Boolean = recipes.any { recipe -> recipe.id == id }

    fun searchByName(searchString: String): String =
        recipes
            .filter { recipe ->
                recipe.name.contains(searchString, ignoreCase = true)
            }.joinToString("\n") { recipe ->
                formatRecipe(recipe)
            }.ifEmpty { "No matching recipes found" }

    /**
     * Adds an ingredient and its required quantity to a recipe.
     */
    fun addIngredient(
        recipeId: Int,
        ingredientId: Int,
        quantity: Int,
    ): Boolean {
        val recipe = findRecipe(recipeId)

        if (recipe == null ||
            !isValidRecipeQuantity(quantity) ||
            !ingredientAPI.isValidId(ingredientId)
        ) {
            return false
        }

        if (recipe.ingredients.any { ingredient ->
                ingredient.ingredientId == ingredientId
            }
        ) {
            return false
        }

        return recipe.ingredients.add(
            RecipeIngredient(ingredientId, quantity),
        )
    }

    fun updateIngredientQuantity(
        recipeId: Int,
        ingredientId: Int,
        quantity: Int,
    ): Boolean {
        val recipe = findRecipe(recipeId)

        if (recipe == null || !isValidRecipeQuantity(quantity)) {
            return false
        }

        val foundIngredient =
            recipe.ingredients.find { ingredient ->
                ingredient.ingredientId == ingredientId
            }

        if (foundIngredient != null) {
            foundIngredient.quantity = quantity
            return true
        }

        return false
    }

    fun removeIngredient(
        recipeId: Int,
        ingredientId: Int,
    ): Boolean {
        val recipe = findRecipe(recipeId)

        if (recipe == null) {
            return false
        }

        return recipe.ingredients.removeIf { ingredient ->
            ingredient.ingredientId == ingredientId
        }
    }

    fun update(
        id: Int,
        recipe: Recipe,
    ): Boolean {
        if (!isValidRecipe(recipe) ||
            !potionAPI.isValidId(recipe.potionId)
        ) {
            return false
        }

        val foundRecipe = findRecipe(id)

        if (foundRecipe != null) {
            foundRecipe.name = recipe.name
            foundRecipe.potionId = recipe.potionId
            foundRecipe.description = recipe.description

            return true
        }

        return false
    }

    fun delete(id: Int): Boolean =
        recipes.removeIf { recipe ->
            recipe.id == id
        }

    fun isIngredientUsed(ingredientId: Int): Boolean =
        recipes.any { recipe ->
            recipe.ingredients.any { ingredient ->
                ingredient.ingredientId == ingredientId
            }
        }

    fun isPotionUsed(potionId: Int): Boolean =
        recipes.any { recipe ->
            recipe.potionId == potionId
        }

    fun store() {
        serializer?.write(recipes)
    }

    fun load() {
        if (serializer != null) {
            val loadedRecipes =
                serializer.read(Array<Recipe>::class.java)

            require(
                loadedRecipes.all { recipe ->
                    isValidRecipe(recipe) &&
                        recipe.id >= 0 &&
                        recipe.id < Int.MAX_VALUE &&
                        potionAPI.isValidId(recipe.potionId) &&
                        recipe.ingredients.all { ingredient ->
                            ingredientAPI.isValidId(ingredient.ingredientId)
                        }
                },
            ) { "Invalid recipe data or references." }

            require(
                loadedRecipes
                    .distinctBy { recipe ->
                        recipe.id
                    }.size == loadedRecipes.size,
            ) {
                "Duplicate recipe IDs."
            }

            recipes = loadedRecipes.toCollection(ArrayList())

            lastId = (
                recipes.maxOfOrNull { recipe ->
                    recipe.id
                } ?: -1
            ) + 1
        }
    }

    fun getAllRecipes(): List<Recipe> = recipes.toList()
}
