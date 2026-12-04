@file:OptIn(ExperimentalMaterial3Api::class, UnstableApi::class)

package com.wazzan.edit

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Typeface
import android.media.MediaMetadataRetriever
import android.media.MediaRecorder
import android.net.Uri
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
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.ChannelMixingAudioProcessor
import androidx.media3.common.audio.ChannelMixingMatrix
import androidx.media3.common.audio.SonicAudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.Brightness
import androidx.media3.effect.Contrast
import androidx.media3.effect.HslAdjustment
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

// ===================== إعدادات السيرفر (Supabase) =====================
// حط نفس الـ URL والـ anon key بتوع مشروع OVION. سيبهم فاضيين = التطبيق يشتغل بدون مزامنة.
object Cfg {
    const val URL = ""   // مثال: https://xxxx.supabase.co
    const val KEY = ""   // anon public key
}

// ===================== الألوان =====================
val cBg = Color(0xFF0B0B14)
val cCard = Color(0xFF171726)
val cCard2 = Color(0xFF232338)
val cPur = Color(0xFF7C3AED)
val cPink = Color(0xFFEC4899)
val cGrad = Brush.horizontalGradient(listOf(cPink, cPur))

// ===================== الموديلات =====================
data class Clip(val uri: String, val dur: Long, val start: Long, val end: Long, val speed: Float, val w: Int, val h: Int)
data class TextItem(val text: String, val color: Int, val size: Float, val x: Float, val y: Float, val bold: Boolean, val font: String)
data class Adj(
    val bright: Float = 0f, val contrast: Float = 0f, val sat: Float = 0f, val warm: Float = 0f,
    val filter: String = "none", val enhance: Boolean = false
)

data class Project(
    val id: String, val name: String, val clips: List<Clip>,
    val texts: List<TextItem> = emptyList(), val adj: Adj = Adj(),
    val music: String? = null, val voice: String? = null,
    val musicVol: Float = 0.6f, val origVol: Float = 1f, val mute: Boolean = false, val wm: String = ""
)

fun Project.toJson(): JSONObject = JSONObject().apply {
    put("id", id); put("name", name)
    put("clips", JSONArray(clips.map {
        JSONObject().put("u", it.uri).put("d", it.dur).put("s", it.start).put("e", it.end)
            .put("sp", it.speed.toDouble()).put("w", it.w).put("h", it.h)
    }))
    put("texts", JSONArray(texts.map {
        JSONObject().put("t", it.text).put("c", it.color).put("z", it.size.toDouble())
            .put("x", it.x.toDouble()).put("y", it.y.toDouble()).put("b", it.bold).put("f", it.font)
    }))
    put("adj", JSONObject().put("b", adj.bright.toDouble()).put("c", adj.contrast.toDouble())
        .put("s", adj.sat.toDouble()).put("w", adj.warm.toDouble()).put("f", adj.filter).put("e", adj.enhance))
    put("m", music ?: JSONObject.NULL); put("v", voice ?: JSONObject.NULL)
    put("mv", musicVol.toDouble()); put("ov", origVol.toDouble()); put("mu", mute); put("wm", wm)
}

fun projectFromJson(o: JSONObject): Project {
    val cs = o.getJSONArray("clips")
    val clips = (0 until cs.length()).map {
        val c = cs.getJSONObject(it)
        Clip(c.getString("u"), c.getLong("d"), c.getLong("s"), c.getLong("e"), c.getDouble("sp").toFloat(), c.getInt("w"), c.getInt("h"))
    }
    val ts = o.getJSONArray("texts")
    val texts = (0 until ts.length()).map {
        val t = ts.getJSONObject(it)
        TextItem(t.getString("t"), t.getInt("c"), t.getDouble("z").toFloat(), t.getDouble("x").toFloat(),
            t.getDouble("y").toFloat(), t.getBoolean("b"), t.getString("f"))
    }
    val a = o.getJSONObject("adj")
    return Project(
        o.getString("id"), o.getString("name"), clips, texts,
        Adj(a.getDouble("b").toFloat(), a.getDouble("c").toFloat(), a.getDouble("s").toFloat(),
            a.getDouble("w").toFloat(), a.getString("f"), a.getBoolean("e")),
        if (o.isNull("m")) null else o.getString("m"),
        if (o.isNull("v")) null else o.getString("v"),
        o.getDouble("mv").toFloat(), o.getDouble("ov").toFloat(), o.getBoolean("mu"), o.optString("wm", "")
    )
}

