package ie.setu.menus
import ie.setu.ApplicationContext.potionAPI
import ie.setu.ApplicationContext.recipeAPI
import ie.setu.models.Potion
import ie.setu.utils.formatPrice
import ie.setu.utils.isValidEffect
import ie.setu.utils.potionCategories
import ie.setu.utils.rarities
import ie.setu.utils.readName
import ie.setu.utils.readPrice
import ie.setu.utils.readQuantity
import ie.setu.utils.selectOption

fun runPotionMenu() {
    var option: Int

    do {
        potionMenu()

        print("Enter your choice: ")
        option = readln().toIntOrNull() ?: -1

        when (option) {
            1 -> addPotion()
            2 -> listPotions()
            3 -> searchPotions()
            4 -> updatePotion()
            5 -> deletePotion()
            6 -> viewPotionDetails()
            7 -> filterPotionsByCategory()
            8 -> filterPotionsByRarity()
            0 -> println("Returning to main menu...")
            else -> println("Invalid option. Please try again.")
        }
    } while (option != 0)
}

private fun potionMenu() {
    println(
        """
        ==============================
              POTION MANAGEMENT
        ==============================
        1. Add Potion
        2. List All Potions
        3. Search Potions
        4. Update Potion
        5. Delete Potion
        6. View Potion Details
        7. Filter Potions by Category
        8. Filter Potions by Rarity

        0. Back to Main Menu
        ==============================
        """.trimIndent(),
    )
}

private fun readPotionDetails(): Potion {
    val name = readName("Enter potion name: ")
    val category = selectPotionCategory()
    val rarity = selectPotionRarity()

    print("Enter effect: ")
    var effect = readln().trim()

    while (!isValidEffect(effect)) {
        print("Invalid effect. Try again: ")
        effect = readln().trim()
    }

    val quantity = readQuantity()
    val price = readPrice()

    print("Enter description: ")
    val description = readln().trim()

    return Potion(
        name = name,
        category = category,
        rarity = rarity,
        effect = effect,
        quantity = quantity,
        price = price,
        description = description,
    )
}

private fun addPotion() {
    println("========== ADD POTION ==========")

    val potion = readPotionDetails()

    if (potionAPI.add(potion)) {
        println("Potion added successfully.")
    } else {
        println("Failed to add potion.")
    }
}

private fun listPotions() {
    println("========== POTIONS ==========")
    println(potionAPI.listAllPotions())
    println("Total potions: ${potionAPI.numberOfPotions()}")
}

private fun updatePotion() {
    println("========== UPDATE POTION ==========")

    if (potionAPI.numberOfPotions() == 0) {
        println("No potions stored.")
        return
    }

    listPotions()

    print("Enter potion ID: ")
    val id = readln().toIntOrNull()

    if (id == null || !potionAPI.isValidId(id)) {
        println("Invalid potion ID.")
        return
    }

    val potion = readPotionDetails()

    if (potionAPI.update(id, potion)) {
        println("Potion updated successfully.")
    } else {
        println("Failed to update potion.")
    }
}

private fun deletePotion() {
    println("========== DELETE POTION ==========")

    if (potionAPI.numberOfPotions() == 0) {
        println("No potions stored.")
        return
    }

    listPotions()

    print("Enter potion ID: ")
    val id = readln().toIntOrNull()

    if (id == null || !potionAPI.isValidId(id)) {
        println("Invalid potion ID.")
        return
    }
    if (recipeAPI.isPotionUsed(id)) {
        println("Cannot delete potion. It is used in a recipe.")
        return
    }
    print("Are you sure you want to delete this potion? (y/n): ")
    val confirmation = readln().trim()

    if (confirmation.equals("y", ignoreCase = true)) {
        if (potionAPI.delete(id)) {
            println("Potion deleted successfully.")
        } else {
            println("Failed to delete potion.")
        }
    } else {
        println("Deletion cancelled.")
    }
}

private fun searchPotions() {
    println("========== SEARCH POTIONS ==========")

    print("Enter potion name: ")
    val searchString = readln().trim()

    if (searchString.isBlank()) {
        println("Search cannot be empty.")
    } else {
        println(potionAPI.searchByName(searchString))
    }
}

private fun viewPotionDetails() {
    println("========== POTION DETAILS ==========")

    if (potionAPI.numberOfPotions() == 0) {
        println("No potions stored.")
        return
    }

    listPotions()

    print("Enter potion ID: ")
    val id = readln().toIntOrNull()

    if (id == null) {
        println("Invalid potion ID.")
        return
    }

    val potion = potionAPI.findPotion(id)

    if (potion != null) {
        println(
            """
            ID: ${potion.id}
            Name: ${potion.name}
            Category: ${potion.category}
            Rarity: ${potion.rarity}
            Effect: ${potion.effect}
            Quantity: ${potion.quantity}
            Price: ${formatPrice(potion.price)}
            Description: ${potion.description}
            """.trimIndent(),
        )
    } else {
        println("Potion not found.")
    }
}

private fun selectPotionCategory(): String =
    selectOption(
        potionCategories,
        "Choose potion category:",
        "category",
    )

private fun selectPotionRarity(): String =
    selectOption(
        rarities,
        "Choose potion rarity:",
        "rarity",
    )

private fun filterPotionsByCategory() {
    println("========== FILTER BY CATEGORY ==========")
    val category = selectPotionCategory()
    println(potionAPI.filterByCategory(category))
}

private fun filterPotionsByRarity() {
    println("========== FILTER BY RARITY ==========")
    val rarity = selectPotionRarity()
    println(potionAPI.filterByRarity(rarity))
}
