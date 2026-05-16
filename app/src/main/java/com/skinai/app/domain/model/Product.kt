package com.skinai.app.domain.model

/**
 * A skincare product. Catalog items + user-owned items share this model;
 * ownership is tracked separately by [Product.owned].
 */
data class Product(
    val id: Long = 0,
    val name: String,
    val brand: String,
    val category: ProductCategory,
    /** Lowercase ingredient slugs, e.g. "salicylic_acid", "niacinamide". */
    val keyIngredients: List<String>,
    /** Free text used by parser/scanner to back-fill ingredient slugs. */
    val ingredientText: String = "",
    val sensitiveSafe: Boolean = false,
    val acneSafe: Boolean = false,
    val barrierSafe: Boolean = false,
    val pregnancySafe: Boolean = true,
    val owned: Boolean = false
)

enum class ProductCategory(val displayName: String, val phase: RoutinePhase) {
    CLEANSER("Cleanser", RoutinePhase.BOTH),
    TONER("Toner / Essence", RoutinePhase.BOTH),
    SERUM("Serum", RoutinePhase.BOTH),
    TREATMENT("Treatment", RoutinePhase.PM),
    MOISTURIZER("Moisturizer", RoutinePhase.BOTH),
    SUNSCREEN("Sunscreen", RoutinePhase.AM),
    EXFOLIANT("Exfoliant", RoutinePhase.PM),
    EYE_CREAM("Eye cream", RoutinePhase.BOTH),
    MASK("Mask", RoutinePhase.PM)
}

enum class RoutinePhase { AM, PM, BOTH }
