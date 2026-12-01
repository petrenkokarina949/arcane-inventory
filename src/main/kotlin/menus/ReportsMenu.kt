package ie.setu.menus

fun runReportsMenu() {
    var option: Int

    do {
        println("==============================")
        println("           REPORTS")
        println("==============================")
        println("1. Low Stock Report")
        println()
        println("0. Back to Main Menu")
        println("==============================")

        print("Enter your choice: ")
        option = readln().toIntOrNull() ?: -1

        when (option) {
            1 -> lowStockReport()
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