// ===================== التخزين والمزامنة =====================
fun prefs(ctx: Context) = ctx.getSharedPreferences("wz", Context.MODE_PRIVATE)
fun projDir(ctx: Context) = File(ctx.filesDir, "projects").apply { mkdirs() }

fun saveProject(ctx: Context, p: Project) {
    File(projDir(ctx), "${p.id}.json").writeText(p.toJson().toString())
    syncProject(ctx, p)
}

fun loadProjects(ctx: Context): List<Project> =
    (projDir(ctx).listFiles() ?: emptyArray()).sortedByDescending { it.lastModified() }.mapNotNull {
        try { projectFromJson(JSONObject(it.readText())) } catch (e: Exception) { null }
    }

fun deviceId(ctx: Context): String {
    val pr = prefs(ctx)
    return pr.getString("did", null) ?: UUID.randomUUID().toString().also { pr.edit().putString("did", it).apply() }
}

fun syncProject(ctx: Context, p: Project) {
    if (Cfg.URL.isBlank() || Cfg.KEY.isBlank() || !prefs(ctx).getBoolean("sync", true)) return
    val did = deviceId(ctx)
    Thread {
        try {
            val con = URL("${Cfg.URL}/rest/v1/wazzan_projects?on_conflict=id").openConnection() as HttpURLConnection
            con.requestMethod = "POST"
            con.setRequestProperty("apikey", Cfg.KEY)
            con.setRequestProperty("Authorization", "Bearer ${Cfg.KEY}")
            con.setRequestProperty("Content-Type", "application/json")
            con.setRequestProperty("Prefer", "resolution=merge-duplicates")
            con.doOutput = true
            val body = JSONObject().put("id", p.id).put("device_id", did).put("name", p.name).put("data", p.toJson())
            con.outputStream.use { it.write(body.toString().toByteArray()) }
            con.responseCode
            con.disconnect()
        } catch (_: Exception) {
        }
    }.start()
}

fun toast(ctx: Context, s: String) = Toast.makeText(ctx, s, Toast.LENGTH_SHORT).show()

