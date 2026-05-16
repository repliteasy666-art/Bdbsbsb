package com.skinai.app.product

import com.skinai.app.domain.model.Product
import com.skinai.app.domain.model.SkinProfile
import com.skinai.app.routine.IngredientCompatibility

/**
 * Higher-level helpers for the Products screen.
 *
 * - Tag user's owned products as compatible / incompatible / redundant for the
 *   current skin profile.
 * - Suggest "missing essentials" the user should consider buying.
 */
object ProductIntelligence {

    enum class Tag { OK, INCOMPATIBLE, REDUNDANT }

    data class Tagged(val product: Product, val tag: Tag, val reason: String)

    fun tagOwned(profile: SkinProfile, owned: List<Product>): List<Tagged> {
        val barrierMode =
            profile.severityFor(com.skinai.app.domain.model.SkinConcern.BARRIER_DAMAGE) >= 50

        return owned.map { p ->
            when {
                IngredientCompatibility.isUnsafe(p, profile.skinType, barrierMode) ->
                    Tagged(p, Tag.INCOMPATIBLE, "Contains actives unsafe for your current skin state.")

                IngredientCompatibility.isRedundant(
                    p, owned.filter { it != p }
                ) -> Tagged(p, Tag.REDUNDANT, "Functionally overlaps another product you own.")

                else -> Tagged(p, Tag.OK, "Compatible with your routine.")
            }
        }
    }

    /**
     * Returns slot categories the user is missing for their current routine.
     * Used by the Products screen to render an "Essentials to add" section.
     */
    fun missingEssentials(owned: List<Product>): List<com.skinai.app.domain.model.ProductCategory> {
        val ownedCats = owned.filter { it.owned }.map { it.category }.toSet()
        val essentials = listOf(
            com.skinai.app.domain.model.ProductCategory.CLEANSER,
            com.skinai.app.domain.model.ProductCategory.MOISTURIZER,
            com.skinai.app.domain.model.ProductCategory.SUNSCREEN
        )
        return essentials.filterNot { it in ownedCats }
    }
}
