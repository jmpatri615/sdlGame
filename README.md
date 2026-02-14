# Kitchen Inventory

An Android app that helps you manage your kitchen inventory using photo recognition, get recipe suggestions based on what you have, plan meals around your dietary preferences, and track food waste to reduce it over time.

## Features

### Inventory Management
- **Photo scanning**: Take pictures of food items to automatically recognize and add them to your inventory using ML Kit image labeling
- **Manual entry**: Add items manually with category, quantity, unit, and storage location
- **Storage locations**: Organize by fridge, freezer, pantry, cabinet, or counter
- **Expiration tracking**: Get alerts for items expiring soon or already expired
- **Search & filter**: Find items by name, category, or storage location
- **Quick quantity adjustment**: Increment/decrement item quantities directly from the list

### Recipe Suggestions
- **Ingredient matching**: See what percentage of each recipe's ingredients you already have
- **"Ready to Make"**: Highlights recipes you can cook right now with available ingredients
- **Expiring item priority**: Suggests recipes that use items about to expire
- **Diet filtering**: Recipes are filtered by your active diet preferences
- **12 built-in recipes** spanning multiple cuisines, with the ability to add your own
- **Favorite recipes**: Mark recipes as favorites for quick access

### Meal Planning
- **Weekly view**: Plan breakfast, lunch, dinner, and snacks for each day of the week
- **Auto-generate**: Automatically generate a full week's meal plan based on your inventory, recipes, and dietary preferences
- **Shopping list**: Generate a shopping list of missing ingredients for your planned meals
- **Completion tracking**: Mark meals as completed throughout the week

### Diet Preferences
- **13 diet types**: Vegan, Vegetarian, Keto, Paleo, Gluten-Free, Mediterranean, High Protein, and more
- **Allergy tracking**: Specify food allergies to filter out unsafe recipes
- **Calorie targets**: Set daily calorie goals
- **Multiple active diets**: Enable/disable diet preferences as needed

### Food Waste Tracking
- **Photo-based removal**: Take pictures of food being thrown away to log waste
- **Waste reasons**: Track why items were wasted (expired, spoiled, leftover, overcooked, etc.)
- **Cost tracking**: Estimate and track the monetary cost of food waste
- **Statistics dashboard**: View waste by category, reason, and weekly trends
- **Smart recommendations**: Get personalized tips to reduce waste based on your patterns

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose with Material 3
- **Architecture**: MVVM with Repository pattern
- **Database**: Room (SQLite)
- **Dependency Injection**: Hilt (Dagger)
- **Image Recognition**: Google ML Kit Image Labeling
- **Camera**: CameraX + ActivityResultContracts
- **Image Loading**: Coil
- **Navigation**: Jetpack Navigation Compose

## Project Structure

```
app/src/main/java/com/kitcheninventory/
├── di/                          # Hilt dependency injection modules
├── data/
│   ├── local/
│   │   ├── dao/                 # Room DAO interfaces
│   │   ├── database/            # Database, converters, mappers
│   │   └── entity/              # Room entity classes
│   └── repository/              # Repository implementations
├── domain/
│   └── model/                   # Domain models and enums
├── service/                     # Business logic services
│   ├── FoodRecognitionService   # ML Kit food recognition
│   ├── RecipeSuggestionEngine   # Recipe matching & suggestions
│   └── MealPlanGenerator        # Auto meal plan generation
├── ui/
│   ├── components/              # Reusable Compose components
│   ├── navigation/              # Navigation graph
│   ├── screens/
│   │   ├── camera/              # Photo capture & food recognition
│   │   ├── foodwaste/           # Waste tracking & statistics
│   │   ├── inventory/           # Inventory list & management
│   │   ├── mealplan/            # Weekly meal planning
│   │   ├── recipes/             # Recipe browsing & suggestions
│   │   └── settings/            # Diet preferences & settings
│   └── theme/                   # Material 3 theming
├── KitchenInventoryApp.kt       # Application class
└── MainActivity.kt              # Main entry point
```

## Building

1. Open the project in Android Studio
2. Sync Gradle files
3. Build and run on an Android device or emulator (API 26+)

## Requirements

- Android 8.0 (API 26) or higher
- Camera access for photo scanning
- No internet required - all data stored locally
