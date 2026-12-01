package ie.setu.controllers

import ie.setu.models.Potion
import ie.setu.utils.formatPrice
import ie.setu.utils.isValidPotion
import ie.setu.persistence.Serializer

class PotionAPI(private val serializer: Serializer? = null) {

    private var potions = ArrayList<Potion>()
    private var lastId = 0

    private fun getId(): Int {
        return lastId++
    }

    fun add(potion: Potion): Boolean {
        if (!isValidPotion(potion)) {
            return false
        }
        potion.id = getId()
        return potions.add(potion)
    }

    fun numberOfPotions(): Int {
        return potions.size
    }

    fun listAllPotions(): String {
        return if (potions.isEmpty()) {
            "No potions stored"
        } else {
            potions.joinToString("\n") { potion ->
                "${potion.id}: ${potion.name} | " +
                        "${potion.category} | ${potion.rarity} | " +
                        "Quantity: ${potion.quantity} | " +
                        "Price: ${formatPrice(potion.price)}"
            }
        }
    }

    fun findPotion(id: Int): Potion? {
        return potions.find { potion -> potion.id == id }
    }

    fun isValidId(id: Int): Boolean {
        return potions.any { potion -> potion.id == id }
    }

    fun update(id: Int, potion: Potion): Boolean {
        if (!isValidPotion(potion)) {
            return false
        }
        val foundPotion = findPotion(id)

        if (foundPotion != null) {
            foundPotion.name = potion.name
            foundPotion.category = potion.category
            foundPotion.rarity = potion.rarity
            foundPotion.effect = potion.effect
            foundPotion.quantity = potion.quantity
            foundPotion.price = potion.price
            foundPotion.description = potion.description
            return true
        }

        return false
    }

    fun delete(id: Int): Boolean {
        return potions.removeIf { potion -> potion.id == id }
    }

    fun searchByName(searchString: String): String {
        return potions.filter { potion ->
            potion.name.contains(searchString, ignoreCase = true)
        }.joinToString("\n") { potion ->
            "${potion.id}: ${potion.name} | " +
                    "${potion.category} | ${potion.rarity} | " +
                    "Quantity: ${potion.quantity} | " +
                    "Price: ${formatPrice(potion.price)}"
        }.ifEmpty { "No matching potions found" }
    }
    fun store() {
        serializer?.write(potions)
    }

    fun load() {
        if (serializer != null) {
            val loadedPotions =
                serializer.read(Array<Potion>::class.java)

            require(loadedPotions.all { potion ->
                isValidPotion(potion) &&
                        potion.id >= 0 &&
                        potion.id < Int.MAX_VALUE
            }) { "Invalid potion data." }

            require(loadedPotions.distinctBy { potion ->
                potion.id
            }.size == loadedPotions.size) {
                "Duplicate potion IDs."
            }

            potions = loadedPotions.toCollection(ArrayList())

            lastId = (potions.maxOfOrNull { potion ->
                potion.id
            } ?: -1) + 1
        }
    }
    fun filterByCategory(category: String): String {
        return potions.filter { potion ->
            potion.category.equals(category, ignoreCase = true)
        }.joinToString("\n") { potion ->
            "${potion.id}: ${potion.name} | " +
                    "${potion.category} | ${potion.rarity} | " +
                    "Quantity: ${potion.quantity} | " +
                    "Price: ${formatPrice(potion.price)}"
        }.ifEmpty { "No potions found in this category" }
    }

    fun filterByRarity(rarity: String): String {
        return potions.filter { potion ->
            potion.rarity.equals(rarity, ignoreCase = true)
        }.joinToString("\n") { potion ->
            "${potion.id}: ${potion.name} | " +
                    "${potion.category} | ${potion.rarity} | " +
                    "Quantity: ${potion.quantity} | " +
                    "Price: ${formatPrice(potion.price)}"
        }.ifEmpty { "No potions found with this rarity" }
    }
    fun listLowStockPotions(threshold: Int): String {
        return potions.filter { potion ->
            potion.quantity <= threshold
        }.joinToString("\n") { potion ->
            "${potion.id}: ${potion.name} | " +
                    "Quantity: ${potion.quantity}"
        }.ifEmpty { "No low stock potions found" }
    }
    fun totalInventoryValue(): Double {
        return potions.sumOf { potion ->
            potion.quantity * potion.price
        }
    }
}