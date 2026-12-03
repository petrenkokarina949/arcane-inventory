package persistence

import ie.setu.controllers.IngredientAPI
import ie.setu.controllers.PotionAPI
import ie.setu.controllers.RecipeAPI
import ie.setu.models.Ingredient
import ie.setu.models.Potion
import ie.setu.models.Recipe
import ie.setu.persistence.JSONSerializer
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PersistenceTest {
    private lateinit var testDirectory: File

    private lateinit var ingredientFile: File
    private lateinit var potionFile: File
    private lateinit var recipeFile: File

    private lateinit var ingredientAPI: IngredientAPI
    private lateinit var potionAPI: PotionAPI
    private lateinit var recipeAPI: RecipeAPI

    private lateinit var moonHerb: Ingredient
    private lateinit var magicCrystal: Ingredient

    private lateinit var healingPotion: Potion
    private lateinit var manaPotion: Potion

    private lateinit var healingRecipe: Recipe
    private lateinit var manaRecipe: Recipe

    @BeforeTest
    fun setup() {
        testDirectory =
            Files.createTempDirectory("arcane-test").toFile()

        ingredientFile = File(testDirectory, "ingredients.json")
        potionFile = File(testDirectory, "potions.json")
        recipeFile = File(testDirectory, "recipes.json")

        ingredientAPI =
            IngredientAPI(JSONSerializer(ingredientFile))

        potionAPI =
            PotionAPI(JSONSerializer(potionFile))

        recipeAPI =
            RecipeAPI(
                ingredientAPI,
                potionAPI,
                JSONSerializer(recipeFile),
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
    }

    @AfterTest
    fun tearDown() {
        testDirectory.deleteRecursively()
    }

    @Test
    fun saveEmptyIngredients() {
        ingredientAPI.store()

        assertTrue(ingredientFile.exists())
    }

    @Test
    fun saveEmptyPotions() {
        potionAPI.store()

        assertTrue(potionFile.exists())
    }

    @Test
    fun saveEmptyRecipes() {
        recipeAPI.store()

        assertTrue(recipeFile.exists())
    }

    @Test
    fun loadEmptyIngredients() {
        ingredientAPI.store()
        ingredientAPI.load()

        assertEquals(0, ingredientAPI.numberOfIngredients())
    }

    @Test
    fun loadEmptyPotions() {
        potionAPI.store()
        potionAPI.load()

        assertEquals(0, potionAPI.numberOfPotions())
    }

    @Test
    fun loadEmptyRecipes() {
        recipeAPI.store()
        recipeAPI.load()

        assertEquals(0, recipeAPI.numberOfRecipes())
    }

    @Test
    fun saveAndLoadIngredient() {
        assertTrue(ingredientAPI.add(moonHerb))
        ingredientAPI.store()

        val loadedAPI =
            IngredientAPI(JSONSerializer(ingredientFile))

        loadedAPI.load()

        assertEquals(1, loadedAPI.numberOfIngredients())
        assertEquals(moonHerb, loadedAPI.findIngredient(0))
    }

    @Test
    fun saveAndLoadPotion() {
        assertTrue(potionAPI.add(healingPotion))
        potionAPI.store()

        val loadedAPI =
            PotionAPI(JSONSerializer(potionFile))

        loadedAPI.load()

        assertEquals(1, loadedAPI.numberOfPotions())
        assertEquals(healingPotion, loadedAPI.findPotion(0))
    }

    @Test
    fun saveAndLoadRecipeWithIngredients() {
        assertTrue(ingredientAPI.add(moonHerb))
        assertTrue(ingredientAPI.add(magicCrystal))
        assertTrue(potionAPI.add(healingPotion))
        assertTrue(recipeAPI.add(healingRecipe))

        assertTrue(recipeAPI.addIngredient(0, 0, 3))
        assertTrue(recipeAPI.addIngredient(0, 1, 2))

        ingredientAPI.store()
        potionAPI.store()
        recipeAPI.store()

        val loadedIngredientAPI =
            IngredientAPI(JSONSerializer(ingredientFile))

        val loadedPotionAPI =
            PotionAPI(JSONSerializer(potionFile))

        val loadedRecipeAPI =
            RecipeAPI(
                loadedIngredientAPI,
                loadedPotionAPI,
                JSONSerializer(recipeFile),
            )

        loadedIngredientAPI.load()
        loadedPotionAPI.load()
        loadedRecipeAPI.load()

        assertEquals(1, loadedRecipeAPI.numberOfRecipes())
        assertEquals(healingRecipe, loadedRecipeAPI.findRecipe(0))

        assertTrue(loadedRecipeAPI.isIngredientUsed(0))
        assertTrue(loadedRecipeAPI.isIngredientUsed(1))
        assertTrue(loadedRecipeAPI.isPotionUsed(0))
    }

    @Test
    fun ingredientIdContinuesAfterLoading() {
        assertTrue(ingredientAPI.add(moonHerb))
        ingredientAPI.store()

        val loadedAPI =
            IngredientAPI(JSONSerializer(ingredientFile))

        loadedAPI.load()

        assertTrue(loadedAPI.add(magicCrystal))

        assertEquals(1, magicCrystal.id)
        assertEquals(2, loadedAPI.numberOfIngredients())
    }

    @Test
    fun potionIdContinuesAfterLoading() {
        assertTrue(potionAPI.add(healingPotion))
        potionAPI.store()

        val loadedAPI =
            PotionAPI(JSONSerializer(potionFile))

        loadedAPI.load()

        assertTrue(loadedAPI.add(manaPotion))

        assertEquals(1, manaPotion.id)
        assertEquals(2, loadedAPI.numberOfPotions())
    }

    @Test
    fun recipeIdContinuesAfterLoading() {
        assertTrue(potionAPI.add(healingPotion))
        assertTrue(potionAPI.add(manaPotion))
        assertTrue(recipeAPI.add(healingRecipe))

        recipeAPI.store()

        val loadedAPI =
            RecipeAPI(
                ingredientAPI,
                potionAPI,
                JSONSerializer(recipeFile),
            )

        loadedAPI.load()

        assertTrue(loadedAPI.add(manaRecipe))

        assertEquals(1, manaRecipe.id)
        assertEquals(2, loadedAPI.numberOfRecipes())
    }

    @Test
    fun loadMissingIngredientFile() {
        assertFalse(ingredientFile.exists())

        assertFailsWith<Exception> {
            ingredientAPI.load()
        }
    }

    @Test
    fun loadMissingPotionFile() {
        assertFalse(potionFile.exists())

        assertFailsWith<Exception> {
            potionAPI.load()
        }
    }

    @Test
    fun loadMissingRecipeFile() {
        assertFalse(recipeFile.exists())

        assertFailsWith<Exception> {
            recipeAPI.load()
        }
    }

    @Test
    fun loadInvalidIngredientFile() {
        ingredientFile.writeText("Invalid JSON")

        assertFailsWith<Exception> {
            ingredientAPI.load()
        }
    }

    @Test
    fun loadInvalidPotionFile() {
        potionFile.writeText("Invalid JSON")

        assertFailsWith<Exception> {
            potionAPI.load()
        }
    }

    @Test
    fun loadInvalidRecipeFile() {
        recipeFile.writeText("Invalid JSON")

        assertFailsWith<Exception> {
            recipeAPI.load()
        }
    }

    @Test
    fun loadIngredientWithInvalidQuantity() {
        moonHerb.quantity = -1

        val ingredients = arrayListOf(moonHerb)

        JSONSerializer(ingredientFile).write(ingredients)

        assertFailsWith<IllegalArgumentException> {
            ingredientAPI.load()
        }
    }

    @Test
    fun loadRecipeWithMissingPotion() {
        val recipes = arrayListOf(healingRecipe)

        JSONSerializer(recipeFile).write(recipes)

        assertFailsWith<IllegalArgumentException> {
            recipeAPI.load()
        }
    }
}
