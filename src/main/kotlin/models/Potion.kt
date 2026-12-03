package ie.setu.models

/**
 * Represents a potion stored in the inventory.
 */
data class Potion(
    var id: Int = 0,
    var name: String,
    var category: String,
    var rarity: String,
    var effect: String,
    var quantity: Int,
    var price: Double,
    var description: String,
)
