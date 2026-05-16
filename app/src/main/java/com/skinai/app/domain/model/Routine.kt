package com.skinai.app.domain.model

/**
 * One routine = a list of ordered steps for AM and PM.
 */
data class Routine(
    val id: Long = 0,
    val profileId: Long,
    val amSteps: List<RoutineStep>,
    val pmSteps: List<RoutineStep>,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * A single step in a routine.
 *
 * @param ownership compatibility tag for the user's catalog
 */
data class RoutineStep(
    val order: Int,
    val phase: RoutinePhase,
    val category: ProductCategory,
    val purpose: String,
    val ingredientFocus: List<String>,
    val suggestedProduct: Product?,
    val ownership: Ownership
)

enum class Ownership(val tag: String) {
    OWNED("Already owned"),         // ✔
    RECOMMENDED("Recommended"),     // ➕
    INCOMPATIBLE("Not compatible"), // ⚠
    REDUNDANT("Redundant")          // ⚠
}