fun persist(ctx: Context, u: Uri) {
    try { ctx.contentResolver.takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
}

suspend fun readClip(ctx: Context, uri: Uri): Clip? = withContext(Dispatchers.IO) {
    try {
        val r = MediaMetadataRetriever()
        r.setDataSource(ctx, uri)
        val d = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLong() ?: 0L
        var w = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toInt() ?: 0
        var h = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toInt() ?: 0
        val rot = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toInt() ?: 0
        r.release()
        if (rot == 90 || rot == 270) { val t = w; w = h; h = t }
        if (d <= 0 || w <= 0 || h <= 0) null else Clip(uri.toString(), d, 0, d, 1f, w, h)
    } catch (e: Exception) { null }
}

// ===================== المعالجة (Media3) =====================
fun ev(x: Float): Int = (((x / 2f).roundToInt()) * 2).coerceAtLeast(2)

fun outSize(p: Project, res: Int): Pair<Int, Int> {
    val c = p.clips.firstOrNull() ?: return Pair(ev(res * 9f / 16f), res)
    val w = c.w.toFloat(); val h = c.h.toFloat()
    return if (h >= w) Pair(ev(res.toFloat()), ev(res * h / w)) else Pair(ev(res * w / h), ev(res.toFloat()))
}

fun totalMs(p: Project): Long = p.clips.sumOf { ((it.end - it.start) / it.speed).toLong() }

fun colorEffects(a: Adj): List<Effect> {
    var br = a.bright; var ct = a.contrast; var st = a.sat; var wm = a.warm
    when (a.filter) {
        "cinema" -> { ct += .18f; st -= .12f; wm -= .15f; br -= .03f }
        "warm" -> { wm += .5f; st += .1f }
        "cool" -> { wm -= .5f }
        "bw" -> { st = -1f; ct += .1f }
        "vivid" -> { st += .45f; ct += .1f }
    }
    if (a.enhance) { ct += .12f; st += .2f; br += .03f }
    br = br.coerceIn(-1f, 1f); ct = ct.coerceIn(-1f, 1f); st = st.coerceIn(-1f, 1f); wm = wm.coerceIn(-1f, 1f)
    val l = mutableListOf<Effect>()
    if (wm != 0f) l.add(RgbAdjustment.Builder().setRedScale(1f + .25f * wm).setBlueScale(1f - .25f * wm).build())
    if (br != 0f) l.add(Brightness(br))
    if (ct != 0f) l.add(Contrast(ct))
    if (st != 0f) l.add(HslAdjustment.Builder().adjustSaturation(st * 100f).build())
    return l
}

fun overlayBitmap(w: Int, h: Int, texts: List<TextItem>, wm: String): Bitmap? {
    if (texts.isEmpty() && wm.isBlank()) return null
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    fun draw(t: String, color: Int, sizePx: Float, cx: Float, cy: Float, bold: Boolean, font: String) {
        val p = TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        p.color = color
        p.textSize = sizePx
        p.typeface = Typeface.create(font, if (bold) Typeface.BOLD else Typeface.NORMAL)
        p.setShadowLayer(sizePx * 0.08f, 0f, 0f, android.graphics.Color.BLACK)
        val maxW = (w * 0.9f).toInt()
        val lay = StaticLayout.Builder.obtain(t, 0, t.length, p, maxW).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
        c.save()
        c.translate(cx - lay.width / 2f, cy - lay.height / 2f)
        lay.draw(c)
        c.restore()
    }
    texts.forEach { draw(it.text, it.color, it.size * h, it.x * w, it.y * h, it.bold, it.font) }
    if (wm.isNotBlank()) {
        draw(wm, 0xB3FFFFFF.toInt(), 0.028f * h, w * 0.80f, h * 0.96f, true, "sans-serif")
    }
    return bmp
}

fun videoFx(adj: Adj, bmp: Bitmap?, w: Int, h: Int, speed: Float?): List<Effect> {
    val l = mutableListOf<Effect>()
    if (speed != null && speed != 1f) l.add(SpeedChangeEffect(speed))
    l.add(Presentation.createForWidthAndHeight(w, h, Presentation.LAYOUT_SCALE_TO_FIT))
    l.addAll(colorEffects(adj))
    if (bmp != null) {
        l.add(OverlayEffect(ImmutableList.of<TextureOverlay>(BitmapOverlay.createStaticBitmapOverlay(bmp))))
    }
    return l
}

fun volProc(v: Float): AudioProcessor = ChannelMixingAudioProcessor().apply {
    putChannelMixingMatrix(ChannelMixingMatrix.create(1, 1).scaleBy(v))
    putChannelMixingMatrix(ChannelMixingMatrix.create(2, 2).scaleBy(v))
}

fun saveToGallery(ctx: Context, f: File): Uri? = try {
    val v = ContentValues().apply {
        put(MediaStore.Video.Media.DISPLAY_NAME, "WazzanEdit_${System.currentTimeMillis()}.mp4")
        put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
        put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/WazzanEdit")
    }
    val u = ctx.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, v)!!
    ctx.contentResolver.openOutputStream(u)!!.use { o -> f.inputStream().use { it.copyTo(o) } }
    f.delete()
    u
} catch (e: Exception) { null }

fun shareVideo(ctx: Context, uri: Uri, pkg: String?) {
    val i = Intent(Intent.ACTION_SEND).apply {
        type = "video/mp4"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        if (pkg != null) setPackage(pkg)
    }
    try { ctx.startActivity(if (pkg == null) Intent.createChooser(i, "مشاركة") else i) }
    catch (e: Exception) { toast(ctx, "التطبيق ده مش متسطّب") }
}

