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
    var pendingTpl by remember { mutableStateOf<Template?>(null) }
    var selectedTemplate by remember { mutableStateOf<Template?>(null) }
    var createMode by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(20)) { uris ->
        if (uris.isNotEmpty()) scope.launch {
            val cl = uris.mapNotNull { persist(ctx, it); readClip(ctx, it) }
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
        val t = pendingTpl
        if (uris.isNotEmpty() && t != null) scope.launch {
            val cl = uris.mapNotNull { persist(ctx, it); readClip(ctx, it) }
            if (cl.isEmpty()) toast(ctx, "مقدرتش أقرا الملفات")
            else if (cl.size != t.slots.size) toast(ctx, "القالب محتاج ${t.slots.size} لقطات، وأنت اخترت ${cl.size}. افتحه واختار العدد المطلوب.")
            else {
                project = applyTemplate(t, cl, prefs(ctx).getString("wm", "") ?: "")
                createMode = false
                startTab = "text"
                screen = "editor"
            }
        }
    }
    fun launchGallery() { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)) }
    fun newProject(tab: String, create: Boolean = false) { pendingTab = tab; createMode = create; launchGallery() }
    fun useTemplate(t: Template) {
        pendingTpl = t
        toast(ctx, "اختار ${t.slots.size} فيديو/صورة بالترتيب")
        tplPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
    }

    when (screen) {
        "editor" -> project?.let { p ->
            Editor(p, startTab, createMode) { saved -> saveProject(ctx, saved); project = null; screen = "home" }
        }
        else -> Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (screen) {
                    "templates" -> TemplatesScreen(
                        onPreview = { selectedTemplate = it; screen = "template_preview" },
                        onCreate = { newProject("tpl", true) }
                    )
                    "template_preview" -> selectedTemplate?.let { t -> TemplatePreviewScreen(t, { useTemplate(t) }, { screen = "templates" }) }
                    "projects" -> ProjectsScreen { p -> project = p; createMode = false; startTab = "trim"; screen = "editor" }
                    "settings" -> SettingsScreen()
                    else -> HomeScreen({ newProject(it) }, { screen = "templates" }, { newProject("layers", true) })
                }
            }
            Row(Modifier.fillMaxWidth().background(cCard).padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf(
                    Triple("home", "🏠", "الرئيسية"), Triple("templates", "🧩", "قوالب"),
                    Triple("projects", "📁", "مشاريعي"), Triple("settings", "⚙️", "الإعدادات")
                ).forEach { (k, e, l) ->
                    Column(Modifier.clickable { screen = k }.padding(horizontal = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(e, fontSize = 20.sp)
                        Text(l, fontSize = 11.sp, color = if (screen == k) cPink else Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun TplCard(t: Template, onClick: (Template) -> Unit, onDelete: (() -> Unit)?) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(cCard)
            .clickable { onClick(t) }.padding(12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.size(76.dp, 104.dp).clip(RoundedCornerShape(13.dp)).background(
            Brush.linearGradient(listOf(cPur, cPink, Color(0xFF111827)))
        ), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(t.emoji, fontSize = 29.sp)
                Text("WZ", color = Color.White.copy(alpha = .8f), fontSize = 10.sp, fontWeight = FontWeight.Black)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(t.name, fontWeight = FontWeight.Bold)
            Text(t.desc, fontSize = 12.sp, color = Color.LightGray, maxLines = 2)
            Text("${t.slots.size} لقطات  •  ${fmt(t.slots.sumOf { it.d })}", fontSize = 11.sp, color = cPink)
            Text(if (t.previewUri != null) "▶ معاينة متاحة" else "قالب جاهز للتطبيق", fontSize = 10.sp, color = Color.Gray)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("›", fontSize = 27.sp, color = Color.White)
            if (onDelete != null) TextButton(onClick = onDelete) { Text("حذف", color = Color(0xFFFF7777), fontSize = 11.sp) }
        }
    }
}

@Composable
fun TemplatesScreen(onPreview: (Template) -> Unit, onCreate: () -> Unit) {
    val ctx = LocalContext.current
    var mine by remember { mutableStateOf(loadTemplates(ctx)) }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("الكل") }
    val all = remember(mine) { mine + builtinTemplates }
    val filtered = all.filter { (query.isBlank() || it.name.contains(query, true) || it.desc.contains(query, true)) &&
        (category == "الكل" || when (category) {
            "سينمائي" -> it.adj.filter in listOf("cinema", "bw", "vintage")
            "ألوان" -> it.adj.filter in listOf("warm", "vivid")
            "حركة" -> it.texts.any { tx -> tx.anim != "none" } || it.fx.zoom != "none"
            else -> true
        }) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("اكتشف القوالب", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Text("قوالب فيديو جاهزة للتخصيص", fontSize = 12.sp, color = Color.Gray)
            }
            Text("${all.size} قالب", color = cPink, fontWeight = FontWeight.Bold)
        }
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("ابحث عن قالب") }, leadingIcon = { Text("⌕", fontSize = 22.sp) })
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("الكل", "سينمائي", "ألوان", "حركة").forEach { cat ->
                val selected = category == cat
                Surface(shape = RoundedCornerShape(30.dp), color = if (selected) cPur else cCard,
                    modifier = Modifier.clickable { category = cat }) {
                    Text(cat, Modifier.padding(horizontal = 16.dp, vertical = 9.dp), color = Color.White, fontSize = 12.sp)
                }
            }
        }
        GradButton("＋  ADMIN | استوديو إنشاء القوالب", Modifier.fillMaxWidth()) { onCreate() }
        Text("من الاستوديو تقدر تضيف فيديوهات وصور وموسيقى من جهازك، وتتحكم في النصوص والفلاتر والتأثيرات، ثم تحفظ القالب باسمك.", color = Color.Gray, fontSize = 12.sp)
        if (mine.isNotEmpty()) {
            Text("قوالبي", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            mine.filter { query.isBlank() || it.name.contains(query, true) }.forEach { t ->
                TplCard(t, onPreview) {
                    File(tplDir(ctx), "${t.id}.json").delete()
                    mine = loadTemplates(ctx)
                }
            }
        }
        Text("قوالب Wazzan الجاهزة", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        filtered.filter { it.builtin }.forEach { t -> TplCard(t, onPreview, null) }
        if (filtered.isEmpty()) Text("مفيش قوالب مطابقة للبحث.", color = Color.Gray)
        Spacer(Modifier.height(12.dp))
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
            val item = if (t.previewIsImage) MediaItem.Builder().setUri(Uri.parse(uri)).setImageDurationMs(12000).build() else MediaItem.fromUri(Uri.parse(uri))
            player.setMediaItem(item); player.repeatMode = Player.REPEAT_MODE_ONE
            player.volume = if (t.music != null) 0f else 1f
            player.prepare(); player.playWhenReady = true
        }
    }
    LaunchedEffect(t.music) {
        t.music?.let { musicPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(it))); musicPlayer.repeatMode = Player.REPEAT_MODE_ONE; musicPlayer.volume = t.musicVol.coerceIn(0f, 1f); musicPlayer.prepare(); musicPlayer.playWhenReady = true }
    }
    Column(Modifier.fillMaxSize().background(cBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("‹ رجوع") }
            Spacer(Modifier.weight(1f))
            Text("معاينة القالب", fontWeight = FontWeight.Bold)
        }
        Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(22.dp)).background(Color.Black), contentAlignment = Alignment.Center) {
            if (t.previewUri != null) {
                AndroidView(factory = { c -> PlayerView(c).apply { this.player = player; useController = true; setShowNextButton(false); setShowPreviousButton(false) } }, modifier = Modifier.fillMaxSize())
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(t.emoji, fontSize = 64.sp)
                    Text(t.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text("القالب ده محتاج تختار صورك أو فيديوهاتك عشان تشوف النتيجة النهائية.", color = Color.LightGray, fontSize = 13.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(horizontal = 24.dp))
                }
            }
        }
        Text(t.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(t.desc, color = Color.Gray, fontSize = 13.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${t.slots.size} لقطات", color = cPink)
            Text("${fmt(t.slots.sumOf { it.d })} تقريبًا", color = Color.Gray)
            Text(if (t.music != null) "🎵 موسيقى مرفقة" else "🎵 أضف موسيقاك", color = Color.Gray)
        }
        GradButton("استخدام القالب  ← اختيار الصور والفيديوهات", Modifier.fillMaxWidth()) { onUse() }
        Text("سيتم فتح معرض الصور والفيديوهات في هاتفك. اختار اللقطات بالترتيب المطلوب.", color = Color.Gray, fontSize = 11.sp)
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("مزامنة المشاريع مع السيرفر", Modifier.weight(1f))
            Switch(sync, { sync = it; pr.edit().putBoolean("sync", it).apply() })
        }
        Text("Wazzan Edit v1.0 — حرر.. حسّن.. أبدع!", color = Color.Gray, fontSize = 12.sp)
    }
}

