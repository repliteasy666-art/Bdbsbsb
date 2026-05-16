package com.skinai.app.routine

import com.skinai.app.domain.model.ProductCategory
import com.skinai.app.domain.model.RoutinePhase
import com.skinai.app.domain.model.SkinConcern
import com.skinai.app.domain.model.SkinProfile
import com.skinai.app.domain.model.SkinType
import com.skinai.app.routine.Ingredients as I

/**
 * Encodes the spec's skincare decision logic.
 *
 * Rules (verbatim from spec):
 *  - Acne → salicylic / benzoyl peroxide / retinoid (controlled)
 *  - Barrier damage → no acids; ceramides + panthenol
 *  - Oily → oil control + lightweight hydration
 *  - Dry → lipid repair + humectants
 *  - Pigmentation → vit C / niacinamide / SPF enforcement
 *  - Sensitive → fragrance-free + minimal actives
 *
 * The output is a [Plan] with desired ingredient targets per slot. The
 * routine builder then matches user-owned products to those slots and
 * picks fallback recommendations from the catalog.
 */
object DecisionRules {

    data class SlotTarget(
        val phase: RoutinePhase,
        val category: ProductCategory,
        val purpose: String,
        val ingredientFocus: List<String>,
        /** True if barrier+sensitive constraints should override actives in this slot. */
        val barrierFirst: Boolean = false,
        val order: Int
    )

    data class Plan(
        val slots: List<SlotTarget>,
        val avoid: Set<String>,
        val barrierMode: Boolean,
        val sensitiveMode: Boolean
    )

    fun buildPlan(profile: SkinProfile): Plan {
        val barrierMode = isBarrierMode(profile)
        val sensitiveMode = profile.skinType == SkinType.SENSITIVE ||
            profile.severityFor(SkinConcern.IRRITATED_REACTIVE) >= 50

        val avoid = mutableSetOf<String>()
        if (barrierMode) avoid.addAll(I.BARRIER_UNSAFE)
        if (sensitiveMode) avoid.addAll(I.SENSITIVE_UNSAFE)

        // ---------- AM ----------
        val am = mutableListOf<SlotTarget>()
        var idx = 0

        am += SlotTarget(
            phase = RoutinePhase.AM,
            category = ProductCategory.CLEANSER,
            purpose = "Refresh skin, remove overnight oil",
            ingredientFocus = cleanserFocus(profile, barrierMode),
            order = idx++
        )

        am += SlotTarget(
            phase = RoutinePhase.AM,
            category = ProductCategory.TONER,
            purpose = "Hydrate and prep the barrier",
            ingredientFocus = listOf(I.HYALURONIC_ACID, I.GLYCERIN, I.PANTHENOL),
            order = idx++
        )

        am += SlotTarget(
            phase = RoutinePhase.AM,
            category = ProductCategory.SERUM,
            purpose = amSerumPurpose(profile, barrierMode),
            ingredientFocus = amSerumFocus(profile, barrierMode, sensitiveMode),
            barrierFirst = barrierMode,
            order = idx++
        )

        am += SlotTarget(
            phase = RoutinePhase.AM,
            category = ProductCategory.MOISTURIZER,
            purpose = "Lock in hydration; reinforce barrier",
            ingredientFocus = moisturizerFocus(profile),
            order = idx++
        )

        am += SlotTarget(
            phase = RoutinePhase.AM,
            category = ProductCategory.SUNSCREEN,
            purpose = "Daily UV protection (mandatory)",
            ingredientFocus = listOf(I.SPF),
            order = idx++
        )

        // ---------- PM ----------
        val pm = mutableListOf<SlotTarget>()
        idx = 0

        pm += SlotTarget(
            phase = RoutinePhase.PM,
            category = ProductCategory.CLEANSER,
            purpose = "Remove SPF, sebum, and pollution",
            ingredientFocus = cleanserFocus(profile, barrierMode),
            order = idx++
        )

        pm += SlotTarget(
            phase = RoutinePhase.PM,
            category = ProductCategory.TONER,
            purpose = "Soothe and hydrate",
            ingredientFocus = listOf(I.CENTELLA, I.PANTHENOL, I.HYALURONIC_ACID),
            order = idx++
        )

        pm += SlotTarget(
            phase = RoutinePhase.PM,
            category = ProductCategory.TREATMENT,
            purpose = pmTreatmentPurpose(profile, barrierMode),
            ingredientFocus = pmTreatmentFocus(profile, barrierMode, sensitiveMode),
            barrierFirst = barrierMode,
            order = idx++
        )

        pm += SlotTarget(
            phase = RoutinePhase.PM,
            category = ProductCategory.MOISTURIZER,
            purpose = "Hydration repair + barrier support",
            ingredientFocus = moisturizerFocus(profile) + listOf(I.CERAMIDES, I.PANTHENOL),
            order = idx++
        )

        return Plan(
            slots = am + pm,
            avoid = avoid,
            barrierMode = barrierMode,
            sensitiveMode = sensitiveMode
        )
    }

    // ---------- Slot focus selectors ----------

    private fun isBarrierMode(p: SkinProfile): Boolean =
        p.severityFor(SkinConcern.BARRIER_DAMAGE) >= 50 ||
        p.severityFor(SkinConcern.OVER_EXFOLIATION) >= 50 ||
        p.severityFor(SkinConcern.FLAKY_PEELING) >= 60 ||
        p.severityFor(SkinConcern.BURNING_STINGING) >= 50

