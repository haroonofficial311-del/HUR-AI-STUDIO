package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AssetType(val label: String) {
    IMAGE("Images"),
    VIDEO("Videos"),
    SHORT("Shorts"),
    SCRIPT("Scripts"),
    VOICEOVER("Voiceovers"),
    THUMBNAIL("Thumbnails"),
    PROJECT("Projects")
}

enum class PlanStatus(val label: String) {
    IDEA("Idea"),
    DRAFT("Draft"),
    SCHEDULED("Scheduled"),
    COMPLETED("Completed")
}

@Entity(tableName = "creator_assets")
data class CreatorAssetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String, // AssetType.name
    val filePath: String = "",
    val textContent: String = "",
    val metadataSummary: String = "",
    val aspectRatio: String = "16:9",
    val durationMs: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val role: String,
    val visualTraits: String,
    val outfitAndColors: String,
    val styleTag: String,
    val referenceImagePath: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "content_plans")
data class ContentPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val platform: String,
    val category: String,
    val scheduledDateLabel: String,
    val reminderTimeLabel: String = "",
    val notes: String = "",
    val status: String = PlanStatus.IDEA.name,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "automation_workflows")
data class AutomationWorkflowEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val idea: String,
    val platform: String,
    val scriptText: String,
    val scenePrompts: String,
    val voiceoverText: String,
    val srtCaptions: String,
    val titlesHashtags: String,
    val statusLabel: String,
    val isApproved: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
