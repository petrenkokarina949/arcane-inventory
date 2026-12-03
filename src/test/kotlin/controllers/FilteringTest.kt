package controllers

import ie.setu.controllers.IngredientAPI
import ie.setu.controllers.PotionAPI
import ie.setu.models.Ingredient
import ie.setu.models.Potion
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FilteringTest {
    private lateinit var ingredientAPI: IngredientAPI
    private lateinit var potionAPI: PotionAPI

    private lateinit var moonHerb: Ingredient
    private lateinit var magicCrystal: Ingredient

    private lateinit var healingPotion: Potion
    private lateinit var manaPotion: Potion

    @BeforeTest
    fun setup() {
        ingredientAPI = IngredientAPI()
        potionAPI = PotionAPI()

        moonHerb =
            Ingredient(
                name = "Moon Herb",
                category = "Herb",
                rarity = "Common",
                quantity = 10,
                price = 5.50,
                description = "Magical herb",
            )

        magicCrystal =
            Ingredient(
                name = "Magic Crystal",
                category = "Mineral",
                rarity = "Rare",
                quantity = 5,
                price = 25.00,
                description = "Magical crystal",
            )

        healingPotion =
            Potion(
                name = "Healing Potion",
                category = "Healing",
                rarity = "Common",
                effect = "Restores health",
                quantity = 0,
                price = 30.00,
                description = "Healing potion",
            )

        manaPotion =
            Potion(
                name = "Mana Potion",
                category = "Mana",
                rarity = "Uncommon",
                effect = "Restores mana",
                quantity = 0,
                price = 40.00,
                description = "Mana potion",
            )

        ingredientAPI.add(moonHerb)
        ingredientAPI.add(magicCrystal)

        potionAPI.add(healingPotion)
        potionAPI.add(manaPotion)
    }

    @Test
    fun filterIngredientsByCategory() {
        val result = ingredientAPI.filterByCategory("Herb")

        assertTrue(result.contains("Moon Herb"))
        assertFalse(result.contains("Magic Crystal"))
    }

    @Test
    fun filterIngredientsByRarity() {
        val result = ingredientAPI.filterByRarity("Rare")

        assertTrue(result.contains("Magic Crystal"))
        assertFalse(result.contains("Moon Herb"))
    }

    @Test
    fun filterIngredientsWithNoMatchingCategory() {
        val result = ingredientAPI.filterByCategory("Fungi")

        assertEquals(
            "No ingredients found in this category",
            result,
        )
    }

    @Test
    fun filterIngredientsWithNoMatchingRarity() {
        val result = ingredientAPI.filterByRarity("Legendary")

        assertEquals(
            "No ingredients found with this rarity",
            result,
        )
    }

    @Test
    fun filterEmptyIngredientsByCategory() {
        val emptyAPI = IngredientAPI()

        assertEquals(
            "No ingredients found in this category",
            emptyAPI.filterByCategory("Herb"),
        )
    }

    @Test
    fun filterEmptyIngredientsByRarity() {
        val emptyAPI = IngredientAPI()

        assertEquals(
            "No ingredients found with this rarity",
            emptyAPI.filterByRarity("Common"),
        )
    }

    @Test
    fun ingredientFilteringDoesNotChangeInventory() {
        ingredientAPI.filterByCategory("Herb")
        ingredientAPI.filterByRarity("Rare")

        assertEquals(2, ingredientAPI.numberOfIngredients())
        assertEquals(moonHerb, ingredientAPI.findIngredient(0))
        assertEquals(magicCrystal, ingredientAPI.findIngredient(1))
    }

    @Test
    fun filterMultipleIngredientsByCategory() {
        magicCrystal.category = "Herb"

        val result = ingredientAPI.filterByCategory("Herb")

        assertTrue(result.contains("Moon Herb"))
        assertTrue(result.contains("Magic Crystal"))
    }

    @Test
    fun filterPotionsByCategory() {
        val result = potionAPI.filterByCategory("Healing")

        assertTrue(result.contains("Healing Potion"))
        assertFalse(result.contains("Mana Potion"))
    }

    @Test
    fun filterPotionsByRarity() {
        val result = potionAPI.filterByRarity("Uncommon")

        assertTrue(result.contains("Mana Potion"))
        assertFalse(result.contains("Healing Potion"))
    }

    @Test
    fun filterPotionsWithNoMatchingCategory() {
        val result = potionAPI.filterByCategory("Poison")

        assertEquals(
            "No potions found in this category",
            result,
        )
    }

    @Test
    fun filterPotionsWithNoMatchingRarity() {
        val result = potionAPI.filterByRarity("Legendary")

        assertEquals(
            "No potions found with this rarity",
            result,
        )
    }

    @Test
    fun filterEmptyPotionsByCategory() {
        val emptyAPI = PotionAPI()

        assertEquals(
            "No potions found in this category",
            emptyAPI.filterByCategory("Healing"),
        )
    }

    @Test
    fun filterEmptyPotionsByRarity() {
        val emptyAPI = PotionAPI()

        assertEquals(
            "No potions found with this rarity",
            emptyAPI.filterByRarity("Common"),
        )
    }

    @Test
    fun potionFilteringDoesNotChangeInventory() {
        potionAPI.filterByCategory("Healing")
        potionAPI.filterByRarity("Uncommon")

        assertEquals(2, potionAPI.numberOfPotions())
        assertEquals(healingPotion, potionAPI.findPotion(0))
        assertEquals(manaPotion, potionAPI.findPotion(1))
    }

    @Test
    fun filterMultiplePotionsByRarity() {
        manaPotion.rarity = "Common"

        val result = potionAPI.filterByRarity("Common")

        assertTrue(result.contains("Healing Potion"))
        assertTrue(result.contains("Mana Potion"))
    }
}
