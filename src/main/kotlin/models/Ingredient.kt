package ie.setu.models

/**
 * Represents an ingredient used in potion crafting.
 */
data class Ingredient(
    var id: Int = 0,
    var name: String,
    var category: String,
    var rarity: String,
    var quantity: Int,
    var price: Double,
    var description: String,
)
