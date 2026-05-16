package com.skinai.app.domain.model

/**
 * Full taxonomy of skin concerns the app can detect / score.
 * Grouped by [ConcernCategory] for UI grouping and decision-rule routing.
 */
enum class SkinConcern(val category: ConcernCategory, val label: String) {

    // Texture & Pores
    ENLARGED_PORES(ConcernCategory.TEXTURE_PORES, "Enlarged pores"),
    VISIBLE_PORES(ConcernCategory.TEXTURE_PORES, "Visible pores"),
    CLOGGED_PORES(ConcernCategory.TEXTURE_PORES, "Clogged pores / congestion"),
    SEBACEOUS_FILAMENTS(ConcernCategory.TEXTURE_PORES, "Sebaceous filaments"),
    UNEVEN_TEXTURE(ConcernCategory.TEXTURE_PORES, "Uneven / rough texture"),
    BUMPY_SKIN(ConcernCategory.TEXTURE_PORES, "Bumpy skin / closed comedones"),
    OPEN_COMEDONES(ConcernCategory.TEXTURE_PORES, "Open comedones"),
    BLACKHEADS(ConcernCategory.TEXTURE_PORES, "Blackheads"),
    WHITEHEADS(ConcernCategory.TEXTURE_PORES, "Whiteheads"),

    // Acne mapping
    FOREHEAD_ACNE(ConcernCategory.ACNE, "Forehead acne"),
    CHEEK_ACNE(ConcernCategory.ACNE, "Cheek acne"),
    CHIN_ACNE(ConcernCategory.ACNE, "Chin acne (hormonal)"),
    JAWLINE_ACNE(ConcernCategory.ACNE, "Jawline acne"),
    NOSE_ACNE(ConcernCategory.ACNE, "Nose acne"),
    CYSTIC_ACNE(ConcernCategory.ACNE, "Cystic acne"),
    STRESS_ACNE(ConcernCategory.ACNE, "Stress acne"),
    SWEAT_ACNE(ConcernCategory.ACNE, "Sweat / mask acne"),
    RECURRENT_BREAKOUTS(ConcernCategory.ACNE, "Recurrent breakouts"),
    UNDER_SKIN_BUMPS(ConcernCategory.ACNE, "Under-skin bumps"),

    // Pigmentation & tone
    POST_ACNE_PIE(ConcernCategory.PIGMENTATION, "Post-acne marks (PIE)"),
    POST_ACNE_PIH(ConcernCategory.PIGMENTATION, "Post-acne marks (PIH)"),
    DARK_SPOTS(ConcernCategory.PIGMENTATION, "Dark spots / hyperpigmentation"),
    UNEVEN_TONE(ConcernCategory.PIGMENTATION, "Uneven tone / dullness"),
    REDNESS(ConcernCategory.PIGMENTATION, "Redness / flushing"),
    MELASMA(ConcernCategory.PIGMENTATION, "Melasma"),
    SUN_DAMAGE(ConcernCategory.PIGMENTATION, "Sun spots / UV damage"),

    // Barrier & sensitivity
    IRRITATED_REACTIVE(ConcernCategory.BARRIER, "Irritated / reactive skin"),
    BURNING_STINGING(ConcernCategory.BARRIER, "Burning / stinging / itchy"),
    OVER_EXFOLIATION(ConcernCategory.BARRIER, "Over-exfoliation signs"),
    DEHYDRATION_LINES(ConcernCategory.BARRIER, "Dehydration lines"),
    FLAKY_PEELING(ConcernCategory.BARRIER, "Flaky / peeling skin"),
    BARRIER_DAMAGE(ConcernCategory.BARRIER, "Barrier damage"),

    // Aging & structure
    FINE_LINES(ConcernCategory.AGING, "Fine lines / wrinkles"),
    LOSS_OF_FIRMNESS(ConcernCategory.AGING, "Loss of firmness"),
    SAGGING(ConcernCategory.AGING, "Sagging / laxity"),
    UNDER_EYE_BAGS(ConcernCategory.AGING, "Under-eye bags / dark circles"),
    CREPEY_SKIN(ConcernCategory.AGING, "Texture aging / crepey skin");
}

enum class ConcernCategory(val title: String) {
    TEXTURE_PORES("Texture & Pores"),
    ACNE("Acne"),
    PIGMENTATION("Pigmentation & Tone"),
    BARRIER("Barrier & Sensitivity"),
    AGING("Aging & Structure")
}
