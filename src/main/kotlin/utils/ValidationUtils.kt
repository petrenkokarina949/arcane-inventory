package ie.setu.utils

import ie.setu.models.Ingredient
import ie.setu.models.Potion
import ie.setu.models.Recipe
import java.util.Locale

val categories =
    arrayOf(
        "Herb",
        "Mineral",
        "Monster Part",
        "Magical Essence",
        "Fungi",
    )

val rarities =
    arrayOf(
        "Common",
        "Uncommon",
        "Rare",
        "Epic",
        "Legendary",
    )

val potionCategories =
    arrayOf(
        "Healing",
        "Mana",
        "Buff",
        "Resistance",
        "Poison",
    )

fun isValidName(name: String): Boolean = name.isNotBlank() && name.any { it.isLetter() }

fun isValidCategory(category: String): Boolean = category in categories

fun isValidRarity(rarity: String): Boolean = rarity in rarities

fun isValidQuantity(quantity: Int): Boolean = quantity >= 0

fun isValidPrice(price: Double): Boolean = price.isFinite() && price >= 0

fun isValidIngredient(ingredient: Ingredient): Boolean =
    isValidName(ingredient.name) &&
        isValidCategory(ingredient.category) &&
        isValidRarity(ingredient.rarity) &&
        isValidQuantity(ingredient.quantity) &&
        isValidPrice(ingredient.price)

fun formatPrice(price: Double): String = String.format(Locale.US, "%.2f", price)

fun isValidPotionCategory(category: String): Boolean = category in potionCategories

fun isValidEffect(effect: String): Boolean = effect.isNotBlank()

fun isValidPotion(potion: Potion): Boolean =
    isValidName(potion.name) &&
        isValidPotionCategory(potion.category) &&
        isValidRarity(potion.rarity) &&
        isValidEffect(potion.effect) &&
        isValidQuantity(potion.quantity) &&
        isValidPrice(potion.price)

fun isValidRecipeQuantity(quantity: Int): Boolean = quantity > 0

fun isValidRecipe(recipe: Recipe): Boolean =
    isValidName(recipe.name) &&
        recipe.potionId >= 0 &&
        recipe.ingredients.all { ingredient ->
            ingredient.ingredientId >= 0 &&
                isValidRecipeQuantity(ingredient.quantity)
        } &&
        recipe.ingredients
            .distinctBy { ingredient ->
                ingredient.ingredientId
            }.size == recipe.ingredients.size
