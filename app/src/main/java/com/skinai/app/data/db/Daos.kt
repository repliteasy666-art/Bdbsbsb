package com.skinai.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SkinProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: SkinProfileEntity): Long

    @Query("SELECT * FROM skin_profile ORDER BY createdAt DESC LIMIT 1")
    suspend fun latest(): SkinProfileEntity?

    @Query("SELECT * FROM skin_profile ORDER BY createdAt DESC LIMIT 1")
    fun latestFlow(): Flow<SkinProfileEntity?>

    @Query("SELECT * FROM skin_profile WHERE id = :id")
    suspend fun byId(id: Long): SkinProfileEntity?
}

@Dao
interface ProductDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity): Long

    @Update
    suspend fun update(product: ProductEntity)

    @Query("SELECT * FROM product")
    fun observeAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM product")
    suspend fun all(): List<ProductEntity>

    @Query("SELECT * FROM product WHERE owned = 1")
    suspend fun owned(): List<ProductEntity>

    @Query("SELECT COUNT(*) FROM product")
    suspend fun count(): Int

    @Query("UPDATE product SET owned = :owned WHERE id = :id")
    suspend fun setOwned(id: Long, owned: Boolean)
}

@Dao
interface RoutineDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: RoutineEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSteps(steps: List<RoutineStepEntity>)

    @Query("SELECT * FROM routine WHERE profileId = :profileId ORDER BY createdAt DESC LIMIT 1")
    suspend fun latestForProfile(profileId: Long): RoutineEntity?

    @Query("SELECT * FROM routine_step WHERE routineId = :routineId ORDER BY phase ASC, orderIndex ASC")
    suspend fun stepsFor(routineId: Long): List<RoutineStepEntity>

    @Query("SELECT * FROM routine_step WHERE routineId = :routineId ORDER BY phase ASC, orderIndex ASC")
    fun observeSteps(routineId: Long): Flow<List<RoutineStepEntity>>
}

@Dao
interface ProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: ProgressEntryEntity): Long

    @Query("SELECT * FROM progress_entry ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<ProgressEntryEntity>>

    @Query("SELECT * FROM progress_entry ORDER BY createdAt DESC LIMIT :limit")
    suspend fun recent(limit: Int = 20): List<ProgressEntryEntity>
}
