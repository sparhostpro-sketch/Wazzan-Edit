@file:OptIn(ExperimentalMaterial3Api::class, UnstableApi::class)

package com.wazzan.edit

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.BitmapFactory
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Typeface
import android.media.ExifInterface
import android.media.MediaMetadataRetriever
import android.media.MediaRecorder
import android.net.Uri
import android.opengl.GLES20
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.media3.common.Effect
import androidx.media3.effect.GlEffect
import androidx.media3.effect.GlShaderProgram
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.ChannelMixingAudioProcessor
import androidx.media3.common.audio.ChannelMixingMatrix
import androidx.media3.common.audio.SonicAudioProcessor
import androidx.media3.common.util.GlProgram
import androidx.media3.common.util.GlUtil
import androidx.media3.common.util.Size
import androidx.media3.common.VideoFrameProcessingException
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.BaseGlShaderProgram
import androidx.media3.effect.Brightness
import androidx.media3.effect.Contrast
import androidx.media3.effect.HslAdjustment
import androidx.media3.effect.MatrixTransformation
import androidx.media3.effect.OverlaySettings
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.Presentation
import androidx.media3.effect.RgbAdjustment
import androidx.media3.effect.SpeedChangeEffect
import androidx.media3.effect.TextureOverlay
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.transformer.Composition
import androidx.media3.transformer.DefaultEncoderFactory
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.VideoEncoderSettings
import androidx.media3.ui.PlayerView
import com.google.common.collect.ImmutableList
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.Segmentation
import com.google.mlkit.vision.segmentation.selfie.SelfieSegmenterOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.nio.ByteBuffer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import java.io.DataOutputStream
import java.io.RandomAccessFile
import java.nio.ByteOrder
import kotlin.math.sqrt
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.State

fun runExport(
    ctx: Context, p: Project, res: Int, q: Int, enh: Map<String, FloatArray>, toGallery: Boolean = true,
    onDone: (Uri?, String?) -> Unit
): Transformer {
    val (w, h) = outSize(p, res)
    val total = totalMs(p)
    val hasImg = p.clips.any { it.img }
    val items = p.clips.map { c ->
        val ap = mutableListOf<AudioProcessor>()
        val b: EditedMediaItem.Builder
        if (c.img) {
            b = EditedMediaItem.Builder(MediaItem.fromUri(c.uri))
                .setDurationUs((c.end - c.start) * 1000).setFrameRate(30)
        } else {
            val mi = MediaItem.Builder().setUri(c.uri).setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder().setStartPositionMs(c.start).setEndPositionMs(c.end).build()
            ).build()
            if (c.speed != 1f) ap.add(SonicAudioProcessor().apply { setSpeed(c.speed) })
            if (p.origVol != 1f) ap.add(volProc(p.origVol))
            b = EditedMediaItem.Builder(mi).setRemoveAudio(p.mute || hasImg)
        }
        b.setEffects(Effects(ap, videoFx(p.adj, w, h, if (c.img) null else c.speed, enh[enhKey(c)]))).build()
    }
    fun audioItem(u: String, vol: Float): EditedMediaItem =
        EditedMediaItem.Builder(
            MediaItem.Builder().setUri(u).setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder().setEndPositionMs(total).build()
            ).build()
        ).setRemoveVideo(true)
            .setEffects(Effects(if (vol != 1f) listOf(volProc(vol)) else emptyList<AudioProcessor>(), emptyList<Effect>()))
            .build()

    val seqs = mutableListOf<EditedMediaItemSequence>(EditedMediaItemSequence(items))
    p.music?.let { seqs.add(EditedMediaItemSequence(listOf(audioItem(it, p.musicVol)))) }
    p.voice?.let { seqs.add(EditedMediaItemSequence(listOf(audioItem(it, 1f)))) }
    val cb = Composition.Builder(seqs)
    val cfx = composeFx(ctx, p, w, h, false)
    if (cfx.isNotEmpty()) cb.setEffects(Effects(emptyList<AudioProcessor>(), cfx))
    val comp = cb.build()

    val base = when (res) { 480 -> 2_500_000; 720 -> 5_000_000; 1080 -> 10_000_000; else -> 35_000_000 }
    val br = (base * when (q) { 0 -> 0.5; 1 -> 0.75; else -> 1.0 }).toInt()
    val out = File(ctx.cacheDir, "out_${System.currentTimeMillis()}.mp4")
    val main = Handler(Looper.getMainLooper())

    val tr = Transformer.Builder(ctx)
        .setVideoMimeType(MimeTypes.VIDEO_H264)
        .setAudioMimeType(MimeTypes.AUDIO_AAC)
        .setEncoderFactory(
            DefaultEncoderFactory.Builder(ctx)
                .setRequestedVideoEncoderSettings(VideoEncoderSettings.Builder().setBitrate(br).build())
                .setEnableFallback(true).build()
        )
        .addListener(object : Transformer.Listener {
            override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                Thread {
                    val u = if (toGallery) saveToGallery(ctx, out) else try {
                        val dest = File(File(ctx.filesDir, "previews").apply { mkdirs() }, out.name)
                        out.copyTo(dest, true)
                        out.delete()
                        Uri.fromFile(dest)
                    } catch (e: Exception) { null }
                    main.post { if (u != null) onDone(u, null) else onDone(null, "فشل حفظ الفيديو في المعرض") }
                }.start()
            }

            override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) {
                onDone(null, exportException.message ?: "حصل خطأ في التصدير")
            }
        }).build()
    tr.start(comp, out.absolutePath)
    return tr
}

// ===================== واجهة مشتركة =====================
@Composable
fun GradButton(t: String, mod: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        mod.clip(RoundedCornerShape(24.dp)).background(cGrad).clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) { Text(t, fontWeight = FontWeight.Bold, color = Color.White) }
}

@Composable
fun Chip(t: String, on: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(16.dp)).background(if (on) cPur else cCard2)
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 8.dp)
    ) { Text(t, fontSize = 13.sp) }
}

@Composable
fun LSlider(label: String, v: Float, r: ClosedFloatingPointRange<Float>, onC: (Float) -> Unit) {
    Column {
        Text(label, fontSize = 13.sp)
        Slider(value = v, onValueChange = onC, valueRange = r,
            colors = SliderDefaults.colors(thumbColor = cPink, activeTrackColor = cPur))
    }
}

fun fmt(ms: Long): String { val s = ms / 1000; return "%d:%02d".format(s / 60, s % 60) }

@Composable
fun Thumb(c: Clip) {
    val ctx = LocalContext.current
    val bmp by produceState<Bitmap?>(null, c.uri, c.start) {
        value = withContext(Dispatchers.IO) {
            try {
                if (c.img) {
                    val opt = BitmapFactory.Options().apply { inSampleSize = (c.w / 200).coerceAtLeast(1) }
                    ctx.contentResolver.openInputStream(Uri.parse(c.uri))?.use { BitmapFactory.decodeStream(it, null, opt) }
                } else {
                    val r = MediaMetadataRetriever()
                    r.setDataSource(ctx, Uri.parse(c.uri))
                    val b = r.getFrameAtTime(c.start * 1000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    r.release()
                    b?.let { Bitmap.createScaledBitmap(it, 160, (160f * it.height / it.width).toInt().coerceAtLeast(1), true) }
                }
            } catch (e: Exception) { null }
        }
    }
    val b = bmp
    if (b != null) Image(b.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    else Box(Modifier.fillMaxSize().background(cCard2))
}

