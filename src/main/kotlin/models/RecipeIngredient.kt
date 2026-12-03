package ie.setu.models

/**
 * Represents an ingredient and its required quantity in a recipe.
 */
data class RecipeIngredient(
    var ingredientId: Int,
    var quantity: Int,
)
