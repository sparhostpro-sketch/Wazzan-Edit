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

// ===================== واجهة القوالب =====================
val tplCategories = listOf(
    "all" to "الكل", "tiktok" to "TikTok", "photos" to "الصور", "memories" to "الذكريات", "travel" to "السفر",
    "events" to "المناسبات", "cinema" to "سينمائية", "fast" to "سريعة", "transitions" to "انتقالات"
)

fun catName(id: String): String = when (id) {
    "tiktok" -> "قوالب TikTok"; "photos" -> "قوالب الصور"; "memories" -> "قوالب الذكريات"; "travel" -> "قوالب السفر"
    "events" -> "قوالب المناسبات"; "cinema" -> "قوالب سينمائية"; "fast" -> "قوالب سريعة"; "transitions" -> "انتقالات احترافية"
    else -> "قوالب"
}

fun catColors(id: String): List<Color> = when (id) {
    "tiktok" -> listOf(Color(0xFFEC4899), Color(0xFF7C3AED))
    "photos" -> listOf(Color(0xFFF59E0B), Color(0xFFEF4444))
    "memories" -> listOf(Color(0xFFB45309), Color(0xFF78350F))
    "travel" -> listOf(Color(0xFF0EA5E9), Color(0xFF14B8A6))
    "events" -> listOf(Color(0xFFD946EF), Color(0xFFF43F5E))
    "cinema" -> listOf(Color(0xFF1F2937), Color(0xFF111827))
    "fast" -> listOf(Color(0xFFFACC15), Color(0xFFF97316))
    else -> listOf(Color(0xFF6366F1), Color(0xFF0EA5E9))
}

