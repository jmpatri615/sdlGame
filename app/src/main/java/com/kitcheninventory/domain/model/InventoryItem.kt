package com.kitcheninventory.domain.model

import java.time.LocalDate

data class InventoryItem(
    val id: Long = 0,
    val name: String,
    val category: FoodCategory,
    val quantity: Double,
    val unit: MeasureUnit,
    val location: StorageLocation,
    val dateAdded: LocalDate = LocalDate.now(),
    val expirationDate: LocalDate? = null,
    val imageUri: String? = null,
    val notes: String = ""
) {
    val isExpired: Boolean
        get() = expirationDate?.isBefore(LocalDate.now()) == true

    val isExpiringSoon: Boolean
        get() = expirationDate?.let {
            val threeDaysFromNow = LocalDate.now().plusDays(3)
            it.isAfter(LocalDate.now()) && it.isBefore(threeDaysFromNow)
        } == true

    val daysUntilExpiration: Long?
        get() = expirationDate?.let {
            java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), it)
        }
}

enum class FoodCategory(val displayName: String) {
    PRODUCE("Produce"),
    DAIRY("Dairy"),
    MEAT("Meat & Poultry"),
    SEAFOOD("Seafood"),
    GRAINS("Grains & Bread"),
    CANNED("Canned Goods"),
    FROZEN("Frozen"),
    CONDIMENTS("Condiments & Sauces"),
    SPICES("Spices & Herbs"),
    SNACKS("Snacks"),
    BEVERAGES("Beverages"),
    BAKING("Baking"),
    OILS("Oils & Vinegars"),
    NUTS("Nuts & Seeds"),
    LEGUMES("Legumes"),
    PASTA("Pasta & Noodles"),
    OTHER("Other")
}

enum class StorageLocation(val displayName: String) {
    FRIDGE("Fridge"),
    FREEZER("Freezer"),
    PANTRY("Pantry"),
    CABINET("Cabinet"),
    COUNTER("Counter"),
    OTHER("Other")
}

enum class MeasureUnit(val displayName: String, val abbreviation: String) {
    PIECES("Pieces", "pcs"),
    POUNDS("Pounds", "lb"),
    OUNCES("Ounces", "oz"),
    GRAMS("Grams", "g"),
    KILOGRAMS("Kilograms", "kg"),
    CUPS("Cups", "cup"),
    TABLESPOONS("Tablespoons", "tbsp"),
    TEASPOONS("Teaspoons", "tsp"),
    LITERS("Liters", "L"),
    MILLILITERS("Milliliters", "mL"),
    GALLONS("Gallons", "gal"),
    QUARTS("Quarts", "qt"),
    PINTS("Pints", "pt"),
    BUNCH("Bunch", "bunch"),
    CAN("Can", "can"),
    BOTTLE("Bottle", "bottle"),
    BAG("Bag", "bag"),
    BOX("Box", "box"),
    JAR("Jar", "jar"),
    PACKAGE("Package", "pkg")
}