fun runExport(ctx: Context, p: Project, res: Int, q: Int, onDone: (Uri?, String?) -> Unit): Transformer {
    val (w, h) = outSize(p, res)
    val bmp = overlayBitmap(w, h, p.texts, p.wm)
    val total = totalMs(p)
    val items = p.clips.map { c ->
        val mi = MediaItem.Builder().setUri(c.uri).setClippingConfiguration(
            MediaItem.ClippingConfiguration.Builder().setStartPositionMs(c.start).setEndPositionMs(c.end).build()
        ).build()
        val ap = mutableListOf<AudioProcessor>()
        if (c.speed != 1f) ap.add(SonicAudioProcessor().apply { setSpeed(c.speed) })
        if (p.origVol != 1f) ap.add(volProc(p.origVol))
        EditedMediaItem.Builder(mi).setRemoveAudio(p.mute)
            .setEffects(Effects(ap, videoFx(p.adj, bmp, w, h, c.speed))).build()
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
    val comp = Composition.Builder(seqs).build()

    val base = when (res) { 720 -> 5_000_000; 1080 -> 10_000_000; else -> 35_000_000 }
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
                    val u = saveToGallery(ctx, out)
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
                val r = MediaMetadataRetriever()
                r.setDataSource(ctx, Uri.parse(c.uri))
                val b = r.getFrameAtTime(c.start * 1000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                r.release()
                b?.let { Bitmap.createScaledBitmap(it, 160, (160f * it.height / it.width).toInt().coerceAtLeast(1), true) }
            } catch (e: Exception) { null }
        }
    }
    val b = bmp
    if (b != null) Image(b.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    else Box(Modifier.fillMaxSize().background(cCard2))
}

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

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) scope.launch {
            val cl = uris.mapNotNull { persist(ctx, it); readClip(ctx, it) }
            if (cl.isEmpty()) toast(ctx, "مقدرتش أقرا الفيديو")
            else {
                val nm = "مشروع " + SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date())
                project = Project(UUID.randomUUID().toString(), nm, cl, wm = prefs(ctx).getString("wm", "") ?: "")
                startTab = pendingTab
                screen = "editor"
            }
        }
    }
    fun newProject(tab: String) { pendingTab = tab; picker.launch(arrayOf("video/*")) }

    when (screen) {
        "editor" -> project?.let { p ->
            Editor(p, startTab) { saved -> saveProject(ctx, saved); project = null; screen = "home" }
        }
        else -> Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (screen) {
                    "projects" -> ProjectsScreen { p -> project = p; startTab = "trim"; screen = "editor" }
                    "settings" -> SettingsScreen()
                    else -> HomeScreen(::newProject)
                }
            }
            Row(Modifier.fillMaxWidth().background(cCard).padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf(Triple("home", "🏠", "الرئيسية"), Triple("projects", "📁", "مشاريعي"), Triple("settings", "⚙️", "الإعدادات")).forEach { (k, e, l) ->
                    Column(Modifier.clickable { screen = k }.padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(e, fontSize = 20.sp)
                        Text(l, fontSize = 11.sp, color = if (screen == k) cPink else Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(onNew: (String) -> Unit) {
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

// ===================== المحرر =====================
@Composable
fun Editor(init: Project, startTab: String, onBack: (Project) -> Unit) {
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
    fun syncAudio(playing: Boolean) {
        val q = pNow
        var gp = exo.currentPosition
        for (i in 0 until exo.currentMediaItemIndex.coerceAtMost(q.clips.size)) gp += q.clips[i].end - q.clips[i].start
        listOf(music, voice).forEach { pl ->
            if (pl.mediaItemCount > 0) { pl.seekTo(gp); pl.playWhenReady = playing }
        }
    }
    DisposableEffect(Unit) {
        val l = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) { syncAudio(isPlaying) }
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

    fun upd(i: Int, f: (Clip) -> Clip) { p = p.copy(clips = p.clips.mapIndexed { k, c -> if (k == i) f(c) else c }) }

    // المعاينة
    val clipKey = p.clips.map { "${it.uri}|${it.start}|${it.end}" }
    LaunchedEffect(clipKey) {
        delay(250)
        exo.setMediaItems(p.clips.map {
            MediaItem.Builder().setUri(it.uri).setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder().setStartPositionMs(it.start).setEndPositionMs(it.end).build()
            ).build()
        })
        exo.prepare()
    }
    LaunchedEffect(p.adj, p.texts, p.wm, p.clips.firstOrNull()?.uri) {
        delay(60)
        try {
            val (w, h) = outSize(p, 540)
            exo.setVideoEffects(videoFx(p.adj, overlayBitmap(w, h, p.texts, p.wm), w, h, null))
            // إعادة رسم الفريم الحالي عشان التعديل يظهر فورًا حتى والفيديو واقف
            if (!exo.isPlaying && exo.mediaItemCount > 0) exo.seekTo(exo.currentMediaItemIndex, exo.currentPosition)
        } catch (_: Exception) {}
    }

    // pickers
    val addVideo = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        scope.launch {
            val cl = uris.mapNotNull { persist(ctx, it); readClip(ctx, it) }
            if (cl.isNotEmpty()) p = p.copy(clips = p.clips + cl)
        }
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

    Column(Modifier.fillMaxSize().background(cBg)) {
        // الشريط العلوي
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { exo.pause(); onBack(p) }) { Text("‹ رجوع") }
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
        // التايم لاين
        LazyRow(
            Modifier.fillMaxWidth().height(82.dp), contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            itemsIndexed(p.clips) { i, c ->
                val shape = RoundedCornerShape(10.dp)
                Box(
                    Modifier.size(width = 96.dp, height = 66.dp).clip(shape)
                        .border(if (i == si) 2.dp else 0.dp, cPink, shape)
                        .clickable { selIdx = i; exo.seekTo(i, 0) }
                ) {
                    Thumb(c)
                    Text(
                        fmt(((c.end - c.start) / c.speed).toLong()) + if (c.speed != 1f) " x${c.speed}" else "",
                        Modifier.align(Alignment.BottomStart).background(Color(0x99000000)).padding(horizontal = 4.dp),
                        fontSize = 10.sp
                    )
                }
            }
            item {
                Box(
                    Modifier.size(width = 56.dp, height = 66.dp).clip(RoundedCornerShape(10.dp)).background(cCard2)
                        .clickable { addVideo.launch(arrayOf("video/*")) },
                    contentAlignment = Alignment.Center
                ) { Text("＋", fontSize = 24.sp) }
            }
        }
        // لوحة الأداة
        Column(
            Modifier.fillMaxWidth().height(200.dp).background(cCard).verticalScroll(rememberScrollState()).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val c = p.clips[si]
            when (tab) {
                "trim" -> {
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
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip("✂️ تقسيم عند المؤشر", false) {
                            val idx = exo.currentMediaItemIndex.coerceIn(0, p.clips.lastIndex)
                            val cc = p.clips[idx]
                            val at = cc.start + exo.currentPosition
                            if (at - cc.start > 300 && cc.end - at > 300) {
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
                    Text("سرعة المقطع ${si + 1} (أقل من 1 = Slow Motion)", fontSize = 13.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0.25f, 0.5f, 0.75f, 1f, 1.5f, 2f, 3f).forEach { s ->
                            Chip("x$s", c.speed == s) { upd(si) { it.copy(speed = s) } }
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
                    LSlider("الحجم", tSize, 0.02f..0.15f) { tSize = it }
                    LSlider("المكان أفقي", tX, 0.1f..0.9f) { tX = it }
                    LSlider("المكان رأسي", tY, 0.05f..0.95f) { tY = it }
                    GradButton("إضافة النص") {
                        if (tText.isNotBlank()) {
                            p = p.copy(texts = p.texts + TextItem(tText, tColor, tSize, tX, tY, tBold, tFont))
                            tText = ""
                        }
                    }
                    p.texts.forEachIndexed { i, t ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(t.text, Modifier.weight(1f), fontSize = 13.sp, maxLines = 1)
                            TextButton(onClick = { p = p.copy(texts = p.texts.filterIndexed { k, _ -> k != i }) }) { Text("✕") }
                        }
                    }
                    OutlinedTextField(p.wm, { p = p.copy(wm = it) }, Modifier.fillMaxWidth(), label = { Text("علامة مائية باسم قناتك") })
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
                            Text("يظبط الإضاءة والتباين والألوان للفيديو الباهت أو الضعيف", fontSize = 12.sp, color = Color.Gray)
                        }
                        Switch(p.adj.enhance, { p = p.copy(adj = p.adj.copy(enhance = it)) })
                    }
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
                    Text("التعليق الصوتي بيتسجل من لحظة الضغط، وبيتضاف من أول الفيديو.", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
        // شريط الأدوات
        Row(Modifier.fillMaxWidth().background(cBg).horizontalScroll(rememberScrollState()).padding(vertical = 6.dp)) {
            listOf(
                Triple("trim", "✂️", "قص"), Triple("speed", "⏱", "سرعة"), Triple("text", "🔤", "نص"),
                Triple("filter", "⭐", "فلاتر"), Triple("color", "🎨", "ألوان"), Triple("audio", "🎵", "صوت"),
                Triple("enhance", "🪄", "تحسين")
            ).forEach { (k, e, l) ->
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
            title = { Text("تصدير الفيديو") },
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
                    try {
                        trRef = runExport(ctx, p, exRes, exQ) { u, e ->
                            exporting = false; doneUri = u; errMsg = e
                        }
                    } catch (e: Exception) { exporting = false; errMsg = e.message }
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
