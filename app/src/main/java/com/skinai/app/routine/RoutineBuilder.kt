package com.skinai.app.routine

import com.skinai.app.domain.model.Ownership
import com.skinai.app.domain.model.Product
import com.skinai.app.domain.model.ProductCategory
import com.skinai.app.domain.model.Routine
import com.skinai.app.domain.model.RoutinePhase
import com.skinai.app.domain.model.RoutineStep
import com.skinai.app.domain.model.SkinProfile
import com.skinai.app.routine.DecisionRules.SlotTarget

/**
 * Compose a [Routine] from a [SkinProfile] plus the user's catalog and a fallback catalog.
 *
 * For each slot from [DecisionRules.buildPlan]:
 *   1. Try to find the best owned product (most ingredient-target matches, no avoid-list hits).
 *   2. Otherwise, pick a recommended product from the global catalog.
 *   3. Tag with [Ownership]: OWNED / RECOMMENDED / INCOMPATIBLE / REDUNDANT.
 */
class RoutineBuilder {

    fun build(
        profile: SkinProfile,
        ownedProducts: List<Product>,
        catalog: List<Product>
    ): Routine {
        val plan = DecisionRules.buildPlan(profile)

        // Track previously placed products per phase to detect redundancy.
        val placedAm = mutableListOf<Product>()
        val placedPm = mutableListOf<Product>()

        val steps = plan.slots.map { slot ->
            val placed = if (slot.phase == RoutinePhase.AM) placedAm else placedPm
            val match = pickProduct(slot, ownedProducts, catalog, profile, plan, placed)
            match.product?.let { placed += it }
            RoutineStep(
                order = slot.order,
                phase = slot.phase,
                category = slot.category,
                purpose = slot.purpose,
                ingredientFocus = slot.ingredientFocus,
                suggestedProduct = match.product,
                ownership = match.ownership
            )
        }

        return Routine(
            profileId = profile.id,
            amSteps = steps.filter { it.phase == RoutinePhase.AM }.sortedBy { it.order },
            pmSteps = steps.filter { it.phase == RoutinePhase.PM }.sortedBy { it.order }
        )
    }

    private data class Match(val product: Product?, val ownership: Ownership)

    private fun pickProduct(
        slot: SlotTarget,
        owned: List<Product>,
        catalog: List<Product>,
        profile: SkinProfile,
        plan: DecisionRules.Plan,
        placed: List<Product>
    ): Match {
        val barrier = plan.barrierMode

        fun eligible(p: Product): Boolean {
            if (p.category != slot.category) return false
            if (IngredientCompatibility.isUnsafe(p, profile.skinType, barrier)) return false
            if (p.keyIngredients.any { it in plan.avoid }) return false
            return true
        }

        // Owned candidates first
        val ownedCandidates = owned.filter { it.owned && eligible(it) }
        val ownedBest = ownedCandidates.maxByOrNull { score(it, slot) }
        if (ownedBest != null) {
            val redundant = IngredientCompatibility.isRedundant(ownedBest, placed)
            return if (redundant) Match(ownedBest, Ownership.REDUNDANT)
            else Match(ownedBest, Ownership.OWNED)
        }

        // Flag any owned product in this category that is unsafe → user gets a clear warning.
        val unsafeOwned = owned.firstOrNull {
            it.category == slot.category &&
                (IngredientCompatibility.isUnsafe(it, profile.skinType, barrier) ||
                    it.keyIngredients.any { ing -> ing in plan.avoid })
        }
        if (unsafeOwned != null) {
            return Match(unsafeOwned, Ownership.INCOMPATIBLE)
        }

        // Catalog recommendation
        val recommendation = catalog.filter { eligible(it) }
            .maxByOrNull { score(it, slot) }
        return Match(recommendation, if (recommendation != null) Ownership.RECOMMENDED else Ownership.RECOMMENDED)
    }

    private fun score(p: Product, slot: SlotTarget): Int {
        val matches = p.keyIngredients.count { it in slot.ingredientFocus }
        val barrierBoost = if (p.barrierSafe) 1 else 0
        val acneBoost = if (slot.category == ProductCategory.TREATMENT && p.acneSafe) 1 else 0
        val sensitiveBoost = if (p.sensitiveSafe) 1 else 0
        return matches * 4 + barrierBoost + acneBoost + sensitiveBoost
    }
}
