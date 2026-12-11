package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.SonicAudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.Presentation
import androidx.media3.effect.ScaleAndRotateTransformation
import androidx.media3.effect.SpeedChangeEffect
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume

data class VideoEditConfig(
    val sourceUris: List<Uri>,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 0L,
    val cropToShorts9x16: Boolean = false,
    val rotationDegrees: Float = 0f,
    val speedMultiplier: Float = 1.0f,
    val targetHeight: Int = 720,
    val removeOriginalAudio: Boolean = false,
    val overlayAudioUri: Uri? = null,
    val burnCaptionText: String = "",
    val captionStyle: CaptionStylePreset = CaptionStylePreset.NEON_BOX
)

object VideoProcessor {

    @OptIn(UnstableApi::class)
    suspend fun exportEditedVideo(
        context: Context,
        config: VideoEditConfig,
        outputFile: File,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.Main) {
        if (config.sourceUris.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Select at least one video clip."))
        }
        if (outputFile.exists()) outputFile.delete()

        suspendCancellableCoroutine { cont ->
            val mainHandler = Handler(Looper.getMainLooper())
            val videoEffects = mutableListOf<Effect>()
            val audioProcessors = mutableListOf<AudioProcessor>()

            if (config.rotationDegrees != 0f) {
                videoEffects.add(
                    ScaleAndRotateTransformation.Builder()
                        .setRotationDegrees(config.rotationDegrees)
                        .build()
                )
            }

            if (config.cropToShorts9x16) {
                videoEffects.add(
                    Presentation.createForAspectRatio(
                        9f / 16f,
                        Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP
                    )
                )
            }

            if (config.targetHeight > 0) {
                videoEffects.add(Presentation.createForHeight(config.targetHeight))
            }

            if (config.speedMultiplier != 1.0f) {
                videoEffects.add(SpeedChangeEffect(config.speedMultiplier))
                val sonic = SonicAudioProcessor().apply {
                    setSpeed(config.speedMultiplier)
                }
                audioProcessors.add(sonic)
            }

            if (config.burnCaptionText.isNotBlank()) {
                val banner: Bitmap = SrtEngine.renderCaptionBannerBitmap(
                    text = config.burnCaptionText.trim(),
                    style = config.captionStyle
                )
                val overlay = BitmapOverlay.createStaticBitmapOverlay(banner)
                videoEffects.add(OverlayEffect(listOf(overlay)))
            }

            val effects = Effects(audioProcessors, videoEffects)

            val editedItems = config.sourceUris.mapIndexed { idx, uri ->
                val itemBuilder = MediaItem.Builder().setUri(uri)
                if (idx == 0 && config.trimEndMs > config.trimStartMs) {
                    itemBuilder.setClippingConfiguration(
                        MediaItem.ClippingConfiguration.Builder()
                            .setStartPositionMs(config.trimStartMs.coerceAtLeast(0L))
                            .setEndPositionMs(config.trimEndMs)
                            .build()
                    )
                }
                EditedMediaItem.Builder(itemBuilder.build())
                    .setRemoveAudio(config.removeOriginalAudio)
                    .setEffects(effects)
                    .build()
            }

            val videoSeq = EditedMediaItemSequence.withAudioAndVideoFrom(editedItems)
            val sequences = mutableListOf(videoSeq)

            if (config.overlayAudioUri != null) {
                val audioItem = EditedMediaItem.Builder(MediaItem.fromUri(config.overlayAudioUri)).build()
                val audioSeq = EditedMediaItemSequence.withAudioFrom(listOf(audioItem))
                    .buildUpon()
                    .setIsLooping(false)
                    .build()
                sequences.add(audioSeq)
            }

            val composition = Composition.Builder(sequences).build()

            var progressRunnable: Runnable? = null
            val transformer = Transformer.Builder(context)
                .addListener(object : Transformer.Listener {
                    override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                        progressRunnable?.let { mainHandler.removeCallbacks(it) }
                        onProgress(100)
                        if (cont.isActive) cont.resume(Result.success(outputFile))
                    }

                    override fun onError(
                        composition: Composition,
                        exportResult: ExportResult,
                        exportException: ExportException
                    ) {
                        progressRunnable?.let { mainHandler.removeCallbacks(it) }
                        if (cont.isActive) {
                            cont.resume(Result.failure(exportException))
                        }
                    }
                })
                .build()

            val progressHolder = ProgressHolder()
            progressRunnable = object : Runnable {
                override fun run() {
                    val state = transformer.getProgress(progressHolder)
                    if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                        onProgress(progressHolder.progress.coerceIn(0, 99))
                    }
                    if (state != Transformer.PROGRESS_STATE_NOT_STARTED && cont.isActive) {
                        mainHandler.postDelayed(this, 250)
                    }
                }
            }

            cont.invokeOnCancellation {
                progressRunnable.let { mainHandler.removeCallbacks(it) }
                mainHandler.post { runCatching { transformer.cancel() } }
            }

            try {
                transformer.start(composition, outputFile.absolutePath)
                mainHandler.post(progressRunnable)
            } catch (e: Exception) {
                if (cont.isActive) cont.resume(Result.failure(e))
            }
        }
    }
}
