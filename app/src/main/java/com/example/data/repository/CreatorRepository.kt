package com.example.data.repository

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.local.AssetType
import com.example.data.local.AutomationWorkflowDao
import com.example.data.local.AutomationWorkflowEntity
import com.example.data.local.CharacterDao
import com.example.data.local.CharacterEntity
import com.example.data.local.ContentPlanDao
import com.example.data.local.ContentPlanEntity
import com.example.data.local.CreatorAssetDao
import com.example.data.local.CreatorAssetEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class CreatorRepository(
    private val context: Context,
    private val assetDao: CreatorAssetDao,
    private val characterDao: CharacterDao,
    private val planDao: ContentPlanDao,
    private val workflowDao: AutomationWorkflowDao
) {
    val allAssets: Flow<List<CreatorAssetEntity>> = assetDao.observeAll()
    val allCharacters: Flow<List<CharacterEntity>> = characterDao.observeAll()
    val allPlans: Flow<List<ContentPlanEntity>> = planDao.observeAll()
    val allWorkflows: Flow<List<AutomationWorkflowEntity>> = workflowDao.observeAll()

    fun studioDir(subFolder: String): File {
        val dir = File(context.filesDir, "studio/$subFolder")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    suspend fun saveAsset(asset: CreatorAssetEntity): Long = withContext(Dispatchers.IO) {
        assetDao.insert(asset)
    }

    suspend fun renameAsset(id: Long, newTitle: String) = withContext(Dispatchers.IO) {
        if (newTitle.isNotBlank()) assetDao.rename(id, newTitle.trim())
    }

    suspend fun deleteAsset(asset: CreatorAssetEntity) = withContext(Dispatchers.IO) {
        if (asset.filePath.isNotBlank()) {
            runCatching {
                val file = File(asset.filePath)
                if (file.exists() && file.absolutePath.startsWith(context.filesDir.absolutePath)) {
                    file.delete()
                }
            }
        }
        assetDao.deleteById(asset.id)
    }

    suspend fun saveBitmapAsset(
        bitmap: Bitmap,
        title: String,
        type: AssetType,
        aspectRatio: String,
        metadata: String
    ): CreatorAssetEntity = withContext(Dispatchers.IO) {
        val sub = if (type == AssetType.THUMBNAIL) "thumbnails" else "images"
        val file = File(studioDir(sub), "${type.name.lowercase()}_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val entity = CreatorAssetEntity(
            title = title,
            type = type.name,
            filePath = file.absolutePath,
            metadataSummary = metadata,
            aspectRatio = aspectRatio
        )
        val id = assetDao.insert(entity)
        entity.copy(id = id)
    }

    suspend fun saveTextFile(subFolder: String, fileName: String, content: String): File =
        withContext(Dispatchers.IO) {
            val file = File(studioDir(subFolder), fileName)
            file.writeText(content)
            file
        }

    suspend fun copyUriToStudio(uri: Uri, subFolder: String, extension: String): File? =
        withContext(Dispatchers.IO) {
            runCatching {
                val outFile = File(studioDir(subFolder), "media_${System.currentTimeMillis()}.$extension")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(outFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null
                outFile
            }.getOrNull()
        }

    suspend fun exportImageToGallery(sourcePath: String, displayName: String): Result<Uri> =
        withContext(Dispatchers.IO) {
            runCatching {
                val source = File(sourcePath)
                require(source.exists()) { "Image file not found." }
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, "$displayName.png")
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/HURCreatorAI")
                    }
                }
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("Could not create MediaStore entry.")
                resolver.openOutputStream(uri)?.use { out ->
                    source.inputStream().use { it.copyTo(out) }
                } ?: error("Failed to write exported image.")
                uri
            }
        }

    suspend fun exportVideoToGallery(sourcePath: String, displayName: String): Result<Uri> =
        withContext(Dispatchers.IO) {
            runCatching {
                val source = File(sourcePath)
                require(source.exists()) { "Video file not found." }
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, "$displayName.mp4")
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/HURCreatorAI")
                    }
                }
                val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("Could not create MediaStore video entry.")
                resolver.openOutputStream(uri)?.use { out ->
                    source.inputStream().use { it.copyTo(out) }
                } ?: error("Failed to write exported video.")
                uri
            }
        }

    fun shareFile(file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    fun shareText(text: String, chooserTitle: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    // Characters
    suspend fun saveCharacter(character: CharacterEntity): Long = withContext(Dispatchers.IO) {
        characterDao.insert(character)
    }

    suspend fun deleteCharacter(id: Long) = withContext(Dispatchers.IO) {
        characterDao.deleteById(id)
    }

    // Content Planner
    suspend fun savePlan(plan: ContentPlanEntity): Long = withContext(Dispatchers.IO) {
        planDao.insert(plan)
    }

    suspend fun updatePlanStatus(id: Long, status: String) = withContext(Dispatchers.IO) {
        planDao.updateStatus(id, status)
    }

    suspend fun deletePlan(id: Long) = withContext(Dispatchers.IO) {
        planDao.deleteById(id)
    }

    // Automation Workflows
    suspend fun saveWorkflow(workflow: AutomationWorkflowEntity): Long = withContext(Dispatchers.IO) {
        workflowDao.insert(workflow)
    }

    suspend fun deleteWorkflow(id: Long) = withContext(Dispatchers.IO) {
        workflowDao.deleteById(id)
    }
}
