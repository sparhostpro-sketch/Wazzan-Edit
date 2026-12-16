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

// ===================== تايم لاين متعدد المسارات =====================
@Composable
fun TrackBlock(
    label: String, startMs: Long, endMs: Long, pxMs: Float, color: Color, selected: Boolean,
    onClick: () -> Unit, onShift: (Long) -> Unit
) {
    val dens = LocalDensity.current.density
    var acc by remember { mutableFloatStateOf(0f) }
    val wDp = ((endMs - startMs) * pxMs).coerceAtLeast(30f)
    val shape = RoundedCornerShape(5.dp)
    Box(
        Modifier.offset { IntOffset((startMs * pxMs * dens + acc).toInt(), 0) }
            .width(wDp.dp).height(18.dp).clip(shape).background(color)
            .border(if (selected) 2.dp else 0.dp, Color.White, shape)
            .pointerInput(startMs, endMs) {
                detectDragGestures(
                    onDragEnd = { onShift((acc / dens / pxMs).toLong()); acc = 0f },
                    onDragCancel = { acc = 0f },
                    onDrag = { ch, d -> ch.consume(); acc += d.x }
                )
            }
            .clickable { onClick() }
    ) { Text(label, Modifier.padding(horizontal = 4.dp), fontSize = 10.sp, maxLines = 1) }
}

@Composable
fun TimelineView(
    p: Project, sel: Int, selLayer: Int, pos: State<Long>, beats: List<Long>, pxPerSec: Float,
    onSelClip: (Int) -> Unit, onSeek: (Long) -> Unit, onMoveClip: (Int, Int) -> Unit,
    onSelLayer: (Int) -> Unit, onSelText: (Int) -> Unit,
    onShiftLayer: (Int, Long) -> Unit, onShiftText: (Int, Long) -> Unit
) {
    val dens = LocalDensity.current.density
    val pxMs = pxPerSec / 1000f
    val total = totalMs(p).coerceAtLeast(1000L)
    val widthDp = (total * pxMs + 80f).dp
    var dragIdx by remember { mutableIntStateOf(-1) }
    var dragDx by remember { mutableFloatStateOf(0f) }
    val wds = p.clips.map { (((it.end - it.start) / it.speed) * pxMs).coerceAtLeast(28f) }
    val audioRows = (if (p.music != null) 1 else 0) + (if (p.voice != null) 1 else 0)
    val rowsH = (18 + 4 + 46 + 4 + (p.texts.size + p.layers.size + audioRows) * 22).dp
    val shape = RoundedCornerShape(8.dp)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(Modifier.horizontalScroll(rememberScrollState())) {
            Box(Modifier.width(widthDp).height(rowsH)) {
                Column(Modifier.fillMaxWidth()) {
                    // المسطرة (اضغط عليها للانتقال) + علامات الإيقاع
                    Box(
                        Modifier.fillMaxWidth().height(18.dp).background(cCard2)
                            .pointerInput(pxMs) { detectTapGestures { o -> onSeek((o.x / dens / pxMs).toLong()) } }
                            .drawBehind {
                                val secs = (total / 1000L).toInt() + 1
                                for (s in 0..secs) {
                                    val x = s * pxPerSec * dens
                                    drawLine(Color.Gray, Offset(x, size.height * 0.55f), Offset(x, size.height), 1f)
                                }
                                beats.forEach { b ->
                                    val x = b * pxMs * dens
                                    drawLine(cPink, Offset(x, 0f), Offset(x, size.height * 0.5f), 2f)
                                }
                            }
                    )
                    Spacer(Modifier.height(4.dp))
                    // مسار الفيديو (اضغط مطوّل واسحب لإعادة الترتيب)
                    Row(Modifier.height(46.dp)) {
                        p.clips.forEachIndexed { i, c ->
                            Box(
                                Modifier.width(wds[i].dp).fillMaxHeight()
                                    .offset { IntOffset(if (dragIdx == i) dragDx.toInt() else 0, 0) }
                                    .zIndex(if (dragIdx == i) 1f else 0f)
                                    .clip(shape)
                                    .border(if (i == sel) 2.dp else 0.dp, cPink, shape)
                                    .pointerInput(p.clips) {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = { dragIdx = i; dragDx = 0f },
                                            onDrag = { ch, d -> ch.consume(); dragDx += d.x },
                                            onDragEnd = {
                                                var start = 0f
                                                for (k in 0 until i) start += wds[k]
                                                val center = start + wds[i] / 2f + dragDx / dens
                                                var accW = 0f
                                                var target = p.clips.lastIndex
                                                for (k in wds.indices) {
                                                    if (center < accW + wds[k]) { target = k; break }
                                                    accW += wds[k]
                                                }
                                                dragIdx = -1
                                                dragDx = 0f
                                                if (target != i) onMoveClip(i, target)
                                            },
                                            onDragCancel = { dragIdx = -1; dragDx = 0f }
                                        )
                                    }
                                    .clickable { onSelClip(i) }
                            ) {
                                Thumb(c)
                                Text(
                                    (if (i > 0 && c.trans != "none") "🔀 " else "") + (if (c.img) "🖼 " else "") + fmt(((c.end - c.start) / c.speed).toLong()),
                                    Modifier.align(Alignment.BottomStart).background(Color(0x99000000)).padding(horizontal = 3.dp),
                                    fontSize = 9.sp, maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    // مسارات النصوص
                    p.texts.forEachIndexed { i, t ->
                        Box(Modifier.fillMaxWidth().height(22.dp)) {
                            TrackBlock("🔤 ${t.text}", t.startMs, if (t.endMs <= 0L) total else t.endMs, pxMs, cPur, false,
                                { onSelText(i) }, { d -> onShiftText(i, d) })
                        }
                    }
                    // مسارات الطبقات
                    p.layers.forEachIndexed { i, l ->
                        val ic = when (l.type) { "img" -> "🖼"; "frame" -> "▭"; else -> l.src }
                        Box(Modifier.fillMaxWidth().height(22.dp)) {
                            TrackBlock("$ic طبقة ${i + 1}", l.startMs, if (l.endMs <= 0L) total else l.endMs, pxMs,
                                Color(0xFF0EA5E9), i == selLayer, { onSelLayer(i) }, { d -> onShiftLayer(i, d) })
                        }
                    }
                    // مسارات الصوت
                    if (p.music != null) {
                        Box(Modifier.fillMaxWidth().height(22.dp)) {
                            Box(Modifier.width((total * pxMs).dp).height(18.dp).clip(RoundedCornerShape(5.dp)).background(Color(0xFF16A34A))) {
                                Text("🎵 موسيقى", Modifier.padding(horizontal = 4.dp), fontSize = 10.sp)
                            }
                        }
                    }
                    if (p.voice != null) {
                        Box(Modifier.fillMaxWidth().height(22.dp)) {
                            Box(Modifier.width((total * pxMs).dp).height(18.dp).clip(RoundedCornerShape(5.dp)).background(Color(0xFFD97706))) {
                                Text("🎙 تعليق صوتي", Modifier.padding(horizontal = 4.dp), fontSize = 10.sp)
                            }
                        }
                    }
                }
                // مؤشر التشغيل
                Box(
                    Modifier.offset { IntOffset((pos.value * pxMs * dens).toInt(), 0) }
                        .width(2.dp).height(rowsH).background(cPink)
                )
            }
        }
    }
}
