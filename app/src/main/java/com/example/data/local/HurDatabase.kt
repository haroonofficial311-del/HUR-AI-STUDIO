package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CreatorAssetEntity::class,
        CharacterEntity::class,
        ContentPlanEntity::class,
        AutomationWorkflowEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HurDatabase : RoomDatabase() {
    abstract fun assetDao(): CreatorAssetDao
    abstract fun characterDao(): CharacterDao
    abstract fun contentPlanDao(): ContentPlanDao
    abstract fun automationWorkflowDao(): AutomationWorkflowDao

    companion object {
        @Volatile
        private var INSTANCE: HurDatabase? = null

        fun getInstance(context: Context): HurDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HurDatabase::class.java,
                    "hur_creator_studio.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