@Composable
fun TemplateCover(t: Template, modifier: Modifier) {
    val ctx = LocalContext.current
    val bmp by produceState<Bitmap?>(null, t.coverUri) {
        val u = t.coverUri
        value = if (u == null) null else withContext(Dispatchers.IO) {
            try {
                val o = BitmapFactory.Options().apply { inSampleSize = 4 }
                ctx.contentResolver.openInputStream(Uri.parse(u))?.use { BitmapFactory.decodeStream(it, null, o) }
            } catch (e: Exception) { null }
        }
    }
    Box(
        modifier.clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(catColors(t.category))),
        contentAlignment = Alignment.Center
    ) {
        val b = bmp
        if (b != null) Image(b.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(t.emoji, fontSize = 30.sp)
            Text("WZ", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun TplCard(t: Template, onPreview: (Template) -> Unit, onUse: (Template) -> Unit, onEdit: (() -> Unit)?) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(cCard).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TemplateCover(t, Modifier.size(width = 78.dp, height = 112.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(t.name, fontWeight = FontWeight.Bold)
            Text(t.desc, fontSize = 12.sp, color = Color.LightGray, maxLines = 2)
            Text(
                "${t.slots.size} ${if (t.slots.size == 1) "ملف" else "ملفات"} • ${fmt(t.slots.sumOf { it.d })} • ${catName(t.category)}",
                fontSize = 11.sp, color = cPink
            )
            Text(if (t.previewUri != null) "▶ فيديو معاينة متاح" else "بدون فيديو معاينة", fontSize = 10.sp, color = Color.Gray)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip("▶ مشاهدة", false) { onPreview(t) }
                GradButton("استخدام") { onUse(t) }
                if (onEdit != null) Chip("✏️ تعديل", false) { onEdit() }
            }
        }
    }
}

@Composable
fun TemplatesScreen(onPreview: (Template) -> Unit, onUse: (Template) -> Unit, onCreate: () -> Unit, onEdit: (Template) -> Unit) {
    val ctx = LocalContext.current
    var mine by remember { mutableStateOf(loadTemplates(ctx)) }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("all") }
    var showImport by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    fun ok(t: Template) = (query.isBlank() || t.name.contains(query, true) || t.desc.contains(query, true)) &&
        (category == "all" || t.category == category)
    val shownMine = mine.filter { ok(it) }
    val shown = builtinTemplates.filter { ok(it) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("القوالب", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Text("اختار قالب، شوفه، واستخدمه على صورك وفيديوهاتك", fontSize = 12.sp, color = Color.Gray)
            }
            Text("${mine.size + builtinTemplates.size} قالب", color = cPink, fontWeight = FontWeight.Bold)
        }
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("ابحث عن قالب") })
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            tplCategories.forEach { (k, n) -> Chip(n, category == k) { category = k } }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            GradButton("＋ إنشاء قالب (إدارة)", Modifier.weight(1f)) { onCreate() }
            Chip("📥 استيراد", false) { showImport = true }
        }
        if (shownMine.isNotEmpty()) {
            Text("قوالبي (${shownMine.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            shownMine.forEach { t -> TplCard(t, onPreview, onUse) { onEdit(t) } }
        }
        Text("قوالب جاهزة (${shown.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        shown.forEach { TplCard(it, onPreview, onUse, null) }
        if (shown.isEmpty() && shownMine.isEmpty()) Text("مفيش قوالب مطابقة للبحث", color = Color.Gray)
        Spacer(Modifier.height(8.dp))
    }
    if (showImport) {
        AlertDialog(
            onDismissRequest = { showImport = false },
            containerColor = cCard,
            title = { Text("استيراد قالب") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("الصق كود القالب (JSON) اللي صدّرته أو استلمته.", fontSize = 12.sp, color = Color.Gray)
                    OutlinedTextField(importText, { importText = it }, Modifier.fillMaxWidth().height(160.dp))
                }
            },
            confirmButton = {
                GradButton("استيراد") {
                    try {
                        val t = templateFromJson(JSONObject(importText.trim()))
                        saveTemplate(ctx, t.copy(id = UUID.randomUUID().toString(), builtin = false))
                        mine = loadTemplates(ctx)
                        importText = ""
                        showImport = false
                        toast(ctx, "اتضاف القالب ✅")
                    } catch (e: Exception) { toast(ctx, "الكود غير صالح") }
                }
            },
            dismissButton = { TextButton(onClick = { showImport = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
fun TemplatePreviewScreen(t: Template, onUse: () -> Unit, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val player = remember(t.id) { ExoPlayer.Builder(ctx).build() }
    val musicPlayer = remember(t.id) { ExoPlayer.Builder(ctx).build() }
    DisposableEffect(t.id) { onDispose { player.release(); musicPlayer.release() } }
    LaunchedEffect(t.previewUri, t.previewIsImage) {
        val uri = t.previewUri
        if (uri != null) {
            val item = if (t.previewIsImage) MediaItem.Builder().setUri(Uri.parse(uri)).setImageDurationMs(8000).build()
            else MediaItem.fromUri(Uri.parse(uri))
            player.setMediaItem(item)
            player.repeatMode = Player.REPEAT_MODE_ONE
            player.volume = 1f
            player.prepare()
            player.playWhenReady = true
        }
    }
    // موسيقى القالب بتتشغل مع الفيديو فقط لو مفيش صوت في فيديو المعاينة نفسه
    LaunchedEffect(t.music, t.previewUri) {
        val m = t.music
        if (m != null && (t.previewUri == null || t.previewIsImage)) {
            musicPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(m)))
            musicPlayer.repeatMode = Player.REPEAT_MODE_ONE
            musicPlayer.volume = t.musicVol.coerceIn(0f, 1f)
            musicPlayer.prepare()
            musicPlayer.playWhenReady = true
        }
    }
    val total = t.slots.sumOf { it.d }
    Column(Modifier.fillMaxSize().background(cBg).verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("‹ رجوع") }
            Spacer(Modifier.weight(1f))
            Text("معاينة القالب", fontWeight = FontWeight.Bold)
        }
        Box(Modifier.fillMaxWidth().height(380.dp).clip(RoundedCornerShape(22.dp)).background(Color.Black), contentAlignment = Alignment.Center) {
            if (t.previewUri != null) {
                AndroidView(factory = { c ->
                    PlayerView(c).apply {
                        this.player = player
                        useController = true
                        setShowNextButton(false)
                        setShowPreviousButton(false)
                    }
                }, modifier = Modifier.fillMaxSize())
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(20.dp)) {
                    TemplateCover(t, Modifier.size(width = 120.dp, height = 170.dp))
                    Text("مفيش فيديو معاينة للقالب ده لسه", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("النتيجة هتظهر على لقطاتك أنت بعد ما تختارهم، وتقدر تعدلها في المحرر.", color = Color.LightGray, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
        }
        Text(t.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(t.desc, color = Color.Gray, fontSize = 13.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${t.slots.size} ${if (t.slots.size == 1) "ملف" else "ملفات"} مطلوبة", color = cPink)
            Text("المدة ${fmt(total)}", color = Color.Gray)
            Text(if (t.music != null) "🎵 موسيقى" else "🎵 بدون موسيقى", color = Color.Gray)
        }
        val inside = buildList {
            if (t.adj.filter != "none") add("فلتر ${t.adj.filter}")
            if (t.adj.enhance) add("تحسين تلقائي")
            if (t.fx.zoom != "none") add("زووم ${t.fx.zoom}")
            if (t.fx.split > 0) add("تقسيم شاشة")
            if (t.fx.vignette > 0f) add("فينيت")
            if (t.fx.grain > 0f) add("حبيبات")
            if (t.fx.bars > 0f) add("شريطين سينما")
            if (t.fx.border > 0f) add("إطار")
            if (t.fx.seg != "none") add("عزل شخص")
            if (t.fx.blur > 0f) add("موشن بلور")
            t.slots.firstOrNull { it.trans != "none" }?.let { add("انتقال ${it.trans}") }
            if (t.texts.isNotEmpty()) add("${t.texts.size} نص متحرك")
            if (t.layers.isNotEmpty()) add("${t.layers.size} طبقة")
        }
        if (inside.isNotEmpty()) Text("جواه: " + inside.joinToString(" • "), color = Color.LightGray, fontSize = 12.sp)
        GradButton("استخدام القالب  ← اختيار الصور والفيديوهات", Modifier.fillMaxWidth()) { onUse() }
        Text("هيتفتح معرض الصور والفيديوهات في موبايلك، اختار اللقطات بالترتيب المطلوب.", color = Color.Gray, fontSize = 11.sp)
    }
}

// شاشة اختيار لقطات القالب: عدد مطلوب، ترتيب، حذف، استبدال، إضافة
@Composable
fun TemplateFillScreen(t: Template, initial: List<Clip>, onBack: () -> Unit, onDone: (List<Clip>) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var clips by remember { mutableStateOf(initial) }
    var replaceIdx by remember { mutableIntStateOf(-1) }
    var busy by remember { mutableStateOf(false) }
    val need = t.slots.size
    val addPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(20)) { uris ->
        if (uris.isNotEmpty()) scope.launch {
            busy = true
            val cl = uris.mapNotNull { importClip(ctx, it) }
            clips = clips + cl
            busy = false
        }
    }
    val replacePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val i = replaceIdx
        if (uri != null && i in clips.indices) scope.launch {
            busy = true
            val nc = importClip(ctx, uri)
            if (nc != null) clips = clips.mapIndexed { k, c -> if (k == i) nc else c }
            busy = false
        }
    }
    Column(Modifier.fillMaxSize().background(cBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("‹ رجوع") }
            Spacer(Modifier.weight(1f))
            Text("لقطات «${t.name}»", fontWeight = FontWeight.Bold)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("${clips.size} / $need", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = if (clips.size >= need) Color(0xFF22C55E) else cPink)
            Spacer(Modifier.width(10.dp))
            Text(
                when {
                    busy -> "جاري استيراد الملفات..."
                    clips.size < need -> "ناقص ${need - clips.size} — ضيف لقطات"
                    clips.size > need -> "زيادة ${clips.size - need} — هيتجاهل الأخيرين"
                    else -> "العدد تمام ✅"
                },
                fontSize = 13.sp, color = Color.Gray
            )
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            clips.forEachIndexed { i, c ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(if (i < need) cCard else Color(0xFF2A1A1A)).padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(Modifier.size(width = 60.dp, height = 84.dp).clip(RoundedCornerShape(10.dp))) { Thumb(c) }
                    Column(Modifier.weight(1f)) {
                        Text("لقطة ${i + 1}${if (i >= need) " (زيادة)" else ""}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            (if (c.img) "🖼 صورة" else "🎬 فيديو ${fmt(c.dur)}") +
                                (t.slots.getOrNull(i)?.let { " • مطلوب ${fmt(it.d)}" } ?: ""),
                            fontSize = 11.sp, color = Color.Gray
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row {
                            Text("⬆️", Modifier.clickable {
                                if (i > 0) { val l = clips.toMutableList(); val x = l[i]; l[i] = l[i - 1]; l[i - 1] = x; clips = l }
                            }.padding(6.dp))
                            Text("⬇️", Modifier.clickable {
                                if (i < clips.lastIndex) { val l = clips.toMutableList(); val x = l[i]; l[i] = l[i + 1]; l[i + 1] = x; clips = l }
                            }.padding(6.dp))
                        }
                        Row {
                            Text("🔄", Modifier.clickable {
                                replaceIdx = i
                                replacePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                            }.padding(6.dp))
                            Text("🗑", Modifier.clickable { clips = clips.filterIndexed { k, _ -> k != i } }.padding(6.dp))
                        }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Chip("➕ إضافة لقطات", false) { addPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)) }
        }
        if (clips.size >= need && !busy) GradButton("إنشاء الفيديو ←", Modifier.fillMaxWidth()) { onDone(clips.take(need)) }
        else Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(cCard2).padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            Text("لازم تختار $need لقطات على الأقل", color = Color.Gray)
        }
    }
}

// تعديل قالب محفوظ: بيانات، غلاف، معاينة، لقطات، نصوص، موسيقى، حذف، تصدير
@Composable
fun TemplateEditScreen(t0: Template, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var t by remember { mutableStateOf(t0) }
    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { u ->
        if (u != null) scope.launch { val f = copyToMedia(ctx, u); if (f != null) t = t.copy(coverUri = Uri.fromFile(f).toString()) }
    }
    val previewPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { u ->
        if (u != null) scope.launch {
            val mime = ctx.contentResolver.getType(u) ?: ""
            val f = copyToMedia(ctx, u)
            if (f != null) t = t.copy(previewUri = Uri.fromFile(f).toString(), previewIsImage = mime.startsWith("image/"))
        }
    }
    val musicPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u ->
        if (u != null) { persist(ctx, u); t = t.copy(music = u.toString()) }
    }
    val total = (t.slots.sumOf { it.d } / 1000f).coerceAtLeast(1f)
    Column(Modifier.fillMaxSize().background(cBg).verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("‹ رجوع") }
            Spacer(Modifier.weight(1f))
            Text("تعديل القالب", fontWeight = FontWeight.Bold)
        }
        OutlinedTextField(t.name, { t = t.copy(name = it) }, Modifier.fillMaxWidth(), label = { Text("اسم القالب") }, singleLine = true)
        OutlinedTextField(t.desc, { t = t.copy(desc = it) }, Modifier.fillMaxWidth(), label = { Text("وصف القالب") })
        Text("التصنيف", fontSize = 13.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            tplCategories.filter { it.first != "all" }.forEach { (k, n) -> Chip(n, t.category == k) { t = t.copy(category = k) } }
        }
        Text("الغلاف والمعاينة", fontSize = 13.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            TemplateCover(t, Modifier.size(width = 50.dp, height = 70.dp))
            Chip("🖼 صورة غلاف", false) { coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
            if (t.coverUri != null) Chip("حذف الغلاف", false) { t = t.copy(coverUri = null) }
            Chip("🎬 فيديو معاينة", false) { previewPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)) }
            if (t.previewUri != null) Chip("حذف المعاينة", false) { t = t.copy(previewUri = null, previewIsImage = false) }
        }
        Text("اللقطات (${t.slots.size})", fontWeight = FontWeight.Bold)
        t.slots.forEachIndexed { i, s ->
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(cCard).padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LSlider("لقطة ${i + 1}: ${"%.1f".format(s.d / 1000f)} ثانية", s.d.toFloat(), 500f..15000f) { v ->
                    t = t.copy(slots = t.slots.mapIndexed { k, x -> if (k == i) x.copy(d = v.toLong()) else x })
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0.5f, 0.75f, 1f, 1.5f, 2f).forEach { sp ->
                        Chip("x$sp", s.sp == sp) { t = t.copy(slots = t.slots.mapIndexed { k, x -> if (k == i) x.copy(sp = sp) else x }) }
                    }
                }
                if (i > 0) Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("none" to "بدون", "fade" to "تعتيم", "flash" to "وميض", "zoom" to "زووم", "whip" to "سحب", "shake" to "اهتزاز", "glitch" to "جليتش").forEach { (k, n) ->
                        Chip(n, s.trans == k) { t = t.copy(slots = t.slots.mapIndexed { j, x -> if (j == i) x.copy(trans = k) else x }) }
                    }
                }
            }
        }
        Text("النصوص (${t.texts.size})", fontWeight = FontWeight.Bold)
        t.texts.forEachIndexed { i, tx ->
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(cCard).padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(tx.text, { v -> t = t.copy(texts = t.texts.mapIndexed { k, x -> if (k == i) x.copy(text = v) else x }) }, Modifier.fillMaxWidth(), singleLine = true)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("none" to "ثابت", "fade" to "ظهور", "slide" to "انزلاق", "pop" to "تكبير").forEach { (k, n) ->
                        Chip(n, tx.anim == k) { t = t.copy(texts = t.texts.mapIndexed { j, x -> if (j == i) x.copy(anim = k) else x }) }
                    }
                }
                LSlider("يظهر من ${"%.1f".format(tx.startMs / 1000f)} ث", tx.startMs / 1000f, 0f..total) { v ->
                    t = t.copy(texts = t.texts.mapIndexed { k, x -> if (k == i) x.copy(startMs = (v * 1000).toLong()) else x })
                }
                LSlider("ينتهي ${"%.1f".format(tx.endMs / 1000f)} ث (0 = للآخر)", tx.endMs / 1000f, 0f..total) { v ->
                    t = t.copy(texts = t.texts.mapIndexed { k, x -> if (k == i) x.copy(endMs = (v * 1000).toLong()) else x })
                }
                Chip("🗑 حذف النص", false) { t = t.copy(texts = t.texts.filterIndexed { k, _ -> k != i }) }
            }
        }
        Text("الموسيقى", fontWeight = FontWeight.Bold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(if (t.music == null) "🎵 إضافة موسيقى" else "🎵 تغيير الموسيقى", t.music != null) { musicPicker.launch(arrayOf("audio/*")) }
            if (t.music != null) Chip("حذف الموسيقى", false) { t = t.copy(music = null, beatStep = 0) }
        }
        if (t.music != null) {
            LSlider("مستوى الموسيقى", t.musicVol, 0f..1.5f) { v -> t = t.copy(musicVol = v) }
            Text("قص تلقائي على الإيقاع", fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0 to "بدون", 1 to "كل ضربة", 2 to "كل 2", 4 to "كل 4").forEach { (k, n) -> Chip(n, t.beatStep == k) { t = t.copy(beatStep = k) } }
            }
        }
        GradButton("💾 حفظ التعديلات", Modifier.fillMaxWidth()) {
            if (t.name.isBlank()) toast(ctx, "اكتب اسم القالب")
            else { saveTemplate(ctx, t); toast(ctx, "اتحفظ التعديل ✅"); onBack() }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip("📤 تصدير (مشاركة الكود)", false) {
                val i = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, t.toJson().toString()) }
                try { ctx.startActivity(Intent.createChooser(i, "تصدير القالب")) } catch (e: Exception) { toast(ctx, "تعذر المشاركة") }
            }
            Chip("🗑 حذف القالب", false) {
                File(tplDir(ctx), "${t.id}.json").delete()
                toast(ctx, "اتحذف القالب")
                onBack()
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
