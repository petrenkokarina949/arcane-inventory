package ie.setu.menus

import ie.setu.ApplicationContext.ingredientAPI
import ie.setu.ApplicationContext.recipeAPI
import ie.setu.models.Ingredient
import ie.setu.utils.categories
import ie.setu.utils.formatPrice
import ie.setu.utils.rarities
import ie.setu.utils.readName
import ie.setu.utils.readPrice
import ie.setu.utils.readQuantity
import ie.setu.utils.selectOption

fun runIngredientMenu() {
    var option: Int

    do {
        ingredientMenu()

        print("Enter your choice: ")
        option = readln().toIntOrNull() ?: -1

        when (option) {
            1 -> addIngredient()
            2 -> listIngredients()
            3 -> searchIngredients()
            4 -> updateIngredient()
            5 -> deleteIngredient()
            6 -> viewIngredientDetails()
            7 -> filterIngredientsByCategory()
            8 -> filterIngredientsByRarity()
            0 -> println("Returning to main menu...")
            else -> println("Invalid option. Please try again.")
        }
    } while (option != 0)
}

private fun ingredientMenu() {
    println(
        """
        ==============================
            INGREDIENT MANAGEMENT
        ==============================
        1. Add Ingredient
        2. List All Ingredients
        3. Search Ingredients
        4. Update Ingredient
        5. Delete Ingredient
        6. View Ingredient Details
        7. Filter Ingredients by Category
        8. Filter Ingredients by Rarity

        0. Back to Main Menu
        ==============================
        """.trimIndent(),
    )
}

private fun selectCategory(): String =
    selectOption(
        categories,
        "Choose ingredient category:",
        "category",
    )

private fun selectRarity(): String =
    selectOption(
        rarities,
        "Choose ingredient rarity:",
        "rarity",
    )

private fun readIngredientDetails(): Ingredient {
    val name = readName("Enter ingredient name: ")
    val category = selectCategory()
    val rarity = selectRarity()
    val quantity = readQuantity()
    val price = readPrice()

    print("Enter description: ")
    val description = readln().trim()

    return Ingredient(
        name = name,
        category = category,
        rarity = rarity,
        quantity = quantity,
        price = price,
        description = description,
    )
}

private fun addIngredient() {
    println("========== ADD INGREDIENT ==========")

    val ingredient = readIngredientDetails()

    if (ingredientAPI.add(ingredient)) {
        println("Ingredient added successfully.")
    } else {
        println("Invalid ingredient details.")
    }
}

private fun listIngredients() {
    println("========== INGREDIENTS ==========")

    println(ingredientAPI.listAllIngredients())

    println("Total ingredients: ${ingredientAPI.numberOfIngredients()}")
}

private fun searchIngredients() {
    println("========== SEARCH INGREDIENTS ==========")

    print("Enter ingredient name: ")
    val searchString = readln().trim()

    if (searchString.isBlank()) {
        println("Search text cannot be empty.")
    } else {
        println(ingredientAPI.searchByName(searchString))
    }
}

private fun updateIngredient() {
    println("========== UPDATE INGREDIENT ==========")

    if (ingredientAPI.numberOfIngredients() == 0) {
        println("No ingredients available to update.")
        return
    }

    listIngredients()

    print("Enter ingredient ID: ")
    val id = readln().toIntOrNull()

    if (id == null || !ingredientAPI.isValidId(id)) {
        println("Invalid ingredient ID.")
        return
    }

    val ingredient = readIngredientDetails()

    if (ingredientAPI.update(id, ingredient)) {
        println("Ingredient updated successfully.")
    } else {
        println("Invalid ingredient details.")
    }
}

private fun deleteIngredient() {
    println("========== DELETE INGREDIENT ==========")

    if (ingredientAPI.numberOfIngredients() == 0) {
        println("No ingredients available to delete.")
        return
    }

    listIngredients()

    print("Enter ingredient ID: ")
    val id = readln().toIntOrNull()

    if (id == null || !ingredientAPI.isValidId(id)) {
        println("Invalid ingredient ID.")
        return
    }
    if (recipeAPI.isIngredientUsed(id)) {
        println("Cannot delete ingredient. It is used in a recipe.")
        return
    }
    print("Are you sure you want to delete this ingredient? (y/n): ")
    val confirmation = readln().trim()

    if (confirmation.equals("y", ignoreCase = true)) {
        if (ingredientAPI.delete(id)) {
            println("Ingredient deleted successfully.")
        } else {
            println("Unable to delete ingredient.")
        }
    } else {
        println("Deletion cancelled.")
    }
}

private fun viewIngredientDetails() {
    println("========== INGREDIENT DETAILS ==========")

    if (ingredientAPI.numberOfIngredients() == 0) {
        println("No ingredients available.")
        return
    }

    listIngredients()

    print("Enter ingredient ID: ")
    val id = readln().toIntOrNull()

    if (id == null) {
        println("Invalid ingredient ID.")
        return
    }

    val ingredient = ingredientAPI.findIngredient(id)

    if (ingredient != null) {
        println(
            """
            ==============================
            ID: ${ingredient.id}
            Name: ${ingredient.name}
            Category: ${ingredient.category}
            Rarity: ${ingredient.rarity}
            Quantity: ${ingredient.quantity}
            Price: ${formatPrice(ingredient.price)}
            Description: ${ingredient.description}
            ==============================
            """.trimIndent(),
        )
    } else {
        println("Ingredient not found.")
    }
}

private fun filterIngredientsByCategory() {
    println("========== FILTER BY CATEGORY ==========")
    val category = selectCategory()
    println(ingredientAPI.filterByCategory(category))
}

private fun filterIngredientsByRarity() {
    println("========== FILTER BY RARITY ==========")
    val rarity = selectRarity()
    println(ingredientAPI.filterByRarity(rarity))
}
