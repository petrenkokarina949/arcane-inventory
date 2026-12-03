package services

import ie.setu.controllers.IngredientAPI
import ie.setu.controllers.PotionAPI
import ie.setu.controllers.RecipeAPI
import ie.setu.models.Ingredient
import ie.setu.models.Potion
import ie.setu.models.Recipe
import ie.setu.services.CraftingService
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReportsTest {
    private lateinit var ingredientAPI: IngredientAPI
    private lateinit var potionAPI: PotionAPI
    private lateinit var recipeAPI: RecipeAPI
    private lateinit var craftingService: CraftingService

    private lateinit var moonHerb: Ingredient
    private lateinit var magicCrystal: Ingredient

    private lateinit var healingPotion: Potion
    private lateinit var manaPotion: Potion

    private lateinit var healingRecipe: Recipe
    private lateinit var manaRecipe: Recipe

    @BeforeTest
    fun setup() {
        ingredientAPI = IngredientAPI()
        potionAPI = PotionAPI()
        recipeAPI = RecipeAPI(ingredientAPI, potionAPI)

        craftingService =
            CraftingService(
                ingredientAPI,
                potionAPI,
                recipeAPI,
            )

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

        healingRecipe =
            Recipe(
                name = "Healing Recipe",
                potionId = 0,
                description = "Restores health",
            )

        manaRecipe =
            Recipe(
                name = "Mana Recipe",
                potionId = 1,
                description = "Restores mana",
            )

        assertTrue(ingredientAPI.add(moonHerb))
        assertTrue(ingredientAPI.add(magicCrystal))

        assertTrue(potionAPI.add(healingPotion))
        assertTrue(potionAPI.add(manaPotion))

        assertTrue(recipeAPI.add(healingRecipe))
        assertTrue(recipeAPI.add(manaRecipe))

        assertTrue(recipeAPI.addIngredient(0, 0, 3))
        assertTrue(recipeAPI.addIngredient(0, 1, 2))
        assertTrue(recipeAPI.addIngredient(1, 1, 6))
    }

    @Test
    fun listLowStockIngredients() {
        val result =
            ingredientAPI.listLowStockIngredients(5)

        assertTrue(result.contains("Magic Crystal"))
        assertFalse(result.contains("Moon Herb"))
    }

    @Test
    fun listIngredientsAtStockThreshold() {
        val result =
            ingredientAPI.listLowStockIngredients(10)

        assertTrue(result.contains("Moon Herb"))
        assertTrue(result.contains("Magic Crystal"))
    }

    @Test
    fun noLowStockIngredients() {
        val result =
            ingredientAPI.listLowStockIngredients(0)

        assertEquals(
            "No low stock ingredients found",
            result,
        )
    }

    @Test
    fun lowStockReportWithEmptyIngredients() {
        val emptyAPI = IngredientAPI()

        assertEquals(
            "No low stock ingredients found",
            emptyAPI.listLowStockIngredients(5),
        )
    }

    @Test
    fun listLowStockPotions() {
        healingPotion.quantity = 10
        manaPotion.quantity = 2

        val result =
            potionAPI.listLowStockPotions(5)

        assertTrue(result.contains("Mana Potion"))
        assertFalse(result.contains("Healing Potion"))
    }

    @Test
    fun listPotionsWithZeroStock() {
        val result =
            potionAPI.listLowStockPotions(0)

        assertTrue(result.contains("Healing Potion"))
        assertTrue(result.contains("Mana Potion"))
    }

    @Test
    fun noLowStockPotions() {
        healingPotion.quantity = 10
        manaPotion.quantity = 10

        assertEquals(
            "No low stock potions found",
            potionAPI.listLowStockPotions(5),
        )
    }

    @Test
    fun lowStockReportWithEmptyPotions() {
        val emptyAPI = PotionAPI()

        assertEquals(
            "No low stock potions found",
            emptyAPI.listLowStockPotions(5),
        )
    }

    @Test
    fun calculateIngredientInventoryValue() {
        assertEquals(
            180.00,
            ingredientAPI.totalInventoryValue(),
            0.001,
        )
    }

    @Test
    fun calculatePotionInventoryValue() {
        healingPotion.quantity = 2
        manaPotion.quantity = 3

        assertEquals(
            180.00,
            potionAPI.totalInventoryValue(),
            0.001,
        )
    }

    @Test
    fun calculateEmptyIngredientInventoryValue() {
        val emptyAPI = IngredientAPI()

        assertEquals(
            0.00,
            emptyAPI.totalInventoryValue(),
            0.001,
        )
    }

    @Test
    fun calculateEmptyPotionInventoryValue() {
        val emptyAPI = PotionAPI()

        assertEquals(
            0.00,
            emptyAPI.totalInventoryValue(),
            0.001,
        )
    }

    @Test
    fun calculatePotionValueWithZeroStock() {
        assertEquals(
            0.00,
            potionAPI.totalInventoryValue(),
            0.001,
        )
    }

    @Test
    fun calculateInventoryValueAfterCrafting() {
        assertTrue(craftingService.craftPotion(0))

        assertEquals(
            113.50,
            ingredientAPI.totalInventoryValue(),
            0.001,
        )

        assertEquals(
            30.00,
            potionAPI.totalInventoryValue(),
            0.001,
        )
    }

    @Test
    fun listCraftablePotions() {
        val result =
            craftingService.listCraftablePotions()

        assertTrue(result.contains("Healing Recipe"))
        assertTrue(result.contains("Healing Potion"))
        assertFalse(result.contains("Mana Recipe"))
    }

    @Test
    fun listUnavailableRecipes() {
        val result =
            craftingService.listUnavailableRecipes()

        assertTrue(result.contains("Mana Recipe"))
        assertFalse(result.contains("Healing Recipe"))

        assertTrue(
            result.contains(
                "Not enough Magic Crystal. Required: 6, Available: 5.",
            ),
        )
    }

    @Test
    fun noCraftablePotions() {
        moonHerb.quantity = 0
        magicCrystal.quantity = 0

        assertEquals(
            "No craftable potions found",
            craftingService.listCraftablePotions(),
        )
    }

    @Test
    fun noUnavailableRecipes() {
        magicCrystal.quantity = 10

        assertEquals(
            "No unavailable recipes found",
            craftingService.listUnavailableRecipes(),
        )
    }

    @Test
    fun reportsWithEmptyRecipes() {
        recipeAPI.delete(0)
        recipeAPI.delete(1)

        assertEquals(
            "No craftable potions found",
            craftingService.listCraftablePotions(),
        )

        assertEquals(
            "No unavailable recipes found",
            craftingService.listUnavailableRecipes(),
        )
    }

    @Test
    fun reportsDoNotChangeInventory() {
        val originalMoonHerb = moonHerb.copy()
        val originalMagicCrystal = magicCrystal.copy()

        val originalHealingPotion = healingPotion.copy()
        val originalManaPotion = manaPotion.copy()

        ingredientAPI.listLowStockIngredients(5)
        potionAPI.listLowStockPotions(5)

        ingredientAPI.totalInventoryValue()
        potionAPI.totalInventoryValue()

        craftingService.listCraftablePotions()
        craftingService.listUnavailableRecipes()

        assertEquals(2, ingredientAPI.numberOfIngredients())
        assertEquals(2, potionAPI.numberOfPotions())
        assertEquals(2, recipeAPI.numberOfRecipes())

        assertEquals(
            originalMoonHerb,
            ingredientAPI.findIngredient(0),
        )

        assertEquals(
            originalMagicCrystal,
            ingredientAPI.findIngredient(1),
        )

        assertEquals(
            originalHealingPotion,
            potionAPI.findPotion(0),
        )

        assertEquals(
            originalManaPotion,
            potionAPI.findPotion(1),
        )
    }
}
