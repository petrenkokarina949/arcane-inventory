package ie.setu.menus

import ie.setu.services.CraftingService

private val craftingService = CraftingService(
    ingredientAPI,
    potionAPI,
    recipeAPI
)

fun runInventoryMenu() {
    var option: Int

    do {
        inventoryMenu()

        print("Enter your choice: ")
        option = readln().toIntOrNull() ?: -1

        when (option) {
            1 -> viewIngredientInventory()
            2 -> viewPotionInventory()
            3 -> viewAvailableRecipes()
            4 -> craftPotion()
            0 -> println("Returning to main menu...")
            else -> println("Invalid option. Please try again.")
        }
    } while (option != 0)
}

private fun inventoryMenu() {
    println("""
        ==============================
            INVENTORY AND CRAFTING
        ==============================
        1. View Ingredient Inventory
        2. View Potion Inventory
        3. View Available Recipes
        4. Craft Potion

        0. Back to Main Menu
        ==============================
    """.trimIndent())
}

private fun viewIngredientInventory() {
    println("========== INGREDIENT INVENTORY ==========")
    println(craftingService.listAvailableIngredients())
}

private fun viewPotionInventory() {
    println("========== POTION INVENTORY ==========")
    println(craftingService.listAvailablePotions())
}

private fun viewAvailableRecipes() {
    println("========== AVAILABLE RECIPES ==========")
    println(craftingService.listAvailableRecipes())
}

private fun craftPotion() {
    println("========== CRAFT POTION ==========")

    if (recipeAPI.numberOfRecipes() == 0) {
        println("No recipes available.")
        return
    }

    viewAvailableRecipes()

    print("Enter recipe ID: ")
    val recipeId = readln().toIntOrNull()

    if (recipeId == null) {
        println("Invalid recipe ID.")
        return
    }

    val error = craftingService.getCraftingError(recipeId)

    if (error.isNotEmpty()) {
        println(error)
        return
    }

    if (craftingService.craftPotion(recipeId)) {
        println("Potion crafted successfully.")
    } else {
        println("Unable to craft potion.")
    }
}
