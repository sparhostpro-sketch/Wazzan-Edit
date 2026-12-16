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
import androidx.activity.result.PickVisualMediaRequest

// ===================== المحرر =====================
@Composable
fun Editor(init: Project, startTab: String, create: Boolean, onBack: (Project) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var p by remember { mutableStateOf(init) }
    var selIdx by remember { mutableIntStateOf(0) }
    var tab by remember { mutableStateOf(startTab) }
    var showExport by remember { mutableStateOf(false) }
    val si = selIdx.coerceIn(0, p.clips.lastIndex)

    val exo = remember { ExoPlayer.Builder(ctx).build() }
    DisposableEffect(Unit) { onDispose { exo.release() } }
    BackHandler { exo.pause(); onBack(p) }

    // مشغلات الصوت للمعاينة (موسيقى + تعليق) متزامنة مع الفيديو
    val music = remember { ExoPlayer.Builder(ctx).build() }
    val voice = remember { ExoPlayer.Builder(ctx).build() }
    DisposableEffect(Unit) { onDispose { music.release(); voice.release() } }
    val pNow by rememberUpdatedState(p)
    val posState = remember { mutableLongStateOf(0L) }
    fun globalMs(): Long {
        val q = pNow
        if (q.clips.isEmpty()) return 0L
        val idx = exo.currentMediaItemIndex.coerceIn(0, q.clips.lastIndex)
        var gp = 0L
        for (i in 0 until idx) gp += ((q.clips[i].end - q.clips[i].start) / q.clips[i].speed).toLong()
        return gp + (exo.currentPosition / q.clips[idx].speed).toLong()
    }
    fun syncAudio(playing: Boolean) {
        val gp = globalMs()
        listOf(music, voice).forEach { pl ->
            if (pl.mediaItemCount > 0) { pl.seekTo(gp); pl.playWhenReady = playing }
        }
    }
    DisposableEffect(Unit) {
        val l = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) { syncAudio(isPlaying) }
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                exo.setPlaybackSpeed(pNow.clips.getOrNull(exo.currentMediaItemIndex)?.speed ?: 1f)
            }
            override fun onPositionDiscontinuity(oldPosition: Player.PositionInfo, newPosition: Player.PositionInfo, reason: Int) {
                syncAudio(exo.isPlaying)
            }
        }
        exo.addListener(l)
        onDispose { exo.removeListener(l) }
    }
    LaunchedEffect(p.music) {
        val m = p.music
        if (m != null) { music.setMediaItem(MediaItem.fromUri(m)); music.prepare(); syncAudio(exo.isPlaying) } else music.clearMediaItems()
    }
    LaunchedEffect(p.voice) {
        val v = p.voice
        if (v != null) { voice.setMediaItem(MediaItem.fromUri(v)); voice.prepare(); syncAudio(exo.isPlaying) } else voice.clearMediaItems()
    }
    LaunchedEffect(p.mute, p.origVol, p.musicVol) {
        exo.volume = if (p.mute) 0f else p.origVol.coerceIn(0f, 1f)
        music.volume = p.musicVol.coerceIn(0f, 1f)
    }
    // زمن المعاينة لحركة النص
    LaunchedEffect(Unit) {
        while (true) { val g = globalMs(); PV.ms = g; posState.longValue = g; delay(33) }
    }

    val undoStack = remember { mutableStateListOf<Project>() }
    val redoStack = remember { mutableStateListOf<Project>() }
    var committed by remember { mutableStateOf(init) }
    var applying by remember { mutableStateOf(false) }
    LaunchedEffect(p) {
        if (applying) { applying = false; committed = p; return@LaunchedEffect }
        delay(500)
        if (p != committed) {
            undoStack.add(committed)
            if (undoStack.size > 50) undoStack.removeAt(0)
            redoStack.clear()
            committed = p
        }
    }
    fun flushPending() {
        if (p != committed) { undoStack.add(committed); redoStack.clear(); committed = p }
    }
    fun doUndo() {
        flushPending()
        if (undoStack.isNotEmpty()) { redoStack.add(p); applying = true; p = undoStack.removeAt(undoStack.lastIndex) }
    }
    fun doRedo() {
        flushPending()
        if (redoStack.isNotEmpty()) { undoStack.add(p); applying = true; p = redoStack.removeAt(redoStack.lastIndex) }
    }
    var pxPerSec by remember { mutableFloatStateOf(60f) }
    var beats by remember { mutableStateOf<List<Long>>(emptyList()) }
    var beatStep by remember { mutableIntStateOf(1) }
    var beatBusy by remember { mutableStateOf(false) }
    var capBusy by remember { mutableStateOf("") }
    var capLang by remember { mutableStateOf(prefs(ctx).getString("capLang", "ar") ?: "ar") }
    var tplDesc by remember { mutableStateOf("") }
    var tplCat by remember { mutableStateOf("tiktok") }
    var tplCover by remember { mutableStateOf<String?>(null) }
    var tplPreview by remember { mutableStateOf<String?>(null) }
    var prevBusy by remember { mutableStateOf(false) }
    var prevProg by remember { mutableIntStateOf(0) }
    var prevTr by remember { mutableStateOf<Transformer?>(null) }
    LaunchedEffect(prevBusy) {
        while (prevBusy) {
            val h = ProgressHolder()
            prevTr?.getProgress(h)
            prevProg = h.progress
            delay(400)
        }
    }
    var selLayer by remember { mutableIntStateOf(-1) }
    fun setFx(f: (Fx) -> Fx) { p = p.copy(fx = f(p.fx)) }
    fun addLayer(l: Layer) { p = p.copy(layers = p.layers + l); selLayer = p.layers.lastIndex }
    fun clipStartMs(i: Int): Long {
        var cum = 0L
        for (k in 0 until i) cum += ((p.clips[k].end - p.clips[k].start) / p.clips[k].speed).toLong()
        return cum
    }
    fun seekGlobal(ms: Long) {
        var cum = 0L
        for (i in p.clips.indices) {
            val c = p.clips[i]
            val d = ((c.end - c.start) / c.speed).toLong()
            if (ms < cum + d || i == p.clips.lastIndex) {
                exo.seekTo(i, ((ms - cum).coerceAtLeast(0L) * c.speed).toLong())
                selIdx = i
                return
            }
            cum += d
        }
    }
    fun upd(i: Int, f: (Clip) -> Clip) { p = p.copy(clips = p.clips.mapIndexed { k, c -> if (k == i) f(c) else c }) }

    // المعاينة
    val clipKey = p.clips.map { "${it.uri}|${it.start}|${it.end}|${it.img}" }
    var enhMap by remember { mutableStateOf<Map<String, FloatArray>>(emptyMap()) }
    LaunchedEffect(p.adj.enhance, clipKey) {
        if (p.adj.enhance) enhMap = withContext(Dispatchers.IO) { p.clips.associate { enhKey(it) to analyzeClip(ctx, it) } }
    }
    LaunchedEffect(clipKey) {
        delay(250)
        exo.setMediaItems(p.clips.map {
            if (it.img) MediaItem.Builder().setUri(it.uri).setImageDurationMs(it.end - it.start).build()
            else MediaItem.Builder().setUri(it.uri).setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder().setStartPositionMs(it.start).setEndPositionMs(it.end).build()
            ).build()
        })
        exo.prepare()
    }
    fun previewItems(): List<MediaItem> = p.clips.map {
        if (it.img) MediaItem.Builder().setUri(it.uri).setImageDurationMs(it.end - it.start).build()
        else MediaItem.Builder().setUri(it.uri).setClippingConfiguration(
            MediaItem.ClippingConfiguration.Builder().setStartPositionMs(it.start).setEndPositionMs(it.end).build()
        ).build()
    }
    // أي تعديل (ألوان/فلاتر/طبقات/نص/تأثيرات/تحسين) يتطبق على المعاينة فورًا:
    // التأثيرات بتتسجل مع كل ستريم جديد، فبنعيد تشغيل نفس المقطع من نفس المكان
    LaunchedEffect(p.adj, p.texts, p.wm, p.fx, p.layers, enhMap, p.clips.firstOrNull()?.uri) {
        delay(200)
        try {
            val (w, h) = outSize(p, 720)
            exo.setVideoEffects(videoFx(p.adj, w, h, null, p.clips.firstOrNull()?.let { enhMap[enhKey(it)] }) + composeFx(ctx, p, w, h, true))
            if (p.clips.isNotEmpty()) {
                val idx = exo.currentMediaItemIndex.coerceIn(0, p.clips.lastIndex)
                val pos = exo.currentPosition
                val play = exo.playWhenReady
                exo.setMediaItems(previewItems(), idx, pos)
                exo.prepare()
                exo.playWhenReady = play
            }
        } catch (_: Exception) {}
    }
    LaunchedEffect(p.clips.map { it.speed }, selIdx) {
        exo.setPlaybackSpeed(p.clips.getOrNull(exo.currentMediaItemIndex)?.speed ?: 1f)
    }

    // pickers
    val addVideo = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(20)) { uris ->
        if (uris.isNotEmpty()) scope.launch {
            val cl = uris.mapNotNull { importClip(ctx, it) }
            if (cl.isNotEmpty()) p = p.copy(clips = p.clips + cl)
        }
    }
    val pickLayerImg = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { u ->
        if (u != null) scope.launch {
            val f = copyToMedia(ctx, u)
            if (f != null) addLayer(Layer(UUID.randomUUID().toString(), "img", Uri.fromFile(f).toString()))
        }
    }
    val pickCover = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { u ->
        if (u != null) scope.launch { val f = copyToMedia(ctx, u); if (f != null) tplCover = Uri.fromFile(f).toString() }
    }
    val pickMusic = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u ->
        if (u != null) { persist(ctx, u); p = p.copy(music = u.toString()) }
    }

    // تسجيل صوت
    var rec by remember { mutableStateOf<MediaRecorder?>(null) }
    var recFile by remember { mutableStateOf<File?>(null) }
    fun toggleRec() {
        val r = rec
        if (r != null) {
            try { r.stop() } catch (_: Exception) {}
            r.release(); rec = null
            recFile?.let { p = p.copy(voice = Uri.fromFile(it).toString()) }
        } else {
            try {
                val f = File(ctx.filesDir, "voice_${p.id}.m4a")
                val m = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(ctx) else @Suppress("DEPRECATION") MediaRecorder()
                m.setAudioSource(MediaRecorder.AudioSource.MIC)
                m.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                m.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                m.setOutputFile(f.absolutePath)
                m.prepare(); m.start()
                recFile = f; rec = m
            } catch (e: Exception) { toast(ctx, "مقدرتش أبدأ التسجيل") }
        }
    }
    val micPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok -> if (ok) toggleRec() }

    // تصدير
    var exRes by remember { mutableIntStateOf(prefs(ctx).getInt("res", 1080)) }
    var exQ by remember { mutableIntStateOf(2) }
    var exporting by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var doneUri by remember { mutableStateOf<Uri?>(null) }
    var errMsg by remember { mutableStateOf<String?>(null) }
    var trRef by remember { mutableStateOf<Transformer?>(null) }
    LaunchedEffect(exporting) {
        while (exporting) {
            val h = ProgressHolder()
            trRef?.getProgress(h)
            progress = h.progress
            delay(400)
        }
    }
    DisposableEffect(exporting) {
        val w = (ctx as? ComponentActivity)?.window
        if (exporting) w?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { w?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    // حالة إضافة النص
    var tText by remember { mutableStateOf("") }
    var tColor by remember { mutableIntStateOf(android.graphics.Color.WHITE) }
    var tSize by remember { mutableFloatStateOf(0.06f) }
    var tX by remember { mutableFloatStateOf(0.5f) }
    var tY by remember { mutableFloatStateOf(0.5f) }
    var tBold by remember { mutableStateOf(true) }
    var tFont by remember { mutableStateOf("sans-serif") }
    var tAnim by remember { mutableStateOf("none") }
    var tStart by remember { mutableFloatStateOf(0f) }
    var tEnd by remember { mutableFloatStateOf(0f) }
    var tplName by remember { mutableStateOf("") }
    var tplBeat by remember { mutableStateOf(false) }
    val totalSec = (totalMs(p) / 1000f).coerceAtLeast(1f)
    val animLabels = mapOf("none" to "بدون حركة", "fade" to "ظهور تدريجي", "slide" to "انزلاق", "pop" to "تكبير")

    Column(Modifier.fillMaxSize().background(cBg)) {
        // الشريط العلوي
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { exo.pause(); onBack(p) }) { Text("‹ رجوع") }
            if (create) Text("✨ ستوديو الإنشاء", fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { saveProject(ctx, p); toast(ctx, "اتحفظ ✅") }) { Text("💾 حفظ") }
            GradButton("تصدير 🚀") { exo.pause(); doneUri = null; errMsg = null; showExport = true }
        }
        // المعاينة
        Box(Modifier.fillMaxWidth().weight(1f).background(Color.Black)) {
            AndroidView(factory = { c ->
                PlayerView(c).apply {
                    player = exo
                    setShowNextButton(false); setShowPreviousButton(false)
                }
            }, modifier = Modifier.fillMaxSize())
        }
        // أدوات التايم لاين: تراجع / إعادة / إضافة / تكبير
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text("↶", fontSize = 22.sp, color = if (undoStack.isNotEmpty()) Color.White else Color.Gray,
                modifier = Modifier.clickable { doUndo() }.padding(8.dp))
            Text("↷", fontSize = 22.sp, color = if (redoStack.isNotEmpty()) Color.White else Color.Gray,
                modifier = Modifier.clickable { doRedo() }.padding(8.dp))
            Spacer(Modifier.weight(1f))
            Chip("＋ مقطع/صورة", false) { addVideo.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)) }
            Text("🔍−", Modifier.clickable { pxPerSec = (pxPerSec / 1.4f).coerceAtLeast(15f) }.padding(8.dp))
            Text("🔍＋", Modifier.clickable { pxPerSec = (pxPerSec * 1.4f).coerceAtMost(240f) }.padding(8.dp))
        }
        Box(Modifier.fillMaxWidth().height(150.dp).padding(horizontal = 4.dp)) {
            TimelineView(
                p, si, selLayer, posState, beats, pxPerSec,
                onSelClip = { i -> selIdx = i; seekGlobal(clipStartMs(i)) },
                onSeek = { ms -> seekGlobal(ms) },
                onMoveClip = { from, to ->
                    val l = p.clips.toMutableList()
                    val c = l.removeAt(from)
                    l.add(to, c)
                    p = p.copy(clips = l)
                    selIdx = to
                },
                onSelLayer = { i -> selLayer = i; tab = "layers" },
                onSelText = { _ -> tab = "text" },
                onShiftLayer = { i, d ->
                    p = p.copy(layers = p.layers.mapIndexed { k, l ->
                        if (k == i) l.copy(startMs = (l.startMs + d).coerceAtLeast(0L), endMs = if (l.endMs > 0) (l.endMs + d).coerceAtLeast(1L) else 0L) else l
                    })
                },
                onShiftText = { i, d ->
                    p = p.copy(texts = p.texts.mapIndexed { k, t ->
                        if (k == i) t.copy(startMs = (t.startMs + d).coerceAtLeast(0L), endMs = if (t.endMs > 0) (t.endMs + d).coerceAtLeast(1L) else 0L) else t
                    })
                }
            )
        }
        // لوحة الأداة
        Column(
            Modifier.fillMaxWidth().height(190.dp).background(cCard).verticalScroll(rememberScrollState()).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val c = p.clips[si]
            when (tab) {
                "trim" -> {
                    if (c.img) {
                        Text("مدة الصورة: ${"%.1f".format((c.end - c.start) / 1000f)} ثانية", fontSize = 13.sp)
                        Slider(
                            value = (c.end - c.start).toFloat(),
                            onValueChange = { v -> upd(si) { it.copy(dur = v.toLong(), start = 0, end = v.toLong()) } },
                            valueRange = 500f..30000f,
                            colors = SliderDefaults.colors(thumbColor = cPink, activeTrackColor = cPur)
                        )
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1000L, 2000L, 3000L, 5000L, 8000L, 10000L).forEach { d ->
                                Chip("${d / 1000} ث", (c.end - c.start) == d) { upd(si) { it.copy(dur = d, start = 0, end = d) } }
                            }
                            Chip("تطبيق على كل الصور", false) {
                                val d = c.end - c.start
                                p = p.copy(clips = p.clips.map { if (it.img) it.copy(dur = d, start = 0, end = d) else it })
                            }
                        }
                    } else {
                        Text("المقطع ${si + 1}: ${fmt(c.start)} ← ${fmt(c.end)}  (من ${fmt(c.dur)})", fontSize = 13.sp)
                        RangeSlider(
                            value = c.start.toFloat()..c.end.toFloat(),
                            onValueChange = { r ->
                                val s = r.start.toLong(); val e = r.endInclusive.toLong()
                                if (e - s >= 300) upd(si) { it.copy(start = s, end = e) }
                            },
                            valueRange = 0f..c.dur.toFloat(),
                            colors = SliderDefaults.colors(thumbColor = cPink, activeTrackColor = cPur)
                        )
                    }
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip("✂️ تقسيم عند المؤشر", false) {
                            val idx = exo.currentMediaItemIndex.coerceIn(0, p.clips.lastIndex)
                            val cc = p.clips[idx]
                            val at = cc.start + exo.currentPosition
                            if (cc.img) toast(ctx, "الصورة مينفعش تتقسم")
                            else if (at - cc.start > 300 && cc.end - at > 300) {
                                p = p.copy(clips = p.clips.take(idx) + cc.copy(end = at) + cc.copy(start = at) + p.clips.drop(idx + 1))
                                selIdx = idx
                            } else toast(ctx, "حرّك المؤشر لمكان أوضح")
                        }
                        Chip("➡️ نقل لقدام", false) {
                            if (si > 0) { val l = p.clips.toMutableList(); val t = l[si]; l[si] = l[si - 1]; l[si - 1] = t; p = p.copy(clips = l); selIdx = si - 1 }
                        }
                        Chip("⬅️ نقل لورا", false) {
                            if (si < p.clips.lastIndex) { val l = p.clips.toMutableList(); val t = l[si]; l[si] = l[si + 1]; l[si + 1] = t; p = p.copy(clips = l); selIdx = si + 1 }
                        }
                        Chip("🗑 حذف المقطع", false) {
                            if (p.clips.size > 1) { p = p.copy(clips = p.clips.filterIndexed { k, _ -> k != si }); selIdx = 0 }
                            else toast(ctx, "لازم يفضل مقطع واحد على الأقل")
                        }
                    }
                }
                "speed" -> {
                    if (c.img) Text("الصور مالهاش سرعة، عدّل مدتها من تبويب قص", fontSize = 13.sp)
                    else {
                        Text("سرعة المقطع ${si + 1} (أقل من 1 = Slow Motion)", fontSize = 13.sp)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0.25f, 0.5f, 0.75f, 1f, 1.5f, 2f, 3f).forEach { s ->
                                Chip("x$s", c.speed == s) { upd(si) { it.copy(speed = s) } }
                            }
                        }
                    }
                }
                "text" -> {
                    OutlinedTextField(tText, { tText = it }, Modifier.fillMaxWidth(), label = { Text("اكتب النص") })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf(
                            android.graphics.Color.WHITE, android.graphics.Color.YELLOW, android.graphics.Color.RED,
                            android.graphics.Color.CYAN, android.graphics.Color.GREEN, 0xFFEC4899.toInt()
                        ).forEach { col ->
                            Box(
                                Modifier.size(28.dp).clip(RoundedCornerShape(14.dp)).background(Color(col))
                                    .border(if (tColor == col) 3.dp else 0.dp, cPur, RoundedCornerShape(14.dp))
                                    .clickable { tColor = col }
                            )
                        }
                        Chip("B", tBold) { tBold = !tBold }
                    }
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("sans-serif" to "عادي", "serif" to "كلاسيك", "monospace" to "آلة كاتبة",
                            "cursive" to "حر", "sans-serif-condensed" to "ضيّق", "sans-serif-black" to "تقيل")
                            .forEach { (f, l) -> Chip(l, tFont == f) { tFont = f } }
                    }
                    Text("حركة النص", fontSize = 13.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        animLabels.forEach { (k, l) -> Chip(l, tAnim == k) { tAnim = k } }
                    }
                    LSlider("الحجم", tSize, 0.02f..0.15f) { tSize = it }
                    LSlider("المكان أفقي", tX, 0.1f..0.9f) { tX = it }
                    LSlider("المكان رأسي", tY, 0.05f..0.95f) { tY = it }
                    LSlider("يظهر من ثانية ${"%.1f".format(tStart)}", tStart, 0f..totalSec) { tStart = it }
                    LSlider("ينتهي عند ثانية ${"%.1f".format(tEnd)} (0 = لحد آخر الفيديو)", tEnd, 0f..totalSec) { tEnd = it }
                    GradButton("إضافة النص") {
                        if (tText.isNotBlank()) {
                            p = p.copy(texts = p.texts + TextItem(
                                tText, tColor, tSize, tX, tY, tBold, tFont, tAnim, (tStart * 1000).toLong(), (tEnd * 1000).toLong()
                            ))
                            tText = ""
                        }
                    }
                    p.texts.forEachIndexed { i, t ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${t.text}  •  ${animLabels[t.anim] ?: ""}", Modifier.weight(1f), fontSize = 13.sp, maxLines = 1)
                            TextButton(onClick = {
                                tText = t.text; tColor = t.color; tSize = t.size; tX = t.x; tY = t.y
                                tBold = t.bold; tFont = t.font; tAnim = t.anim
                                tStart = t.startMs / 1000f; tEnd = t.endMs / 1000f
                                p = p.copy(texts = p.texts.filterIndexed { k, _ -> k != i })
                            }) { Text("✏️") }
                            TextButton(onClick = { p = p.copy(texts = p.texts.filterIndexed { k, _ -> k != i }) }) { Text("✕") }
                        }
                    }
                    OutlinedTextField(p.wm, { p = p.copy(wm = it) }, Modifier.fillMaxWidth(), label = { Text("علامة مائية باسم قناتك") })
                    Text("🗣 ترجمة تلقائية للكلام (إنترنت + مفتاح Groq من الإعدادات)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip(if (capBusy.isEmpty()) "🗣 ابدأ الترجمة" else "جاري...", false) {
                            val key = prefs(ctx).getString("groq", "") ?: ""
                            if (key.isBlank()) toast(ctx, "حط مفتاح Groq في الإعدادات الأول")
                            else if (capBusy.isEmpty()) {
                                scope.launch {
                                    try {
                                        val outT = mutableListOf<TextItem>()
                                        var cum = 0L
                                        for ((i, cl) in p.clips.withIndex()) {
                                            val d = ((cl.end - cl.start) / cl.speed).toLong()
                                            if (!cl.img) {
                                                capBusy = "جاري تفريغ كلام المقطع ${i + 1}..."
                                                val segs = withContext(Dispatchers.IO) { captionsForClip(ctx, key, cl, capLang) }
                                                segs.forEach { (st, en, tx) ->
                                                    outT.add(TextItem(tx, WHITE, 0.05f, 0.5f, 0.82f, true, "sans-serif", "fade",
                                                        cum + (st / cl.speed).toLong(), cum + (en / cl.speed).toLong()))
                                                }
                                            }
                                            cum += d
                                        }
                                        p = p.copy(texts = p.texts + outT)
                                        toast(ctx, "اتضاف ${outT.size} سطر ترجمة")
                                    } catch (e: Exception) { toast(ctx, "فشلت الترجمة: ${e.message}") }
                                    capBusy = ""
                                }
                            }
                        }
                        listOf("ar" to "عربي", "en" to "English", "" to "تلقائي").forEach { (k, n) ->
                            Chip(n, capLang == k) { capLang = k; prefs(ctx).edit().putString("capLang", k).apply() }
                        }
                    }
                    if (capBusy.isNotEmpty()) Text(capBusy, fontSize = 12.sp, color = cPink)
                }
                "filter" -> {
                    Text("فلاتر وتأثيرات سينمائية", fontSize = 13.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("none" to "بدون", "cinema" to "🎞 سينمائي", "warm" to "🔥 دافئ", "cool" to "❄️ بارد",
                            "bw" to "⚫ أسود وأبيض", "vivid" to "🌈 حيوي").forEach { (k, l) ->
                            Chip(l, p.adj.filter == k) { p = p.copy(adj = p.adj.copy(filter = k)) }
                        }
                    }
                }
                "color" -> {
                    LSlider("السطوع", p.adj.bright, -0.5f..0.5f) { p = p.copy(adj = p.adj.copy(bright = it)) }
                    LSlider("التباين", p.adj.contrast, -0.5f..0.5f) { p = p.copy(adj = p.adj.copy(contrast = it)) }
                    LSlider("التشبع", p.adj.sat, -1f..1f) { p = p.copy(adj = p.adj.copy(sat = it)) }
                    LSlider("درجة الحرارة (دافئ ↔ بارد)", p.adj.warm, -1f..1f) { p = p.copy(adj = p.adj.copy(warm = it)) }
                    Chip("↺ إعادة ضبط", false) { p = p.copy(adj = p.adj.copy(bright = 0f, contrast = 0f, sat = 0f, warm = 0f)) }
                }
                "enhance" -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("🪄 تحسين الجودة تلقائي", fontWeight = FontWeight.Bold)
                            Text("بيحلل المقطع ويظبط الإضاءة والتباين، ويوضّح التفاصيل، ويقلل التشويش، ويزود حيوية الألوان", fontSize = 12.sp, color = Color.Gray)
                        }
                        Switch(p.adj.enhance, { p = p.copy(adj = p.adj.copy(enhance = it)) })
                    }
                    if (p.adj.enhance) LSlider("قوة التحسين", p.adj.enhAmt, 0f..1.5f) { v -> p = p.copy(adj = p.adj.copy(enhAmt = v)) }
                    Text("ممكن تزود عليه من تبويب الألوان والفلاتر.", fontSize = 12.sp, color = Color.Gray)
                }
                "audio" -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("كتم صوت الفيديو الأصلي", Modifier.weight(1f))
                        Switch(p.mute, { p = p.copy(mute = it) })
                    }
                    LSlider("صوت الفيديو الأصلي", p.origVol, 0f..1.5f) { p = p.copy(origVol = it) }
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip(if (p.music == null) "🎵 إضافة موسيقى" else "🎵 تغيير الموسيقى", p.music != null) { pickMusic.launch(arrayOf("audio/*")) }
                        if (p.music != null) Chip("حذف الموسيقى", false) { p = p.copy(music = null) }
                        Chip(if (rec != null) "⏹ إيقاف التسجيل" else "🎙 تعليق صوتي", rec != null) {
                            if (rec != null || ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) toggleRec()
                            else micPerm.launch(Manifest.permission.RECORD_AUDIO)
                        }
                        if (p.voice != null) Chip("حذف التعليق", false) { p = p.copy(voice = null) }
                    }
                    if (p.music != null) LSlider("صوت الموسيقى", p.musicVol, 0f..1.5f) { p = p.copy(musicVol = it) }
                    Text("🥁 المزامنة مع الإيقاع", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip(if (beatBusy) "جاري التحليل..." else "🥁 تحليل إيقاع الموسيقى", false) {
                            val m = p.music
                            if (m == null) toast(ctx, "ضيف موسيقى الأول")
                            else if (!beatBusy) {
                                beatBusy = true
                                scope.launch {
                                    val b = withContext(Dispatchers.IO) { try { detectBeats(ctx, m, 180000L) } catch (e: Exception) { emptyList<Long>() } }
                                    beats = b
                                    beatBusy = false
                                    toast(ctx, if (b.isEmpty()) "ماقدرتش ألقى إيقاع" else "لقيت ${b.size} ضربة")
                                }
                            }
                        }
                        listOf(1, 2, 4).forEach { n -> Chip("كل $n ضربة", beatStep == n) { beatStep = n } }
                        Chip("✂️ قص على الإيقاع", false) {
                            if (beats.isEmpty()) toast(ctx, "حلل الإيقاع الأول") else p = quantizeToBeats(p, beats, beatStep)
                        }
                        if (beats.isNotEmpty()) Chip("مسح العلامات", false) { beats = emptyList() }
                    }
                    Text("علامات الإيقاع بتظهر بالوردي على مسطرة التايم لاين، والقص بيتم لما تدوس الزرار بس.", fontSize = 12.sp, color = Color.Gray)
                    Text("لو المشروع فيه صور، صوت الفيديوهات الأصلي بيتشال في التصدير وتفضل الموسيقى والتعليق.", fontSize = 12.sp, color = Color.Gray)
                }
                "layers" -> {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip("🖼 صورة", false) { pickLayerImg.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                        Chip("▭ إطار", false) { addLayer(Layer(UUID.randomUUID().toString(), "frame", "")) }
                        listOf("😀", "🔥", "❤️", "⭐", "✨", "💥", "👑", "🎬", "👍", "😂").forEach { e ->
                            Chip(e, false) { addLayer(Layer(UUID.randomUUID().toString(), "emoji", e, scale = 1f)) }
                        }
                    }
                    if (p.layers.isEmpty()) Text("ضيف صورة أو إطار أو إيموجي، وحرّكهم من البداية للنهاية.", fontSize = 12.sp, color = Color.Gray)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        p.layers.forEachIndexed { i, l ->
                            val ic = when (l.type) { "img" -> "🖼"; "frame" -> "▭"; else -> l.src }
                            Chip("$ic ${i + 1}", selLayer == i) { selLayer = i }
                        }
                    }
                    val li = selLayer
                    if (li in p.layers.indices) {
                        val l = p.layers[li]
                        fun ul(f: (Layer) -> Layer) { p = p.copy(layers = p.layers.mapIndexed { k, x -> if (k == li) f(x) else x }) }
                        LSlider("المكان أفقي", l.x, 0f..1f) { v -> ul { it.copy(x = v) } }
                        LSlider("المكان رأسي", l.y, 0f..1f) { v -> ul { it.copy(y = v) } }
                        LSlider("الحجم", l.scale, 0.1f..3f) { v -> ul { it.copy(scale = v) } }
                        LSlider("الدوران", l.rot, -180f..180f) { v -> ul { it.copy(rot = v) } }
                        LSlider("الشفافية", l.alpha, 0f..1f) { v -> ul { it.copy(alpha = v) } }
                        LSlider("يبدأ من ثانية ${"%.1f".format(l.startMs / 1000f)}", l.startMs / 1000f, 0f..totalSec) { v -> ul { it.copy(startMs = (v * 1000).toLong()) } }
                        LSlider("ينتهي عند ثانية ${"%.1f".format(l.endMs / 1000f)} (0 = للآخر)", l.endMs / 1000f, 0f..totalSec) { v -> ul { it.copy(endMs = (v * 1000).toLong()) } }
                        Text("حركة الدخول", fontSize = 13.sp)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("none" to "بدون", "fade" to "ظهور", "slide" to "انزلاق", "pop" to "تكبير", "spin" to "لفّة", "bounce" to "نطّة").forEach { (k, n) ->
                                Chip(n, l.anim == k) { ul { it.copy(anim = k) } }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("حركة (Keyframes) من البداية للنهاية", Modifier.weight(1f), fontSize = 13.sp)
                            Switch(l.move, { on -> ul { it.copy(move = on) } })
                        }
                        if (l.move) {
                            LSlider("المكان النهائي أفقي", l.x2, 0f..1f) { v -> ul { it.copy(x2 = v) } }
                            LSlider("المكان النهائي رأسي", l.y2, 0f..1f) { v -> ul { it.copy(y2 = v) } }
                            LSlider("الحجم النهائي", l.scale2, 0.1f..3f) { v -> ul { it.copy(scale2 = v) } }
                            LSlider("الدوران النهائي", l.rot2, -180f..180f) { v -> ul { it.copy(rot2 = v) } }
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("linear" to "خطي", "in" to "بطيء ثم سريع", "out" to "سريع ثم بطيء", "inout" to "ناعم").forEach { (k, n) ->
                                    Chip(n, l.ease == k) { ul { it.copy(ease = k) } }
                                }
                            }
                        }
                        if (l.type == "frame") {
                            LSlider("سمك الإطار", l.thick, 0.003f..0.04f) { v -> ul { it.copy(thick = v) } }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                    android.graphics.Color.WHITE, android.graphics.Color.YELLOW,
                                    android.graphics.Color.CYAN, 0xFFEC4899.toInt()
                                ).forEach { col ->
                                    Box(
                                        Modifier.size(28.dp).clip(RoundedCornerShape(14.dp)).background(Color(col))
                                            .border(if (l.color == col) 3.dp else 0.dp, cPur, RoundedCornerShape(14.dp))
                                            .clickable { ul { it.copy(color = col) } }
                                    )
                                }
                            }
                        }
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Chip("⬆️ لقدام", false) {
                                if (li < p.layers.lastIndex) {
                                    val m = p.layers.toMutableList(); val t = m[li]; m[li] = m[li + 1]; m[li + 1] = t
                                    p = p.copy(layers = m); selLayer = li + 1
                                }
                            }
                            Chip("⬇️ لورا", false) {
                                if (li > 0) {
                                    val m = p.layers.toMutableList(); val t = m[li]; m[li] = m[li - 1]; m[li - 1] = t
                                    p = p.copy(layers = m); selLayer = li - 1
                                }
                            }
                            Chip("🗑 حذف الطبقة", false) {
                                p = p.copy(layers = p.layers.filterIndexed { k, _ -> k != li }); selLayer = -1
                            }
                        }
                    }
                }
                "seg" -> {
                    Text("✂️ عزل الشخص بالذكاء الاصطناعي (على الجهاز، بدون إنترنت)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("none" to "بدون", "sil" to "ظل أبيض", "outline" to "حدود مضيئة", "both" to "ظل + حدود", "bg" to "إزالة الخلفية").forEach { (k, n) ->
                            Chip(n, p.fx.seg == k) { setFx { it.copy(seg = k) } }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            android.graphics.Color.WHITE, 0xFF22D3EE.toInt(), 0xFFEC4899.toInt(),
                            android.graphics.Color.YELLOW, android.graphics.Color.GREEN, android.graphics.Color.BLACK
                        ).forEach { col ->
                            Box(
                                Modifier.size(28.dp).clip(RoundedCornerShape(14.dp)).background(Color(col))
                                    .border(if (p.fx.segColor == col) 3.dp else 1.dp, if (p.fx.segColor == col) cPur else Color.Gray, RoundedCornerShape(14.dp))
                                    .clickable { setFx { it.copy(segColor = col) } }
                            )
                        }
                    }
                    LSlider("سمك الحدود", p.fx.segWidth, 0.004f..0.03f) { v -> setFx { it.copy(segWidth = v) } }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("توهج نابض", Modifier.weight(1f), fontSize = 13.sp)
                        Switch(p.fx.segGlow, { on -> setFx { it.copy(segGlow = on) } })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("معاينة حية (ثقيلة، بتبطّئ الأجهزة الضعيفة)", Modifier.weight(1f), fontSize = 13.sp)
                        Switch(p.fx.segPreview, { on -> setFx { it.copy(segPreview = on) } })
                    }
                    Text("في التصدير بيتطبق على كل فريم. المعاينة الحية مقفولة افتراضيًا عشان الأداء.", fontSize = 12.sp, color = Color.Gray)
                }
                "fx" -> {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip("🎞 سينمائي أبيض وأسود", false) {
                            p = p.copy(
                                adj = p.adj.copy(filter = "bw", contrast = 0.2f, bright = -0.05f),
                                fx = p.fx.copy(vignette = 0.5f, grain = 0.08f, bars = 0.09f)
                            )
                        }
                        Chip("↺ مسح التأثيرات", false) {
                            p = p.copy(fx = Fx(seg = p.fx.seg, segColor = p.fx.segColor, segWidth = p.fx.segWidth, segGlow = p.fx.segGlow, segPreview = p.fx.segPreview, split = p.fx.split, gap = p.fx.gap, tileZoom = p.fx.tileZoom))
                        }
                    }
                    Text("الزووم", fontSize = 13.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("none" to "بدون", "in" to "زووم إن", "out" to "زووم أوت", "pulse" to "نابض").forEach { (k, n) ->
                            Chip(n, p.fx.zoom == k) { setFx { it.copy(zoom = k) } }
                        }
                    }
                    LSlider("قوة الزووم", p.fx.zoomAmt, 0.05f..0.6f) { v -> setFx { it.copy(zoomAmt = v) } }
                    LSlider("موشن بلور", p.fx.blur, 0f..0.8f) { v -> setFx { it.copy(blur = v) } }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("بلور نابض", Modifier.weight(1f), fontSize = 13.sp)
                        Switch(p.fx.blurPulse, { on -> setFx { it.copy(blurPulse = on) } })
                    }
                    LSlider("فينيت (ظلال الحواف)", p.fx.vignette, 0f..1f) { v -> setFx { it.copy(vignette = v) } }
                    LSlider("حبيبات فيلم", p.fx.grain, 0f..0.3f) { v -> setFx { it.copy(grain = v) } }
                    LSlider("شريطين سينمائي", p.fx.bars, 0f..0.2f) { v -> setFx { it.copy(bars = v) } }
                    LSlider("إطار أبيض حوالين الفيديو", p.fx.border, 0f..0.08f) { v -> setFx { it.copy(border = v) } }
                }
                "split" -> {
                    Text("🔲 تقسيم الشاشة", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "بدون", 1 to "عمودين", 2 to "صفّين", 3 to "3 أعمدة", 4 to "4 مربعات").forEach { (k, n) ->
                            Chip(n, p.fx.split == k) { setFx { it.copy(split = k) } }
                        }
                    }
                    LSlider("سمك الفاصل الأبيض", p.fx.gap, 0f..0.03f) { v -> setFx { it.copy(gap = v) } }
                    LSlider("تقريب الإطارات", p.fx.tileZoom, 1f..2.5f) { v -> setFx { it.copy(tileZoom = v) } }
                    Text("كل إطار بيعرض جزء مختلف من نفس الفيديو.", fontSize = 12.sp, color = Color.Gray)
                }
                "trans" -> {
                    if (si == 0) Text("الانتقال بيتحط عند بداية المقطع، اختار المقطع التاني أو اللي بعده من التايم لاين.", fontSize = 13.sp)
                    else {
                        Text("🔀 الانتقال عند بداية المقطع ${si + 1}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("none" to "بدون", "fade" to "تعتيم", "flash" to "وميض", "zoom" to "زووم بلور",
                                "whip" to "سحب", "shake" to "اهتزاز", "glitch" to "جليتش").forEach { (k, n) ->
                                Chip(n, c.trans == k) { upd(si) { it.copy(trans = k) } }
                            }
                        }
                        LSlider("مدة الانتقال ${c.transMs} مللي", c.transMs.toFloat(), 200f..1500f) { v -> upd(si) { it.copy(transMs = v.toLong()) } }
                        Chip("تطبيق على كل الانتقالات", false) {
                            p = p.copy(clips = p.clips.mapIndexed { i, x -> if (i > 0) x.copy(trans = c.trans, transMs = c.transMs) else x })
                        }
                        Text("دي تأثيرات على لحظة القطع (تعتيم/وميض/زووم/سحب/اهتزاز/جليتش)، مش تداخل بين مقطعين.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
                "tpl" -> {
                    Text("🧩 إنشاء قالب (إدارة القوالب)", fontWeight = FontWeight.Bold)
                    OutlinedTextField(tplName, { tplName = it }, Modifier.fillMaxWidth(), label = { Text("اسم القالب") }, singleLine = true)
                    OutlinedTextField(tplDesc, { tplDesc = it }, Modifier.fillMaxWidth(), label = { Text("وصف القالب") })
                    Text("التصنيف", fontSize = 13.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        tplCategories.filter { it.first != "all" }.forEach { (k, n) -> Chip(n, tplCat == k) { tplCat = k } }
                    }
                    Text("صورة الغلاف: ${if (tplCover != null) "تم الاختيار ✅" else "لسه"}", fontSize = 13.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip("🖼 من المعرض", false) { pickCover.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                        Chip("🎞 من أول لقطة", false) {
                            val c0 = p.clips.firstOrNull()
                            scope.launch {
                                val u = if (c0 == null) null else withContext(Dispatchers.IO) { makeCoverFromClip(ctx, c0) }
                                if (u != null) { tplCover = u; toast(ctx, "اتعمل الغلاف ✅") } else toast(ctx, "تعذر عمل الغلاف")
                            }
                        }
                        if (tplCover != null) Chip("حذف الغلاف", false) { tplCover = null }
                    }
                    Text("فيديو المعاينة: ${if (tplPreview != null) "جاهز ✅" else "لسه"}", fontSize = 13.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip(if (prevBusy) "جاري إنشاء المعاينة $prevProg%" else "🎬 إنشاء فيديو معاينة من تعديلك", false) {
                            if (!prevBusy) {
                                prevBusy = true
                                prevProg = 0
                                exo.pause()
                                scope.launch {
                                    try {
                                        val m = if (p.adj.enhance) withContext(Dispatchers.IO) { p.clips.associate { enhKey(it) to analyzeClip(ctx, it) } } else emptyMap()
                                        prevTr = runExport(ctx, p, 480, 1, m, false) { u, e ->
                                            prevBusy = false
                                            if (u != null) { tplPreview = u.toString(); toast(ctx, "اتعملت المعاينة ✅") }
                                            else toast(ctx, "فشل إنشاء المعاينة: ${e ?: ""}")
                                        }
                                    } catch (e: Exception) { prevBusy = false; toast(ctx, "فشل: ${e.message}") }
                                }
                            }
                        }
                        if (tplPreview != null) Chip("حذف المعاينة", false) { tplPreview = null }
                    }
                    Text("القالب بيحفظ: عدد اللقطات ومدة كل واحدة وسرعتها وانتقالها، الفلتر والتأثيرات، النصوص بحركتها وتوقيتها، الطبقات، والموسيقى.", fontSize = 12.sp, color = Color.Gray)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("قص تلقائي على إيقاع الموسيقى عند الاستخدام (لازم موسيقى)", Modifier.weight(1f), fontSize = 12.sp)
                        Switch(tplBeat, { tplBeat = it })
                    }
                    GradButton("💾 حفظ كقالب") {
                        if (tplName.isBlank()) toast(ctx, "اكتب اسم القالب الأول")
                        else {
                            saveTemplate(
                                ctx,
                                buildTemplate(p, tplName.trim(), if (tplBeat && p.music != null) beatStep else 0, tplDesc.trim(), tplCat, tplCover, tplPreview)
                            )
                            toast(ctx, "اتحفظ في صفحة القوالب ✅")
                        }
                    }
                }
            }
        }
        // شريط الأدوات
        Row(Modifier.fillMaxWidth().background(cBg).horizontalScroll(rememberScrollState()).padding(vertical = 6.dp)) {
            (if (create) listOf(
                Triple("layers", "🧱", "طبقات"), Triple("seg", "✂️", "عزل شخص"), Triple("fx", "🎬", "تأثيرات"),
                Triple("split", "🔲", "تقسيم"), Triple("text", "🔤", "نص"), Triple("filter", "⭐", "فلاتر"),
                Triple("color", "🎨", "ألوان"), Triple("audio", "🎵", "صوت"), Triple("trim", "⏱", "قص"),
                Triple("trans", "🔀", "انتقالات"), Triple("tpl", "🧩", "قالب")
            ) else listOf(
                Triple("trim", "✂️", "قص"), Triple("speed", "⏱", "سرعة"), Triple("text", "🔤", "نص"),
                Triple("filter", "⭐", "فلاتر"), Triple("color", "🎨", "ألوان"), Triple("audio", "🎵", "صوت"),
                Triple("enhance", "🪄", "تحسين"), Triple("trans", "🔀", "انتقالات"), Triple("tpl", "🧩", "قالب")
            )).forEach { (k, e, l) ->
                Column(Modifier.clickable { tab = k }.padding(horizontal = 16.dp, vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(e, fontSize = 20.sp)
                    Text(l, fontSize = 11.sp, color = if (tab == k) cPink else Color.Gray)
                }
            }
        }
    }

    if (showExport) {
        AlertDialog(
            onDismissRequest = { if (!exporting) showExport = false },
            containerColor = cCard,
            title = { Text("تصدير") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (doneUri != null) {
                        Text("✅ تم التصدير واتحفظ في المعرض (Movies/WazzanEdit)")
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Chip("TikTok", false) { shareVideo(ctx, doneUri!!, "com.zhiliaoapp.musically") }
                            Chip("YouTube", false) { shareVideo(ctx, doneUri!!, "com.google.android.youtube") }
                            Chip("WhatsApp", false) { shareVideo(ctx, doneUri!!, "com.whatsapp") }
                            Chip("المزيد", false) { shareVideo(ctx, doneUri!!, null) }
                        }
                    } else if (exporting) {
                        Text("جاري التصدير... سيب الشاشة مفتوحة")
                        LinearProgressIndicator(progress = { progress / 100f }, Modifier.fillMaxWidth(), color = cPink)
                        Text("$progress%", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    } else {
                        if (p.clips.size == 1 && p.clips[0].img) {
                            Chip("🖼 حفظ كصورة محسّنة (JPG)", false) {
                                scope.launch {
                                    val u = withContext(Dispatchers.IO) { saveEnhancedImage(ctx, p) }
                                    if (u != null) toast(ctx, "اتحفظت الصورة في Pictures/WazzanEdit ✅") else toast(ctx, "فشل حفظ الصورة")
                                }
                            }
                            Text("أو صدّرها كفيديو:", fontSize = 12.sp, color = Color.Gray)
                        }
                        Text("الدقة")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(720 to "720p", 1080 to "1080p", 2160 to "4K").forEach { (v, l) -> Chip(l, exRes == v) { exRes = v } }
                        }
                        Text("الجودة")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0 to "عادي", 1 to "جيد", 2 to "عالية").forEach { (v, l) -> Chip(l, exQ == v) { exQ = v } }
                        }
                        val (w, h) = outSize(p, exRes)
                        Text("الحجم النهائي: ${w}x$h • المدة ${fmt(totalMs(p))}", fontSize = 12.sp, color = Color.Gray)
                        errMsg?.let { Text("❌ $it", color = Color(0xFFFF6B6B), fontSize = 12.sp) }
                    }
                }
            },
            confirmButton = {
                if (doneUri == null && !exporting) GradButton("ابدأ التصدير") {
                    errMsg = null; progress = 0; exporting = true
                    scope.launch {
                        try {
                            val m = if (p.adj.enhance) withContext(Dispatchers.IO) { p.clips.associate { enhKey(it) to analyzeClip(ctx, it) } } else emptyMap()
                            trRef = runExport(ctx, p, exRes, exQ, m) { u, e ->
                                exporting = false; doneUri = u; errMsg = e
                            }
                        } catch (e: Exception) { exporting = false; errMsg = e.message }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    if (exporting) { trRef?.cancel(); exporting = false }
                    showExport = false
                }) { Text(if (exporting) "إلغاء" else "إغلاق") }
            }
        )
    }
}

