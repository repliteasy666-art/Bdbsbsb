package com.skinai.app.routine

import com.skinai.app.domain.model.Product
import com.skinai.app.domain.model.SkinType

/**
 * Pure-function compatibility checker. No state, easy to unit-test.
 *
 * Use cases:
 *  - Check whether two products can layer in the same routine block.
 *  - Filter products that are unsafe for a given skin profile.
 *  - Detect functional redundancy ("you already have a salicylic acid product").
 */
object IngredientCompatibility {

    /** True if any ingredient in [a] conflicts with any ingredient in [b]. */
    fun conflict(a: List<String>, b: List<String>): Boolean {
        for (x in a) for (y in b) {
            if (x == y) continue
            if (Ingredients.CONFLICTS.contains(setOf(x, y))) return true
        }
        return false
    }

    /** True if [product] is unsafe for [skinType] / barrier-damaged users. */
    fun isUnsafe(
        product: Product,
        skinType: SkinType,
        barrierDamaged: Boolean
    ): Boolean {
        if (barrierDamaged && product.keyIngredients.any { it in Ingredients.BARRIER_UNSAFE }) return true
        if (skinType == SkinType.SENSITIVE && !product.sensitiveSafe &&
            product.keyIngredients.any { it in Ingredients.SENSITIVE_UNSAFE }) return true
        return false
    }

    /**
     * If [candidate] is functionally redundant given [existing] products
     * (e.g. another exfoliating acid already in the routine), return true.
     */
    fun isRedundant(candidate: Product, existing: List<Product>): Boolean {
        val existingSlugs = existing.flatMap { it.keyIngredients }.toSet()
        for (group in Ingredients.FUNCTIONAL_DUPLICATES) {
            val candHits = candidate.keyIngredients.any { it in group }
            val existingHits = existingSlugs.any { it in group }
            if (candHits && existingHits) return true
        }
        return false
    }
}
