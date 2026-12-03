package ie.setu.models

/**
 * Represents a recipe containing the ingredients required to craft a potion.
 */
data class Recipe(
    var id: Int = 0,
    var name: String,
    var potionId: Int,
    var description: String,
    var ingredients: ArrayList<RecipeIngredient> = ArrayList(),
)
