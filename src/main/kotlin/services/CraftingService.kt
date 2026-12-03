package ie.setu.services

import ie.setu.controllers.IngredientAPI
import ie.setu.controllers.PotionAPI
import ie.setu.controllers.RecipeAPI
import ie.setu.models.Recipe

/**
 * Handles potion crafting and checks ingredient availability.
 */
class CraftingService(
    private val ingredientAPI: IngredientAPI,
    private val potionAPI: PotionAPI,
    private val recipeAPI: RecipeAPI,
) {
    fun findRecipe(recipeId: Int): Recipe? = recipeAPI.findRecipe(recipeId)

    fun listAvailableIngredients(): String = ingredientAPI.listAllIngredients()

    fun listAvailablePotions(): String = potionAPI.listAllPotions()

    fun listAvailableRecipes(): String = recipeAPI.listAllRecipes()

    /**
     * Checks whether a potion can be crafted using the available ingredients.
     */

    fun canCraft(recipeId: Int): Boolean = getCraftingError(recipeId).isEmpty()

    fun getCraftingError(recipeId: Int): String {
        val recipe = recipeAPI.findRecipe(recipeId)

        if (recipe == null) {
            return "Recipe not found."
        }

        if (recipe.ingredients.isEmpty()) {
            return "Recipe has no ingredients."
        }

        val potion = potionAPI.findPotion(recipe.potionId)

        if (potion == null) {
            return "Potion not found."
        }

        for (requiredIngredient in recipe.ingredients) {
            val ingredient =
                ingredientAPI.findIngredient(
                    requiredIngredient.ingredientId,
                )

            if (ingredient == null) {
                return "Required ingredient not found."
            }

            if (requiredIngredient.quantity <= 0) {
                return "Invalid required quantity."
            }

            if (ingredient.quantity < requiredIngredient.quantity) {
                return "Not enough ${ingredient.name}. " +
                    "Required: ${requiredIngredient.quantity}, " +
                    "Available: ${ingredient.quantity}."
            }
        }

        return ""
    }

    /**
     * Crafts a potion and updates the ingredient and potion quantities.
     */

    fun craftPotion(recipeId: Int): Boolean {
        if (!canCraft(recipeId)) {
            return false
        }

        val recipe =
            recipeAPI.findRecipe(recipeId)
                ?: return false

        val potion =
            potionAPI.findPotion(recipe.potionId)
                ?: return false

        for (requiredIngredient in recipe.ingredients) {
            val ingredient =
                ingredientAPI.findIngredient(
                    requiredIngredient.ingredientId,
                ) ?: return false

            ingredient.quantity -= requiredIngredient.quantity
        }

        potion.quantity++

        return true
    }

    fun listCraftablePotions(): String =
        recipeAPI
            .getAllRecipes()
            .filter { recipe ->
                canCraft(recipe.id)
            }.joinToString("\n") { recipe ->
                val potion = potionAPI.findPotion(recipe.potionId)

                "${recipe.id}: ${recipe.name} | " +
                    "Potion: ${potion?.name}"
            }.ifEmpty { "No craftable potions found" }

    fun listUnavailableRecipes(): String =
        recipeAPI
            .getAllRecipes()
            .filter { recipe ->
                !canCraft(recipe.id)
            }.joinToString("\n") { recipe ->
                "${recipe.id}: ${recipe.name} | " +
                    getCraftingError(recipe.id)
            }.ifEmpty { "No unavailable recipes found" }
}
