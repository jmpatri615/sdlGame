package com.kitcheninventory.domain.model

data class DietPreference(
    val id: Long = 0,
    val dietType: DietType,
    val isActive: Boolean = true,
    val allergies: List<String> = emptyList(),
    val calorieTarget: Int = 0,
    val notes: String = ""
)

enum class DietType(val displayName: String) {
    NONE("No Restriction"),
    VEGAN("Vegan"),
    VEGETARIAN("Vegetarian"),
    PESCATARIAN("Pescatarian"),
    KETO("Keto"),
    PALEO("Paleo"),
    GLUTEN_FREE("Gluten-Free"),
    DAIRY_FREE("Dairy-Free"),
    LOW_CARB("Low Carb"),
    LOW_FAT("Low Fat"),
    MEDITERRANEAN("Mediterranean"),
    WHOLE30("Whole30"),
    HIGH_PROTEIN("High Protein")
}
