package ie.setu

import ie.setu.ApplicationContext.ingredientAPI
import ie.setu.ApplicationContext.potionAPI
import ie.setu.ApplicationContext.recipeAPI
import ie.setu.menus.runIngredientMenu
import ie.setu.menus.runInventoryMenu
import ie.setu.menus.runPotionMenu
import ie.setu.menus.runRecipeMenu
import ie.setu.menus.runReportsMenu

fun main() {
    var option: Int

    do {
        mainMenu()
        print("Enter your choice: ")
        option = readln().toIntOrNull() ?: -1

        when (option) {
            1 -> runIngredientMenu()
            2 -> runPotionMenu()
            3 -> runRecipeMenu()
            4 -> runInventoryMenu()
            5 -> saveData()
            6 -> loadData()
            7 -> runReportsMenu()
            0 -> println("Goodbye!")
            else -> println("Invalid option. Please try again.")
        }
    } while (option != 0)
}

fun mainMenu() {
    println(
        """
        ==============================
              ARCANE INVENTORY
        ==============================
        1. Manage Ingredients
        2. Manage Potions
        3. Manage Recipes
        4. Inventory and Crafting
        5. Save Data
        6. Load Data
        7. Reports

        0. Exit
        ==============================
        """.trimIndent(),
    )
}

private fun saveData() {
    try {
        ingredientAPI.store()
        potionAPI.store()
        recipeAPI.store()

        println("Data saved successfully.")
    } catch (e: Exception) {
        println("Error saving data: ${e.message}")
    }
}

private fun loadData() {
    try {
        ingredientAPI.load()
        potionAPI.load()
        recipeAPI.load()

        println("Data loaded successfully.")
    } catch (e: Exception) {
        println("Error loading data: ${e.message}")
    }
}
