package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CreatorAssetDao {
    @Query("SELECT * FROM creator_assets ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<CreatorAssetEntity>>

    @Query("SELECT * FROM creator_assets WHERE type = :type ORDER BY updatedAt DESC")
    fun observeByType(type: String): Flow<List<CreatorAssetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(asset: CreatorAssetEntity): Long

    @Update
    suspend fun update(asset: CreatorAssetEntity)

    @Query("UPDATE creator_assets SET title = :newTitle, updatedAt = :updatedAt WHERE id = :id")
    suspend fun rename(id: Long, newTitle: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM creator_assets WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface CharacterDao {
    @Query("SELECT * FROM characters ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CharacterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(character: CharacterEntity): Long

    @Update
    suspend fun update(character: CharacterEntity)

    @Query("DELETE FROM characters WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ContentPlanDao {
    @Query("SELECT * FROM content_plans ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ContentPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(plan: ContentPlanEntity): Long

    @Update
    suspend fun update(plan: ContentPlanEntity)

    @Query("UPDATE content_plans SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("DELETE FROM content_plans WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface AutomationWorkflowDao {
    @Query("SELECT * FROM automation_workflows ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<AutomationWorkflowEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(workflow: AutomationWorkflowEntity): Long

    @Update
    suspend fun update(workflow: AutomationWorkflowEntity)

    @Query("DELETE FROM automation_workflows WHERE id = :id")
    suspend fun deleteById(id: Long)
}
