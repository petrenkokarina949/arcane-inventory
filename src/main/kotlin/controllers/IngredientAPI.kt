package ie.setu.controllers

import ie.setu.models.Ingredient
import ie.setu.utils.isValidIngredient
import ie.setu.utils.formatPrice
import ie.setu.persistence.Serializer
class IngredientAPI(private val serializer: Serializer? = null) {

    private var ingredients = ArrayList<Ingredient>()
    private var lastId = 0

    private fun getId(): Int {
        return lastId++
    }

    fun add(ingredient: Ingredient): Boolean {
        if (!isValidIngredient(ingredient)) {
            return false
        }

        ingredient.id = getId()
        return ingredients.add(ingredient)
    }
    fun numberOfIngredients(): Int {
        return ingredients.size
    }
    fun listAllIngredients(): String {
        return if (ingredients.isEmpty()) {
            "No ingredients stored"
        } else {
            ingredients.joinToString("\n") { ingredient ->
                "${ingredient.id}: ${ingredient.name} | " +
                        "${ingredient.category} | ${ingredient.rarity} | " +
                        "Quantity: ${ingredient.quantity} | " +
                        "Price: ${formatPrice(ingredient.price)}"
            }
        }
    }
    fun findIngredient(id: Int): Ingredient? {
        return ingredients.find { ingredient -> ingredient.id == id }
    }
    fun isValidId(id: Int): Boolean {
        return ingredients.any { ingredient -> ingredient.id == id }
    }
    fun searchByName(searchString: String): String {
        return ingredients.filter { ingredient ->
            ingredient.name.contains(searchString, ignoreCase = true)
        }.joinToString("\n") { ingredient ->
            "${ingredient.id}: ${ingredient.name} | " +
                    "${ingredient.category} | ${ingredient.rarity} | " +
                    "Quantity: ${ingredient.quantity} | " +
                    "Price: ${formatPrice(ingredient.price)}"
        }.ifEmpty { "No matching ingredients found" }
    }
    fun update(id: Int, ingredient: Ingredient): Boolean {
        if (!isValidIngredient(ingredient)) {
            return false
        }

        val foundIngredient = findIngredient(id)

        if (foundIngredient != null) {
            foundIngredient.name = ingredient.name
            foundIngredient.category = ingredient.category
            foundIngredient.rarity = ingredient.rarity
            foundIngredient.quantity = ingredient.quantity
            foundIngredient.price = ingredient.price
            foundIngredient.description = ingredient.description

            return true
        }
        return false
    }
    fun delete(id: Int): Boolean {
        return ingredients.removeIf { ingredient ->
            ingredient.id == id
        }
    }
    fun store() {
        serializer?.write(ingredients)
    }

    fun load() {
        if (serializer != null) {
            val loadedIngredients =
                serializer.read(Array<Ingredient>::class.java)

            require(loadedIngredients.all { ingredient ->
                isValidIngredient(ingredient) &&
                        ingredient.id >= 0 &&
                        ingredient.id < Int.MAX_VALUE
            }) { "Invalid ingredient data." }

            require(loadedIngredients.distinctBy { ingredient ->
                ingredient.id
            }.size == loadedIngredients.size) {
                "Duplicate ingredient IDs."
            }

            ingredients = loadedIngredients.toCollection(ArrayList())

            lastId = (ingredients.maxOfOrNull { ingredient ->
                ingredient.id
            } ?: -1) + 1
        }
    }
    fun filterByCategory(category: String): String {
        return ingredients.filter { ingredient ->
            ingredient.category.equals(category, ignoreCase = true)
        }.joinToString("\n") { ingredient ->
            "${ingredient.id}: ${ingredient.name} | " +
                    "${ingredient.category} | ${ingredient.rarity} | " +
                    "Quantity: ${ingredient.quantity} | " +
                    "Price: ${formatPrice(ingredient.price)}"
        }.ifEmpty { "No ingredients found in this category" }
    }

    fun filterByRarity(rarity: String): String {
        return ingredients.filter { ingredient ->
            ingredient.rarity.equals(rarity, ignoreCase = true)
        }.joinToString("\n") { ingredient ->
            "${ingredient.id}: ${ingredient.name} | " +
                    "${ingredient.category} | ${ingredient.rarity} | " +
                    "Quantity: ${ingredient.quantity} | " +
                    "Price: ${formatPrice(ingredient.price)}"
        }.ifEmpty { "No ingredients found with this rarity" }
    }
    fun listLowStockIngredients(threshold: Int): String {
        return ingredients.filter { ingredient ->
            ingredient.quantity <= threshold
        }.joinToString("\n") { ingredient ->
            "${ingredient.id}: ${ingredient.name} | " +
                    "Quantity: ${ingredient.quantity}"
        }.ifEmpty { "No low stock ingredients found" }
    }
    fun totalInventoryValue(): Double {
        return ingredients.sumOf { ingredient ->
            ingredient.quantity * ingredient.price
        }
    }
}