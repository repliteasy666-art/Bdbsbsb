package com.skinai.app.data.db

import com.skinai.app.domain.model.Product
import com.skinai.app.domain.model.Routine
import com.skinai.app.domain.model.SkinProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SkinProfileRepository(private val dao: SkinProfileDao) {
    suspend fun save(profile: SkinProfile): Long = dao.insert(profile.toEntity())
    suspend fun latest(): SkinProfile? = dao.latest()?.toDomain()
    fun observeLatest(): Flow<SkinProfile?> = dao.latestFlow().map { it?.toDomain() }
    suspend fun byId(id: Long): SkinProfile? = dao.byId(id)?.toDomain()
}

class ProductRepository(private val dao: ProductDao) {
    fun observeAll(): Flow<List<Product>> = dao.observeAll().map { list -> list.map { it.toDomain() } }
    suspend fun all(): List<Product> = dao.all().map { it.toDomain() }
    suspend fun owned(): List<Product> = dao.owned().map { it.toDomain() }
    suspend fun setOwned(id: Long, owned: Boolean) = dao.setOwned(id, owned)
    suspend fun upsert(product: Product): Long = dao.insert(product.toEntity())
    suspend fun seedIfEmpty(seed: List<Product>) {
        if (dao.count() == 0) dao.insertAll(seed.map { it.toEntity() })
    }
}

class RoutineRepository(
    private val routineDao: RoutineDao,
    private val productDao: ProductDao
) {
    suspend fun save(routine: Routine): Long {
        val routineId = routineDao.insertRoutine(
            RoutineEntity(profileId = routine.profileId, createdAt = routine.createdAt)
        )
        val rows = (routine.amSteps + routine.pmSteps).map { step ->
            RoutineStepEntity(
                routineId = routineId,
                phase = step.phase,
                orderIndex = step.order,
                category = step.category,
                purpose = step.purpose,
                ingredientFocus = step.ingredientFocus,
                productId = step.suggestedProduct?.id?.takeIf { it > 0 },
                productNameSnapshot = step.suggestedProduct?.name,
                ownership = step.ownership.name
            )
        }
        routineDao.insertSteps(rows)
        return routineId
    }

    suspend fun latestForProfile(profileId: Long): Routine? {
        val r = routineDao.latestForProfile(profileId) ?: return null
        val steps = routineDao.stepsFor(r.id)
        val productMap = productDao.all().associate { it.id to it.toDomain() }
        return routineFromEntities(r, steps, productMap)
    }
}

class ProgressRepository(private val dao: ProgressDao) {
    suspend fun record(profile: SkinProfile) {
        val avg = profile.concernScores.values.takeIf { it.isNotEmpty() }?.average()?.toInt() ?: 0
        val top = profile.concernScores.values.maxOrNull() ?: 0
        dao.insert(
            ProgressEntryEntity(
                profileId = profile.id,
                skinType = profile.skinType,
                topConcernScore = top,
                averageScore = avg,
                createdAt = profile.createdAt
            )
        )
    }

    fun observeAll(): Flow<List<ProgressEntryEntity>> = dao.observeAll()
}
