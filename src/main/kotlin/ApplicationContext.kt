package ie.setu

import ie.setu.controllers.IngredientAPI
import ie.setu.controllers.PotionAPI
import ie.setu.controllers.RecipeAPI
import ie.setu.persistence.JSONSerializer
import ie.setu.services.CraftingService
import java.io.File

object ApplicationContext {
    val ingredientAPI =
        IngredientAPI(
            JSONSerializer(File("ingredients.json")),
        )

    val potionAPI =
        PotionAPI(
            JSONSerializer(File("potions.json")),
        )

    val recipeAPI =
        RecipeAPI(
            ingredientAPI,
            potionAPI,
            JSONSerializer(File("recipes.json")),
        )

    val craftingService =
        CraftingService(
            ingredientAPI,
            potionAPI,
            recipeAPI,
        )
}
