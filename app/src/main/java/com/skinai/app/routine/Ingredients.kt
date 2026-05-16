package com.skinai.app.routine

/**
 * Ingredient slugs and their interaction rules.
 *
 * Slugs are lowercase snake_case to match [Product.keyIngredients].
 * The rules below drive [IngredientCompatibility] which the routine builder
 * uses to filter out unsafe layering combinations.
 */
object Ingredients {

    // Cores
    const val SALICYLIC_ACID = "salicylic_acid"
    const val BENZOYL_PEROXIDE = "benzoyl_peroxide"
    const val GLYCOLIC_ACID = "glycolic_acid"
    const val LACTIC_ACID = "lactic_acid"
    const val MANDELIC_ACID = "mandelic_acid"
    const val AZELAIC_ACID = "azelaic_acid"
    const val RETINOL = "retinol"
    const val RETINAL = "retinal"
    const val ADAPALENE = "adapalene"
    const val VITAMIN_C = "vitamin_c"
    const val NIACINAMIDE = "niacinamide"
    const val ALPHA_ARBUTIN = "alpha_arbutin"
    const val TRANEXAMIC_ACID = "tranexamic_acid"
    const val HYALURONIC_ACID = "hyaluronic_acid"
    const val GLYCERIN = "glycerin"
    const val PANTHENOL = "panthenol"
    const val CERAMIDES = "ceramides"
    const val CENTELLA = "centella_asiatica"
    const val MADECASSOSIDE = "madecassoside"
    const val SQUALANE = "squalane"
    const val ZINC = "zinc"
    const val SPF = "spf"
    const val GREEN_TEA = "green_tea"
    const val ALLANTOIN = "allantoin"
    const val UREA = "urea"

    /**
     * Pairs that should NOT be layered in the same routine block.
     * Symmetric: {a,b} == {b,a}. Used by IngredientCompatibility.conflict().
     */
    val CONFLICTS: Set<Set<String>> = setOf(
        setOf(VITAMIN_C, RETINOL),
        setOf(VITAMIN_C, BENZOYL_PEROXIDE),
        setOf(RETINOL, BENZOYL_PEROXIDE),
        setOf(RETINOL, GLYCOLIC_ACID),
        setOf(RETINOL, SALICYLIC_ACID),
        setOf(RETINAL, GLYCOLIC_ACID),
        setOf(ADAPALENE, GLYCOLIC_ACID),
        setOf(GLYCOLIC_ACID, SALICYLIC_ACID),
        setOf(GLYCOLIC_ACID, LACTIC_ACID)
    )

    /** Ingredients that are aggressive and should be off-limits when barrier is damaged. */
    val BARRIER_UNSAFE: Set<String> = setOf(
        GLYCOLIC_ACID, LACTIC_ACID, SALICYLIC_ACID, MANDELIC_ACID,
        BENZOYL_PEROXIDE, RETINOL, RETINAL, ADAPALENE
    )

    /** Ingredients to avoid for sensitive skin baseline. */
    val SENSITIVE_UNSAFE: Set<String> = setOf(
        BENZOYL_PEROXIDE, GLYCOLIC_ACID, RETINOL
    )

    /** Ingredients that are duplicates of each other functionally (avoid stacking). */
    val FUNCTIONAL_DUPLICATES: List<Set<String>> = listOf(
        setOf(GLYCOLIC_ACID, LACTIC_ACID, MANDELIC_ACID),
        setOf(RETINOL, RETINAL, ADAPALENE),
        setOf(SALICYLIC_ACID, BENZOYL_PEROXIDE)
    )
}
