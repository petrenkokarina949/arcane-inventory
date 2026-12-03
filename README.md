
# Arcane Inventory

## Project Overview

Arcane Inventory is a Kotlin console application designed to manage magical ingredients, potions, recipes and inventory in a fantasy alchemy workshop.

The project demonstrates object-oriented programming, Kotlin collections, lambdas, data persistence, unit testing and automated builds.

## Features

- Ingredient and potion management (CRUD).
- Recipe management with multiple ingredients.
- Search by name and filtering by category and rarity.
- Potion crafting based on available ingredients.
- Automatic inventory updates after crafting.
- Low stock and inventory value reports.
- Reports for craftable potions and unavailable recipes.
- Interactive console menus and input validation.
- Saving and loading data using JSON files.

## Technologies

- Kotlin
- JDK 25
- Gradle
- IntelliJ IDEA
- Git and GitHub
- Jackson
- JUnit
- JaCoCo
- KDoc and Dokka
- Ktlint
- GitHub Actions

## Project Structure

- `models` - Data classes for ingredients, potions and recipes.
- `controllers` - CRUD operations, searching, filtering and reports.
- `services` - Potion crafting and business logic.
- `persistence` - Saving and loading JSON data.
- `menus` - Console menus and user interaction.
- `utils` - Input handling, validation and formatting.
- `ApplicationContext.kt` - Initialisation of shared application components.
- `Main.kt` - Main menu and application entry point.

## Getting Started

1. Clone the repository.
2. Open the project in IntelliJ IDEA.
3. Configure JDK 25 and synchronise Gradle.
4. Run the main function in `Main.kt`.

## Running the Application

The application can also be started from the terminal using the executable JAR file.

Build the JAR:

```powershell
.\gradlew.bat jar
```

Run the application:

```powershell
java -jar build/libs/arcane-inventory-1.0-SNAPSHOT.jar
```

The Fat JAR contains the dependencies required to run the application.

## Data Persistence

Application data is stored in three JSON files:

- `ingredients.json`
- `potions.json`
- `recipes.json`

Data can be saved and loaded using the options in the main menu.

## Testing

The project contains 147 automated unit tests covering CRUD operations, validation, searching, filtering, crafting, persistence and reports.

All 147 tests passed successfully during the latest build.

JaCoCo is used to measure code coverage:

- Controllers: 94%
- Services: 96%
- Models: 97%
- Persistence: 100%
- Overall instruction coverage: 53%

Console menus are tested manually.

## Gradle Tasks

- `build` - Build and verify the project.
- `test` - Run unit tests.
- `jacocoTestReport` - Generate code coverage reports.
- `dokkaGenerate` - Generate project documentation.
- `ktlintCheck` - Check code formatting.
- `ktlintFormat` - Format Kotlin code.
- `jar` - Create the executable Fat JAR.
- `generateProjectReport` - Build the project and collect reports, documentation and the executable JAR.

## GitHub Actions

GitHub Actions automatically builds and tests the project when changes are pushed or a pull request is created.

The workflow also generates documentation, coverage reports and the executable JAR.

These files are collected using the custom `generateProjectReport` Gradle task and uploaded as a GitHub Actions artifact.

## Development Workflow

The project was developed using GitHub Issues, feature branches, commits and pull requests.

## Development Status

The core application features have been implemented and tested. The project is ready for final release preparation.

## Project Documentation

The API documentation is generated using Dokka and automatically
published to GitHub Pages using GitHub Actions.

[View API Documentation](https://petrenkokarina949.github.io/arcane-inventory/)