    private fun cleanserFocus(p: SkinProfile, barrier: Boolean): List<String> = when {
        barrier -> listOf(I.GLYCERIN, I.CENTELLA, I.PANTHENOL)
        p.skinType == SkinType.OILY -> listOf(I.SALICYLIC_ACID, I.NIACINAMIDE)
        p.skinType == SkinType.DRY -> listOf(I.GLYCERIN, I.SQUALANE, I.CERAMIDES)
        p.skinType == SkinType.SENSITIVE -> listOf(I.CENTELLA, I.PANTHENOL)
        else -> listOf(I.GLYCERIN, I.NIACINAMIDE)
    }

    private fun amSerumPurpose(p: SkinProfile, barrier: Boolean): String = when {
        barrier -> "Calm and rebuild the barrier"
        p.severityFor(SkinConcern.DARK_SPOTS) >= 50 ||
            p.severityFor(SkinConcern.UNEVEN_TONE) >= 50 -> "Brightening & antioxidant defense"
        p.severityFor(SkinConcern.REDNESS) >= 50 -> "Reduce redness and even tone"
        else -> "Antioxidant defense + hydration"
    }

    private fun amSerumFocus(
        p: SkinProfile,
        barrier: Boolean,
        sensitive: Boolean
    ): List<String> {
        if (barrier) return listOf(I.CENTELLA, I.PANTHENOL, I.MADECASSOSIDE, I.NIACINAMIDE)
        val focus = mutableListOf<String>()
        val pigmentation = listOf(
            SkinConcern.DARK_SPOTS, SkinConcern.UNEVEN_TONE,
            SkinConcern.MELASMA, SkinConcern.SUN_DAMAGE,
            SkinConcern.POST_ACNE_PIH
        ).maxOf { p.severityFor(it) }
        if (pigmentation >= 40 && !sensitive) focus += I.VITAMIN_C
        focus += I.NIACINAMIDE
        if (p.severityFor(SkinConcern.REDNESS) >= 40) focus += I.CENTELLA
        if (pigmentation >= 60) focus += I.ALPHA_ARBUTIN
        focus += I.HYALURONIC_ACID
        return focus.distinct()
    }

    private fun pmTreatmentPurpose(p: SkinProfile, barrier: Boolean): String = when {
        barrier -> "Pause actives — focus on barrier repair"
        topAcneSeverity(p) >= 50 -> "Target acne and clear congestion"
        p.severityFor(SkinConcern.FINE_LINES) >= 50 ||
            p.severityFor(SkinConcern.LOSS_OF_FIRMNESS) >= 50 -> "Stimulate cell turnover (controlled retinoid)"
        topPigmentation(p) >= 50 -> "Fade pigmentation overnight"
        else -> "Maintain skin health"
    }

    private fun pmTreatmentFocus(
        p: SkinProfile,
        barrier: Boolean,
        sensitive: Boolean
    ): List<String> {
        if (barrier) return listOf(I.CERAMIDES, I.PANTHENOL, I.CENTELLA, I.MADECASSOSIDE)
        val acne = topAcneSeverity(p)
        val aging = maxOf(
            p.severityFor(SkinConcern.FINE_LINES),
            p.severityFor(SkinConcern.LOSS_OF_FIRMNESS),
            p.severityFor(SkinConcern.SAGGING)
        )
        val pigmentation = topPigmentation(p)

        val focus = mutableListOf<String>()
        if (acne >= 50) {
            if (sensitive) focus += I.AZELAIC_ACID else focus += I.SALICYLIC_ACID
            if (acne >= 70 && !sensitive) focus += I.BENZOYL_PEROXIDE
            focus += I.NIACINAMIDE
        } else if (aging >= 50 && !sensitive) {
            focus += if (sensitive) I.RETINAL else I.RETINOL
            focus += I.PANTHENOL
        } else if (pigmentation >= 50) {
            focus += I.AZELAIC_ACID
            focus += I.TRANEXAMIC_ACID
            focus += I.NIACINAMIDE
        } else {
            focus += I.NIACINAMIDE
            focus += I.PANTHENOL
        }
        return focus.distinct()
    }

    private fun moisturizerFocus(p: SkinProfile): List<String> = when (p.skinType) {
        SkinType.OILY -> listOf(I.NIACINAMIDE, I.GLYCERIN, I.HYALURONIC_ACID)
        SkinType.DRY -> listOf(I.CERAMIDES, I.SQUALANE, I.PANTHENOL, I.UREA)
        SkinType.DEHYDRATED -> listOf(I.HYALURONIC_ACID, I.GLYCERIN, I.PANTHENOL)
        SkinType.COMBINATION -> listOf(I.NIACINAMIDE, I.GLYCERIN, I.HYALURONIC_ACID)
        SkinType.SENSITIVE -> listOf(I.CENTELLA, I.PANTHENOL, I.CERAMIDES)
        SkinType.NORMAL -> listOf(I.GLYCERIN, I.HYALURONIC_ACID, I.NIACINAMIDE)
    }

    private fun topAcneSeverity(p: SkinProfile): Int = listOf(
        SkinConcern.FOREHEAD_ACNE, SkinConcern.CHEEK_ACNE, SkinConcern.CHIN_ACNE,
        SkinConcern.JAWLINE_ACNE, SkinConcern.NOSE_ACNE, SkinConcern.CYSTIC_ACNE,
        SkinConcern.RECURRENT_BREAKOUTS
    ).maxOf { p.severityFor(it) }

    private fun topPigmentation(p: SkinProfile): Int = listOf(
        SkinConcern.DARK_SPOTS, SkinConcern.UNEVEN_TONE,
        SkinConcern.MELASMA, SkinConcern.SUN_DAMAGE, SkinConcern.POST_ACNE_PIH
    ).maxOf { p.severityFor(it) }
}
