package com.skinai.app.data.db

import androidx.room.TypeConverter
import com.skinai.app.domain.model.FaceRegion
import com.skinai.app.domain.model.ProductCategory
import com.skinai.app.domain.model.RoutinePhase
import com.skinai.app.domain.model.SkinConcern
import com.skinai.app.domain.model.SkinType

/**
 * Lightweight, dependency-free Room type converters.
 *
 * We intentionally avoid pulling in Moshi/Gson here. Lists and maps are
 * serialized as semicolon/pipe-delimited strings — small DBs, fast reads,
 * no external dep.
 */
class Converters {

    // --- Lists of strings ---
    @TypeConverter fun fromStringList(value: List<String>?): String =
        value?.joinToString("|") ?: ""

    @TypeConverter fun toStringList(value: String?): List<String> =
        if (value.isNullOrEmpty()) emptyList() else value.split("|")

    // --- Map<SkinConcern, Int> ---
    @TypeConverter fun fromConcernMap(value: Map<SkinConcern, Int>?): String =
        value?.entries?.joinToString(";") { "${it.key.name}:${it.value}" } ?: ""

    @TypeConverter fun toConcernMap(value: String?): Map<SkinConcern, Int> {
        if (value.isNullOrEmpty()) return emptyMap()
        return value.split(";").mapNotNull {
            val parts = it.split(":")
            if (parts.size != 2) null else runCatching {
                SkinConcern.valueOf(parts[0]) to parts[1].toInt()
            }.getOrNull()
        }.toMap()
    }

    // --- Map<FaceRegion, Int> ---
    @TypeConverter fun fromRegionMap(value: Map<FaceRegion, Int>?): String =
        value?.entries?.joinToString(";") { "${it.key.name}:${it.value}" } ?: ""

    @TypeConverter fun toRegionMap(value: String?): Map<FaceRegion, Int> {
        if (value.isNullOrEmpty()) return emptyMap()
        return value.split(";").mapNotNull {
            val parts = it.split(":")
            if (parts.size != 2) null else runCatching {
                FaceRegion.valueOf(parts[0]) to parts[1].toInt()
            }.getOrNull()
        }.toMap()
    }

    // --- List<SkinConcern> ---
    @TypeConverter fun fromConcernList(value: List<SkinConcern>?): String =
        value?.joinToString("|") { it.name } ?: ""

    @TypeConverter fun toConcernList(value: String?): List<SkinConcern> {
        if (value.isNullOrEmpty()) return emptyList()
        return value.split("|").mapNotNull { runCatching { SkinConcern.valueOf(it) }.getOrNull() }
    }

    // --- Enums ---
    @TypeConverter fun fromSkinType(v: SkinType?): String = v?.name ?: SkinType.NORMAL.name
    @TypeConverter fun toSkinType(v: String?): SkinType =
        runCatching { SkinType.valueOf(v ?: "NORMAL") }.getOrDefault(SkinType.NORMAL)

    @TypeConverter fun fromCategory(v: ProductCategory?): String = v?.name ?: ProductCategory.SERUM.name
    @TypeConverter fun toCategory(v: String?): ProductCategory =
        runCatching { ProductCategory.valueOf(v ?: "SERUM") }.getOrDefault(ProductCategory.SERUM)

    @TypeConverter fun fromPhase(v: RoutinePhase?): String = v?.name ?: RoutinePhase.BOTH.name
    @TypeConverter fun toPhase(v: String?): RoutinePhase =
        runCatching { RoutinePhase.valueOf(v ?: "BOTH") }.getOrDefault(RoutinePhase.BOTH)
}
