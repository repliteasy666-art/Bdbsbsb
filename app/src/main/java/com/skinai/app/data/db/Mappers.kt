package com.skinai.app.data.db

import com.skinai.app.domain.model.Ownership
import com.skinai.app.domain.model.Product
import com.skinai.app.domain.model.Routine
import com.skinai.app.domain.model.RoutineStep
import com.skinai.app.domain.model.SkinProfile

// ----- Skin profile -----

fun SkinProfileEntity.toDomain(): SkinProfile = SkinProfile(
    id = id,
    skinType = skinType,
    concernScores = concernScores,
    regionScores = regionScores,
    topConcerns = topConcerns,
    lightingQuality = lightingQuality,
    confidence = confidence,
    createdAt = createdAt
)

fun SkinProfile.toEntity(): SkinProfileEntity = SkinProfileEntity(
    id = id,
    skinType = skinType,
    concernScores = concernScores,
    regionScores = regionScores,
    topConcerns = topConcerns,
    lightingQuality = lightingQuality,
    confidence = confidence,
    createdAt = createdAt
)

// ----- Product -----

fun ProductEntity.toDomain(): Product = Product(
    id = id, name = name, brand = brand, category = category,
    keyIngredients = keyIngredients, ingredientText = ingredientText,
    sensitiveSafe = sensitiveSafe, acneSafe = acneSafe, barrierSafe = barrierSafe,
    pregnancySafe = pregnancySafe, owned = owned
)

fun Product.toEntity(): ProductEntity = ProductEntity(
    id = id, name = name, brand = brand, category = category,
    keyIngredients = keyIngredients, ingredientText = ingredientText,
    sensitiveSafe = sensitiveSafe, acneSafe = acneSafe, barrierSafe = barrierSafe,
    pregnancySafe = pregnancySafe, owned = owned
)

// ----- Routine -----

fun routineFromEntities(routine: RoutineEntity, steps: List<RoutineStepEntity>, productById: Map<Long, Product>): Routine {
    val mapped = steps.map { s ->
        RoutineStep(
            order = s.orderIndex,
            phase = s.phase,
            category = s.category,
            purpose = s.purpose,
            ingredientFocus = s.ingredientFocus,
            suggestedProduct = s.productId?.let { productById[it] }
                ?: s.productNameSnapshot?.let {
                    Product(name = it, brand = "Recommended",
                        category = s.category, keyIngredients = s.ingredientFocus)
                },
            ownership = runCatching { Ownership.valueOf(s.ownership) }.getOrDefault(Ownership.RECOMMENDED)
        )
    }
    return Routine(
        id = routine.id,
        profileId = routine.profileId,
        amSteps = mapped.filter { it.phase == com.skinai.app.domain.model.RoutinePhase.AM }
            .sortedBy { it.order },
        pmSteps = mapped.filter { it.phase == com.skinai.app.domain.model.RoutinePhase.PM }
            .sortedBy { it.order },
        createdAt = routine.createdAt
    )
}
