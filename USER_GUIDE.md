
# Arcane Inventory - User Guide

## Introduction

Arcane Inventory allows users to manage magical ingredients, potions and recipes in an alchemy workshop.

The application uses a console menu. Enter the number of the required option to navigate through the application.

## Main Menu

1. Manage Ingredients
2. Manage Potions
3. Manage Recipes
4. Inventory and Crafting
5. Save Data
6. Load Data
7. Reports
0. Exit

## Managing Ingredients

Select option 1 from the main menu.

You can add, list, search, update and delete ingredients. You can also view ingredient details and filter ingredients by category or rarity.

Each ingredient contains:

- Name
- Category
- Rarity
- Quantity
- Price
- Description

Ingredient IDs are generated automatically.

## Managing Potions

Select option 2 from the main menu.

You can add, list, search, update and delete potions.

Each potion contains:

- Name
- Category
- Rarity
- Effect
- Quantity
- Price
- Description

Potions can also be filtered by category and rarity.

## Managing Recipes

Select option 3 from the main menu.

Before creating a recipe, make sure that the required ingredients and potion already exist.

Create a recipe by entering its name, potion ID and description.

After creating the recipe, you can add ingredients and specify their required quantities.

You can also update ingredient quantities or remove ingredients from a recipe.

## Crafting Potions

Select option 4 from the main menu.

This menu allows you to view the ingredient inventory, potion inventory and available recipes.

To craft a potion:

1. Select the Craft Potion option.
2. Enter the recipe ID.
3. The application checks the required ingredients.
4. If enough ingredients are available, the potion is crafted.
5. Ingredient quantities are reduced and the potion quantity increases by one.

If there are not enough ingredients, the application displays an error message.

## Example

Create the following ingredients:

- Moon Herb: quantity 10.
- Magic Crystal: quantity 5.

Create a Healing Potion with a quantity of 0.

Create a Healing Recipe linked to the Healing Potion.

Add the following ingredients to the recipe:

- Moon Herb: required quantity 2.
- Magic Crystal: required quantity 1.

After crafting the potion once, the inventory should contain:

- Moon Herb: 8.
- Magic Crystal: 4.
- Healing Potion: 1.

## Reports

Select option 7 from the main menu.

The application provides three reports:

- Low Stock Report: displays ingredients and potions with quantities at or below the selected threshold.
- Inventory Value Report: calculates the total value of the current inventory.
- Craftable Potions Report: displays craftable potions and unavailable recipes.

## Saving and Loading Data

Select option 5 from the main menu to save your data.

The application stores data in three JSON files:

- ingredients.json
- potions.json
- recipes.json

Select option 6 to load previously saved data.

Remember to save your changes before exiting the application.

## Input Validation

The application validates user input and displays error messages when invalid values are entered.

- Names must be valid.
- Categories and rarities must be selected from available options.
- Inventory quantities cannot be negative.
- Prices cannot be negative.
- Recipe ingredient quantities must be greater than zero.
- Ingredients and potions used in recipes cannot be deleted through the menu.

## Exiting the Application

Return to the main menu and select option 0.

Make sure to save your data before exiting.
