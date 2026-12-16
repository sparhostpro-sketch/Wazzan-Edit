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
import androidx.activity.result.PickVisualMediaRequest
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

// ===================== النشاط =====================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = 0xFF0B0B14.toInt()
        window.navigationBarColor = 0xFF0B0B14.toInt()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = cPur, background = cBg, surface = cBg)) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(Modifier.fillMaxSize(), color = cBg) { App() }
                }
            }
        }
    }
}

@Composable
fun App() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var screen by remember { mutableStateOf("home") }
    var project by remember { mutableStateOf<Project?>(null) }
    var startTab by remember { mutableStateOf("trim") }
    var pendingTab by remember { mutableStateOf("trim") }
    var createMode by remember { mutableStateOf(false) }
    var selectedTemplate by remember { mutableStateOf<Template?>(null) }
    var fillClips by remember { mutableStateOf<List<Clip>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(20)) { uris ->
        if (uris.isNotEmpty()) scope.launch {
            busy = true
            val cl = uris.mapNotNull { importClip(ctx, it) }
            busy = false
            if (cl.isEmpty()) toast(ctx, "مقدرتش أقرا الملفات")
            else {
                val nm = "مشروع " + SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date())
                project = Project(UUID.randomUUID().toString(), nm, cl, wm = prefs(ctx).getString("wm", "") ?: "")
                startTab = pendingTab
                screen = "editor"
            }
        }
    }
    val tplPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(20)) { uris ->
        val t = selectedTemplate
        if (uris.isNotEmpty() && t != null) scope.launch {
            busy = true
            val cl = uris.mapNotNull { importClip(ctx, it) }
            busy = false
            if (cl.isEmpty()) toast(ctx, "مقدرتش أقرا الملفات")
            else { fillClips = cl; screen = "template_fill" }
        }
    }
    fun newProject(tab: String, create: Boolean = false) {
        pendingTab = tab
        createMode = create
        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
    }
    fun useTemplate(t: Template) {
        selectedTemplate = t
        toast(ctx, "اختار ${t.slots.size} لقطات بالترتيب")
        tplPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
    }
    fun finishTemplate(t: Template, chosen: List<Clip>) {
        scope.launch {
            busy = true
            var np = applyTemplate(t, chosen, prefs(ctx).getString("wm", "") ?: "")
            val tm = t.music
            if (t.beatStep > 0 && tm != null) {
                val bts = withContext(Dispatchers.IO) { try { detectBeats(ctx, tm, 180000L) } catch (e: Exception) { emptyList<Long>() } }
                np = quantizeToBeats(np, bts, t.beatStep)
            }
            busy = false
            project = np
            createMode = false
            startTab = "text"
            screen = "editor"
        }
    }
    BackHandler(enabled = screen == "template_preview" || screen == "template_fill" || screen == "template_edit") { screen = "templates" }

    Box(Modifier.fillMaxSize()) {
        when (screen) {
            "editor" -> project?.let { p ->
                Editor(p, startTab, createMode) { saved -> saveProject(ctx, saved); project = null; screen = "home" }
            }
            "template_fill" -> selectedTemplate?.let { t ->
                TemplateFillScreen(t, fillClips, { screen = "templates" }, { chosen -> finishTemplate(t, chosen) })
            }
            "template_edit" -> selectedTemplate?.let { t -> TemplateEditScreen(t) { screen = "templates" } }
            else -> Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when (screen) {
                        "templates" -> TemplatesScreen(
                            onPreview = { selectedTemplate = it; screen = "template_preview" },
                            onUse = { useTemplate(it) },
                            onCreate = { newProject("tpl", true) },
                            onEdit = { selectedTemplate = it; screen = "template_edit" }
                        )
                        "template_preview" -> selectedTemplate?.let { t ->
                            TemplatePreviewScreen(t, { useTemplate(t) }, { screen = "templates" })
                        }
                        "projects" -> ProjectsScreen { p -> project = p; createMode = false; startTab = "trim"; screen = "editor" }
                        "settings" -> SettingsScreen()
                        else -> HomeScreen({ newProject(it) }, { screen = "templates" }, { newProject("layers", true) })
                    }
                }
                val navSel = if (screen.startsWith("template")) "templates" else screen
                Row(Modifier.fillMaxWidth().background(cCard).padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf(
                        Triple("home", "🏠", "الرئيسية"), Triple("templates", "🧩", "القوالب"),
                        Triple("projects", "📁", "مشاريعي"), Triple("settings", "⚙️", "الإعدادات")
                    ).forEach { (k, e, l) ->
                        Column(Modifier.clickable { screen = k }.padding(horizontal = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(e, fontSize = 20.sp)
                            Text(l, fontSize = 11.sp, color = if (navSel == k) cPink else Color.Gray)
                        }
                    }
                }
            }
        }
        if (busy) {
            Box(Modifier.fillMaxSize().background(Color(0xAA000000)), contentAlignment = Alignment.Center) {
                Text("جاري تجهيز الملفات...", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun HomeScreen(onNew: (String) -> Unit, onTemplates: () -> Unit, onStudio: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.dp))
        Box(Modifier.size(84.dp).clip(RoundedCornerShape(24.dp)).background(cGrad), contentAlignment = Alignment.Center) {
            Text("🎬", fontSize = 40.sp)
        }
        Spacer(Modifier.height(10.dp))
        Text("Wazzan Edit", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        Text("Edit • Create • Inspire", fontSize = 13.sp, color = Color.Gray)
        Spacer(Modifier.height(20.dp))
        GradButton("＋  مشروع جديد", Modifier.fillMaxWidth()) { onNew("trim") }
        Spacer(Modifier.height(8.dp))
        GradButton("🧩  قوالب جاهزة", Modifier.fillMaxWidth()) { onTemplates() }
        Spacer(Modifier.height(8.dp))
        GradButton("✨  ستوديو الإنشاء", Modifier.fillMaxWidth()) { onStudio() }
        Spacer(Modifier.height(16.dp))
        val tools = listOf(
            Triple("🪄", "تحسين الجودة", "enhance"), Triple("✂️", "قص ودمج", "trim"),
            Triple("🎨", "تعديل الألوان", "color"), Triple("🎙️", "استوديو الصوت", "audio"),
            Triple("🔤", "الكتابة والترجمة", "text"), Triple("⭐", "المؤثرات والفلاتر", "filter")
        )
        tools.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { (e, l, k) ->
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(cCard).clickable { onNew(k) }.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) { Text(e, fontSize = 28.sp); Spacer(Modifier.height(6.dp)); Text(l, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
fun ProjectsScreen(onOpen: (Project) -> Unit) {
    val ctx = LocalContext.current
    var list by remember { mutableStateOf(loadProjects(ctx)) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("مشاريعي", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        if (list.isEmpty()) Text("لسه معندكش مشاريع محفوظة", color = Color.Gray)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            list.forEach { p ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(14.dp)).background(cCard)
                        .clickable { onOpen(p) }.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(p.name, fontWeight = FontWeight.Bold)
                        Text("${p.clips.size} مقطع • ${fmt(totalMs(p))}", fontSize = 12.sp, color = Color.Gray)
                    }
                    TextButton(onClick = {
                        File(projDir(ctx), "${p.id}.json").delete(); list = loadProjects(ctx)
                    }) { Text("🗑") }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen() {
    val ctx = LocalContext.current
    val pr = prefs(ctx)
    var res by remember { mutableIntStateOf(pr.getInt("res", 1080)) }
    var wm by remember { mutableStateOf(pr.getString("wm", "") ?: "") }
    var sync by remember { mutableStateOf(pr.getBoolean("sync", true)) }
    var groq by remember { mutableStateOf(pr.getString("groq", "") ?: "") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("الإعدادات", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("جودة التصدير الافتراضية")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(720 to "720p", 1080 to "1080p", 2160 to "4K").forEach { (v, l) ->
                Chip(l, res == v) { res = v; pr.edit().putInt("res", v).apply() }
            }
        }
        OutlinedTextField(wm, { wm = it; pr.edit().putString("wm", it).apply() }, Modifier.fillMaxWidth(),
            label = { Text("علامة مائية باسم قناتك (للمشاريع الجديدة)") })
        OutlinedTextField(groq, { groq = it; pr.edit().putString("groq", it).apply() }, Modifier.fillMaxWidth(),
            label = { Text("مفتاح Groq للترجمة التلقائية (مجاني من console.groq.com)") }, singleLine = true)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("مزامنة المشاريع مع السيرفر", Modifier.weight(1f))
            Switch(sync, { sync = it; pr.edit().putBoolean("sync", it).apply() })
        }
        Text("Wazzan Edit v1.0 — حرر.. حسّن.. أبدع!", color = Color.Gray, fontSize = 12.sp)
    }
}

