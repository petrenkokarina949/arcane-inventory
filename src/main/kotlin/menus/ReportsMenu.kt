package ie.setu.menus

import ie.setu.utils.formatPrice
import ie.setu.services.CraftingService

private val reportCraftingService =
    CraftingService(ingredientAPI, potionAPI, recipeAPI)
fun runReportsMenu() {
    var option: Int

    do {
        println("==============================")
        println("           REPORTS")
        println("==============================")
        println("1. Low Stock Report")
        println("2. Inventory Value Report")
        println("3. Craftable Potions Report")
        println("0. Back to Main Menu")
        println("==============================")

        print("Enter your choice: ")
        option = readln().toIntOrNull() ?: -1

        when (option) {
            1 -> lowStockReport()
            2 -> inventoryValueReport()
            3 -> craftablePotionsReport()
            0 -> println("Returning to main menu...")
            else -> println("Invalid option. Please try again.")
        }

    } while (option != 0)
}

private fun lowStockReport() {
    println("========== LOW STOCK REPORT ==========")

    print("Enter stock threshold: ")
    var threshold = readln().toIntOrNull()

    while (threshold == null || threshold < 0) {
        print("Invalid threshold. Try again: ")
        threshold = readln().toIntOrNull()
    }

    println()
    println("----- LOW STOCK INGREDIENTS -----")
    println(ingredientAPI.listLowStockIngredients(threshold))

    println()
    println("----- LOW STOCK POTIONS -----")
    println(potionAPI.listLowStockPotions(threshold))
}
private fun inventoryValueReport() {
    println("========== INVENTORY VALUE REPORT ==========")

    val ingredientValue = ingredientAPI.totalInventoryValue()
    val potionValue = potionAPI.totalInventoryValue()
    val totalValue = ingredientValue + potionValue

    println("Ingredient inventory value: ${formatPrice(ingredientValue)}")
    println("Potion inventory value: ${formatPrice(potionValue)}")
    println("--------------------------------------------")
    println("Total inventory value: ${formatPrice(totalValue)}")
}
private fun craftablePotionsReport() {
    println("========== CRAFTABLE POTIONS REPORT ==========")

    println()
    println("----- CRAFTABLE POTIONS -----")
    println(reportCraftingService.listCraftablePotions())

    println()
    println("----- UNAVAILABLE RECIPES -----")
    println(reportCraftingService.listUnavailableRecipes())
}