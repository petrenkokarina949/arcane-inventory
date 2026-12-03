package ie.setu.menus

import ie.setu.ApplicationContext.craftingService
import ie.setu.ApplicationContext.ingredientAPI
import ie.setu.ApplicationContext.potionAPI
import ie.setu.utils.formatPrice
import ie.setu.utils.readQuantity

fun runReportsMenu() {
    var option: Int

    do {
        reportsMenu()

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

private fun reportsMenu() {
    println(
        """
        ==============================
                   REPORTS
        ==============================
        1. Low Stock Report
        2. Inventory Value Report
        3. Craftable Potions Report

        0. Back to Main Menu
        ==============================
        """.trimIndent(),
    )
}

private fun lowStockReport() {
    println("========== LOW STOCK REPORT ==========")

    val threshold = readQuantity("Enter stock threshold: ")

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
    println(craftingService.listCraftablePotions())

    println()
    println("----- UNAVAILABLE RECIPES -----")
    println(craftingService.listUnavailableRecipes())
}
