package com.skinai.app.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.skinai.app.domain.model.FaceRegion
import com.skinai.app.domain.model.Ownership
import com.skinai.app.domain.model.ProductCategory
import com.skinai.app.domain.model.RoutinePhase
import com.skinai.app.domain.model.SkinConcern
import com.skinai.app.domain.model.SkinType

/**
 * Database schema:
 *
 *   skin_profile  1───*  routine  1───*  routine_step
 *   product       (catalog + user-owned, isOwned flag)
 *   progress_entry (lightweight time-series for the Progress screen)
 */

@Entity(tableName = "skin_profile")
data class SkinProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val skinType: SkinType,
    val concernScores: Map<SkinConcern, Int>,
    val regionScores: Map<FaceRegion, Int>,
    val topConcerns: List<SkinConcern>,
    val lightingQuality: Float,
    val confidence: Float,
    val createdAt: Long
)

@Entity(tableName = "product")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val brand: String,
    val category: ProductCategory,
    val keyIngredients: List<String>,
    val ingredientText: String = "",
    val sensitiveSafe: Boolean = false,
    val acneSafe: Boolean = false,
    val barrierSafe: Boolean = false,
    val pregnancySafe: Boolean = true,
    val owned: Boolean = false
)

@Entity(
    tableName = "routine",
    foreignKeys = [ForeignKey(
        entity = SkinProfileEntity::class,
        parentColumns = ["id"],
        childColumns = ["profileId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("profileId")]
)
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val createdAt: Long
)

@Entity(
    tableName = "routine_step",
    foreignKeys = [ForeignKey(
        entity = RoutineEntity::class,
        parentColumns = ["id"],
        childColumns = ["routineId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("routineId")]
)
data class RoutineStepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val phase: RoutinePhase,
    val orderIndex: Int,
    val category: ProductCategory,
    val purpose: String,
    val ingredientFocus: List<String>,
    val productId: Long?,         // nullable — recommendations may not resolve to a stored row
    val productNameSnapshot: String?, // captured at build time so UI never crashes if product is deleted
    val ownership: String          // Ownership.name
) {
    fun ownershipEnum(): Ownership =
        runCatching { Ownership.valueOf(ownership) }.getOrDefault(Ownership.RECOMMENDED)
}

/**
 * One row per analysis run — feeds the Progress screen and over-time charts.
 */
@Entity(
    tableName = "progress_entry",
    indices = [Index("createdAt")]
)
data class ProgressEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val skinType: SkinType,
    val topConcernScore: Int,
    val averageScore: Int,
    val createdAt: Long
)
