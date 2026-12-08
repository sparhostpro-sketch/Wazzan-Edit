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
import androidx.media3.common.GlEffect
import androidx.media3.common.GlShaderProgram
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
data class Clip(val uri: String, val dur: Long, val start: Long, val end: Long, val speed: Float, val w: Int, val h: Int, val img: Boolean = false)
data class TextItem(
    val text: String, val color: Int, val size: Float, val x: Float, val y: Float, val bold: Boolean, val font: String,
    val anim: String = "none", val startMs: Long = 0, val endMs: Long = 0
)
data class Adj(
    val bright: Float = 0f, val contrast: Float = 0f, val sat: Float = 0f, val warm: Float = 0f,
    val filter: String = "none", val enhance: Boolean = false
)

data class Project(
    val id: String, val name: String, val clips: List<Clip>,
    val texts: List<TextItem> = emptyList(), val adj: Adj = Adj(),
    val music: String? = null, val voice: String? = null,
    val musicVol: Float = 0.6f, val origVol: Float = 1f, val mute: Boolean = false, val wm: String = "",
    val fx: Fx = Fx(), val layers: List<Layer> = emptyList()
)

data class Fx(
    val split: Int = 0, val gap: Float = 0.008f, val tileZoom: Float = 1.3f,
    val blur: Float = 0f, val blurPulse: Boolean = false,
    val vignette: Float = 0f, val grain: Float = 0f, val bars: Float = 0f, val border: Float = 0f,
    val zoom: String = "none", val zoomAmt: Float = 0.25f,
    val seg: String = "none", val segColor: Int = android.graphics.Color.WHITE, val segWidth: Float = 0.012f,
    val segGlow: Boolean = true, val segPreview: Boolean = false
)

data class Layer(
    val id: String, val type: String, val src: String,
    val x: Float = 0.5f, val y: Float = 0.5f, val scale: Float = 1f, val rot: Float = 0f, val alpha: Float = 1f,
    val startMs: Long = 0, val endMs: Long = 0, val anim: String = "none",
    val move: Boolean = false, val x2: Float = 0.5f, val y2: Float = 0.5f, val scale2: Float = 1f, val rot2: Float = 0f,
    val ease: String = "out", val color: Int = android.graphics.Color.WHITE, val thick: Float = 0.012f
)

fun Fx.toJ(): JSONObject = JSONObject().put("sp", split).put("gp", gap.toDouble()).put("tz", tileZoom.toDouble())
    .put("bl", blur.toDouble()).put("bp", blurPulse).put("vg", vignette.toDouble()).put("gr", grain.toDouble())
    .put("br", bars.toDouble()).put("bd", border.toDouble()).put("zm", zoom).put("za", zoomAmt.toDouble())
    .put("sg", seg).put("sc", segColor).put("sw", segWidth.toDouble()).put("sgl", segGlow).put("spv", segPreview)

fun fxFromJ(o: JSONObject) = Fx(
    o.optInt("sp", 0), o.optDouble("gp", 0.008).toFloat(), o.optDouble("tz", 1.3).toFloat(),
    o.optDouble("bl", 0.0).toFloat(), o.optBoolean("bp", false), o.optDouble("vg", 0.0).toFloat(),
    o.optDouble("gr", 0.0).toFloat(), o.optDouble("br", 0.0).toFloat(), o.optDouble("bd", 0.0).toFloat(),
    o.optString("zm", "none"), o.optDouble("za", 0.25).toFloat(),
    o.optString("sg", "none"), o.optInt("sc", android.graphics.Color.WHITE), o.optDouble("sw", 0.012).toFloat(),
    o.optBoolean("sgl", true), o.optBoolean("spv", false)
)

fun Layer.toJ(): JSONObject = JSONObject().put("id", id).put("ty", type).put("src", src)
    .put("x", x.toDouble()).put("y", y.toDouble()).put("sc", scale.toDouble()).put("r", rot.toDouble())
    .put("a", alpha.toDouble()).put("st", startMs).put("en", endMs).put("an", anim).put("mv", move)
    .put("x2", x2.toDouble()).put("y2", y2.toDouble()).put("sc2", scale2.toDouble()).put("r2", rot2.toDouble())
    .put("ea", ease).put("co", color).put("th", thick.toDouble())

fun layerFromJ(o: JSONObject) = Layer(
    o.getString("id"), o.getString("ty"), o.optString("src", ""),
    o.optDouble("x", 0.5).toFloat(), o.optDouble("y", 0.5).toFloat(), o.optDouble("sc", 1.0).toFloat(),
    o.optDouble("r", 0.0).toFloat(), o.optDouble("a", 1.0).toFloat(),
    o.optLong("st", 0), o.optLong("en", 0), o.optString("an", "none"),
    o.optBoolean("mv", false), o.optDouble("x2", 0.5).toFloat(), o.optDouble("y2", 0.5).toFloat(),
    o.optDouble("sc2", 1.0).toFloat(), o.optDouble("r2", 0.0).toFloat(),
    o.optString("ea", "out"), o.optInt("co", android.graphics.Color.WHITE), o.optDouble("th", 0.012).toFloat()
)

data class Slot(val d: Long, val sp: Float)
data class Template(
    val id: String, val name: String, val desc: String, val slots: List<Slot>, val adj: Adj,
    val texts: List<TextItem>, val music: String?, val musicVol: Float, val wm: String,
    val builtin: Boolean = false, val emoji: String = "🎞",
    val fx: Fx = Fx(), val layers: List<Layer> = emptyList()
)

fun Clip.toJ(): JSONObject = JSONObject().put("u", uri).put("d", dur).put("s", start).put("e", end)
    .put("sp", speed.toDouble()).put("w", w).put("h", h).put("i", img)

fun clipFromJ(c: JSONObject) = Clip(
    c.getString("u"), c.getLong("d"), c.getLong("s"), c.getLong("e"), c.getDouble("sp").toFloat(),
    c.getInt("w"), c.getInt("h"), c.optBoolean("i", false)
)

fun TextItem.toJ(): JSONObject = JSONObject().put("t", text).put("c", color).put("z", size.toDouble())
    .put("x", x.toDouble()).put("y", y.toDouble()).put("b", bold).put("f", font)
    .put("a", anim).put("st", startMs).put("en", endMs)

fun textFromJ(t: JSONObject) = TextItem(
    t.getString("t"), t.getInt("c"), t.getDouble("z").toFloat(), t.getDouble("x").toFloat(),
    t.getDouble("y").toFloat(), t.getBoolean("b"), t.getString("f"),
    t.optString("a", "none"), t.optLong("st", 0), t.optLong("en", 0)
)

fun Adj.toJ(): JSONObject = JSONObject().put("b", bright.toDouble()).put("c", contrast.toDouble())
    .put("s", sat.toDouble()).put("w", warm.toDouble()).put("f", filter).put("e", enhance)

fun adjFromJ(a: JSONObject) = Adj(
    a.getDouble("b").toFloat(), a.getDouble("c").toFloat(), a.getDouble("s").toFloat(),
    a.getDouble("w").toFloat(), a.getString("f"), a.getBoolean("e")
)

fun Project.toJson(): JSONObject = JSONObject().apply {
    put("id", id); put("name", name)
    put("clips", JSONArray(clips.map { it.toJ() }))
    put("texts", JSONArray(texts.map { it.toJ() }))
    put("adj", adj.toJ())
    put("fx", fx.toJ()); put("layers", JSONArray(layers.map { it.toJ() }))
    put("m", music ?: JSONObject.NULL); put("v", voice ?: JSONObject.NULL)
    put("mv", musicVol.toDouble()); put("ov", origVol.toDouble()); put("mu", mute); put("wm", wm)
}

fun projectFromJson(o: JSONObject): Project {
    val cs = o.getJSONArray("clips")
    val ts = o.getJSONArray("texts")
    return Project(
        o.getString("id"), o.getString("name"),
        (0 until cs.length()).map { clipFromJ(cs.getJSONObject(it)) },
        (0 until ts.length()).map { textFromJ(ts.getJSONObject(it)) },
        adjFromJ(o.getJSONObject("adj")),
        if (o.isNull("m")) null else o.getString("m"),
        if (o.isNull("v")) null else o.getString("v"),
        o.getDouble("mv").toFloat(), o.getDouble("ov").toFloat(), o.getBoolean("mu"), o.optString("wm", ""),
        fx = o.optJSONObject("fx")?.let { fxFromJ(it) } ?: Fx(),
        layers = o.optJSONArray("layers")?.let { arr -> (0 until arr.length()).map { layerFromJ(arr.getJSONObject(it)) } } ?: emptyList()
    )
}

fun Template.toJson(): JSONObject = JSONObject().apply {
    put("id", id); put("name", name); put("desc", desc); put("e", emoji)
    put("slots", JSONArray(slots.map { JSONObject().put("d", it.d).put("s", it.sp.toDouble()) }))
    put("adj", adj.toJ())
    put("texts", JSONArray(texts.map { it.toJ() }))
    put("m", music ?: JSONObject.NULL); put("mv", musicVol.toDouble()); put("wm", wm)
    put("fx", fx.toJ()); put("layers", JSONArray(layers.map { it.toJ() }))
}

fun templateFromJson(o: JSONObject): Template {
    val ss = o.getJSONArray("slots")
    val ts = o.getJSONArray("texts")
    return Template(
        o.getString("id"), o.getString("name"), o.optString("desc", ""),
        (0 until ss.length()).map { Slot(ss.getJSONObject(it).getLong("d"), ss.getJSONObject(it).getDouble("s").toFloat()) },
        adjFromJ(o.getJSONObject("adj")),
        (0 until ts.length()).map { textFromJ(ts.getJSONObject(it)) },
        if (o.isNull("m")) null else o.getString("m"),
        o.getDouble("mv").toFloat(), o.optString("wm", ""), false, o.optString("e", "🧩"),
        o.optJSONObject("fx")?.let { fxFromJ(it) } ?: Fx(),
        o.optJSONArray("layers")?.let { arr -> (0 until arr.length()).map { layerFromJ(arr.getJSONObject(it)) } } ?: emptyList()
    )
}

fun tplDir(ctx: Context) = File(ctx.filesDir, "templates").apply { mkdirs() }

fun saveTemplate(ctx: Context, t: Template) {
    File(tplDir(ctx), "${t.id}.json").writeText(t.toJson().toString())
}

fun loadTemplates(ctx: Context): List<Template> =
    (tplDir(ctx).listFiles() ?: emptyArray()).sortedByDescending { it.lastModified() }.mapNotNull {
        try { templateFromJson(JSONObject(it.readText())) } catch (e: Exception) { null }
    }

fun buildTemplate(p: Project, name: String): Template = Template(
    UUID.randomUUID().toString(), name, "${p.clips.size} مقطع • ${fmt(totalMs(p))}",
    p.clips.map { Slot(((it.end - it.start) / it.speed).toLong(), it.speed) },
    p.adj, p.texts, p.music, p.musicVol, p.wm, false, "🧩",
    p.fx, p.layers.filter { it.type != "img" }
)

fun applyTemplate(t: Template, media: List<Clip>, defaultWm: String): Project {
    val clips = media.mapIndexed { i, c ->
        val s = t.slots.getOrElse(i) { t.slots.last() }
        if (c.img) c.copy(dur = s.d, start = 0, end = s.d, speed = 1f)
        else {
            val src = (s.d * s.sp).toLong().coerceIn(300L, c.dur)
            c.copy(start = 0, end = src, speed = s.sp)
        }
    }
    return Project(
        UUID.randomUUID().toString(), t.name, clips, t.texts, t.adj, t.music, null, t.musicVol, 1f, false,
        if (t.wm.isNotBlank()) t.wm else defaultWm, fx = t.fx, layers = t.layers
    )
}

val WHITE = android.graphics.Color.WHITE
val YELLOW = android.graphics.Color.YELLOW

val baseTemplates = listOf(
    Template(
        "b1", "ريلز سينمائي", "3 لقطات بفلتر سينمائي وعنوان بحركة تكبير",
        listOf(Slot(2500, 1f), Slot(2500, 1f), Slot(2500, 1f)), Adj(filter = "cinema"),
        listOf(TextItem("عنوانك هنا", WHITE, 0.07f, 0.5f, 0.5f, true, "sans-serif-black", "pop", 300, 2500)),
        null, 0.6f, "", true, "🎬"
    ),
    Template(
        "b2", "ذكريات دافئة", "5 صور أو مقاطع بألوان دافئة وكتابة بتظهر بالتدريج",
        List(5) { Slot(3000, 1f) }, Adj(filter = "warm"),
        listOf(TextItem("ذكرياتنا", YELLOW, 0.06f, 0.5f, 0.85f, true, "serif", "fade", 200, 4000)),
        null, 0.6f, "", true, "💛"
    ),
    Template(
        "b3", "فلوج حيوي", "4 مقاطع بألوان حيوية وتحسين تلقائي وعنوان بينزلق",
        List(4) { Slot(2000, 1f) }, Adj(filter = "vivid", enhance = true),
        listOf(TextItem("يومي", WHITE, 0.07f, 0.5f, 0.15f, true, "sans-serif-black", "slide", 200, 2000)),
        null, 0.6f, "", true, "🌈"
    ),
    Template(
        "b4", "دراما أبيض وأسود", "3 لقطات سلو موشن بأبيض وأسود",
        List(3) { Slot(3000, 0.5f) }, Adj(filter = "bw", contrast = 0.1f),
        listOf(TextItem("دراما", WHITE, 0.08f, 0.5f, 0.5f, false, "serif", "fade", 300, 3000)),
        null, 0.6f, "", true, "⚫"
    ),
    Template(
        "b5", "قصة سريعة", "6 لقطات قصيرة بإيقاع سريع وكلمة بتنط",
        List(6) { Slot(1500, 1f) }, Adj(enhance = true),
        listOf(TextItem("جديد!", 0xFFEC4899.toInt(), 0.09f, 0.5f, 0.2f, true, "sans-serif-black", "pop", 100, 1500)),
        null, 0.6f, "", true, "⚡"
    )
)

val studioTemplates = listOf(
    Template(
        "s1", "عزل الشخص + حدود نيون", "ظل أبيض وحدود مضيئة بتتحرك مع الشخص (محتاج فيديو فيه شخص واضح)",
        listOf(Slot(6000, 1f)), Adj(enhance = true),
        listOf(TextItem("اسمك هنا", WHITE, 0.08f, 0.5f, 0.82f, true, "sans-serif-black", "slide", 500, 0)),
        null, 0.6f, "", true, "✂️",
        Fx(seg = "both", segColor = 0xFF22D3EE.toInt(), segWidth = 0.012f, segGlow = true)
    ),
    Template(
        "s2", "ظل أبيض للشخص", "الشخص يتحول لظل أبيض والخلفية زي ما هي",
        listOf(Slot(6000, 1f)), Adj(),
        listOf(TextItem("عنوانك", WHITE, 0.07f, 0.5f, 0.15f, true, "sans-serif-black", "fade", 300, 0)),
        null, 0.6f, "", true, "⚪",
        Fx(seg = "sil", segColor = android.graphics.Color.WHITE)
    ),
    Template(
        "s3", "حدود نيون متحركة", "حدود مضيئة بتنبض حوالين الشخص",
        listOf(Slot(6000, 1f)), Adj(contrast = 0.1f),
        emptyList(), null, 0.6f, "", true, "💡",
        Fx(seg = "outline", segColor = 0xFFEC4899.toInt(), segWidth = 0.014f, segGlow = true)
    ),
    Template(
        "s4", "سينمائي أبيض وأسود", "أبيض وأسود بتباين عالي وشريطين سينما وزووم بطيء وحبيبات فيلم",
        List(3) { Slot(3000, 1f) }, Adj(filter = "bw", contrast = 0.2f, bright = -0.05f),
        listOf(TextItem("سينما", WHITE, 0.05f, 0.5f, 0.88f, false, "serif", "fade", 300, 0)),
        null, 0.6f, "", true, "🎞",
        Fx(vignette = 0.55f, grain = 0.08f, bars = 0.09f, zoom = "in", zoomAmt = 0.2f)
    ),
    Template(
        "s5", "سبليت سكرين 4 إطارات", "الشاشة متقسمة 4 إطارات بفواصل بيضا وزووم نابض",
        listOf(Slot(5000, 1f)), Adj(filter = "bw", contrast = 0.15f),
        emptyList(), null, 0.6f, "", true, "🔲",
        Fx(split = 4, gap = 0.008f, tileZoom = 1.4f, zoom = "pulse", zoomAmt = 0.12f)
    ),
    Template(
        "s6", "إطار أبيض وزووم", "إطار أبيض حوالين الفيديو مع إطار متحرك وزووم تدريجي",
        listOf(Slot(5000, 1f)), Adj(filter = "cinema"),
        emptyList(), null, 0.6f, "", true, "🖼",
        Fx(border = 0.035f, zoom = "in", zoomAmt = 0.3f, vignette = 0.3f),
        listOf(Layer("f1", "frame", "", move = true, scale2 = 0.8f, anim = "fade"))
    ),
    Template(
        "s7", "موشن بلور وزووم", "مقطع حيوي بزووم نابض وموشن بلور",
        listOf(Slot(4000, 1f)), Adj(filter = "vivid"),
        emptyList(), null, 0.6f, "", true, "💨",
        Fx(blur = 0.3f, blurPulse = true, zoom = "pulse", zoomAmt = 0.2f)
    )
)

val builtinTemplates = studioTemplates + baseTemplates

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
        val type = ctx.contentResolver.getType(uri) ?: ""
        if (type.startsWith("image/")) {
            val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, o) }
            var w = o.outWidth
            var h = o.outHeight
            val ori = ctx.contentResolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)
            } ?: 1
            if (ori == 6 || ori == 8) { val t = w; w = h; h = t }
            if (w <= 0 || h <= 0) null else Clip(uri.toString(), 5000, 0, 5000, 1f, w, h, true)
        } else {
            val r = MediaMetadataRetriever()
            r.setDataSource(ctx, uri)
            val d = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLong() ?: 0L
            var w = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toInt() ?: 0
            var h = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toInt() ?: 0
            val rot = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toInt() ?: 0
            r.release()
            if (rot == 90 || rot == 270) { val t = w; w = h; h = t }
            if (d <= 0 || w <= 0 || h <= 0) null else Clip(uri.toString(), d, 0, d, 1f, w, h)
        }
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

fun capSz(w: Int, h: Int): Pair<Int, Int> {
    val m = minOf(w, h)
    if (m <= 1080) return Pair(w, h)
    val f = 1080f / m
    return Pair(ev(w * f), ev(h * f))
}

// [سطوع، تباين، تشبع، حرارة]
fun effParams(a: Adj): FloatArray {
    var br = a.bright; var ct = a.contrast; var st = a.sat; var wm = a.warm
    when (a.filter) {
        "cinema" -> { ct += .18f; st -= .12f; wm -= .15f; br -= .03f }
        "warm" -> { wm += .5f; st += .1f }
        "cool" -> { wm -= .5f }
        "bw" -> { st = -1f; ct += .1f }
        "vivid" -> { st += .45f; ct += .1f }
    }
    if (a.enhance) { ct += .12f; st += .2f; br += .03f }
    return floatArrayOf(br.coerceIn(-1f, 1f), ct.coerceIn(-1f, 1f), st.coerceIn(-1f, 1f), wm.coerceIn(-1f, 1f))
}

fun colorEffects(a: Adj): List<Effect> {
    val e = effParams(a)
    val br = e[0]; val ct = e[1]; val st = e[2]; val wm = e[3]
    val l = mutableListOf<Effect>()
    if (wm != 0f) l.add(RgbAdjustment.Builder().setRedScale(1f + .25f * wm).setBlueScale(1f - .25f * wm).build())
    if (br != 0f) l.add(Brightness(br))
    if (ct != 0f) l.add(Contrast(ct))
    if (st != 0f) l.add(HslAdjustment.Builder().adjustSaturation(st * 100f).build())
    return l
}

fun adjMatrix(a: Adj): ColorMatrix {
    val e = effParams(a)
    val br = e[0]; val ct = e[1]; val st = e[2]; val wm = e[3]
    val m = ColorMatrix()
    m.setSaturation(1f + st)
    val k = 1f + ct
    val t = 128f * (1f - k) + br * 255f
    m.postConcat(ColorMatrix(floatArrayOf(k, 0f, 0f, 0f, t, 0f, k, 0f, 0f, t, 0f, 0f, k, 0f, t, 0f, 0f, 0f, 1f, 0f)))
    m.postConcat(ColorMatrix(floatArrayOf(1f + .25f * wm, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 1f - .25f * wm, 0f, 0f, 0f, 0f, 0f, 1f, 0f)))
    return m
}

fun allTexts(texts: List<TextItem>, wm: String): List<TextItem> =
    if (wm.isBlank()) texts else texts + TextItem(wm, 0xB3FFFFFF.toInt(), 0.028f, 0.80f, 0.96f, true, "sans-serif")

fun drawTextOn(c: Canvas, w: Int, h: Int, t: TextItem) {
    val p = TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG)
    p.color = t.color
    p.textSize = t.size * h
    p.typeface = Typeface.create(t.font, if (t.bold) Typeface.BOLD else Typeface.NORMAL)
    p.setShadowLayer(t.size * h * 0.08f, 0f, 0f, android.graphics.Color.BLACK)
    val maxW = (w * 0.9f).toInt()
    val lay = StaticLayout.Builder.obtain(t.text, 0, t.text.length, p, maxW).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
    c.save()
    c.translate(t.x * w - lay.width / 2f, t.y * h - lay.height / 2f)
    lay.draw(c)
    c.restore()
}

fun overlayBitmap(w: Int, h: Int, texts: List<TextItem>, wm: String): Bitmap? {
    val all = allTexts(texts, wm)
    if (all.isEmpty()) return null
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    all.forEach { drawTextOn(c, w, h, it) }
    return bmp
}

fun textBitmap(w: Int, h: Int, t: TextItem): Bitmap {
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    drawTextOn(Canvas(bmp), w, h, t)
    return bmp
}

// زمن المعاينة (بالمللي ثانية) بيتحدّث من المحرر عشان حركة النص تظهر في المعاينة
object PV { @Volatile var ms: Long = 0L }

// نص متحرك: صورة شفافة بحجم الفريم + إعدادات تتغير مع الوقت (شفافية/حجم/انزلاق)
class AnimOverlay(private val bmp: Bitmap, private val t: TextItem, private val preview: Boolean) : BitmapOverlay() {
    override fun getBitmap(presentationTimeUs: Long): Bitmap = bmp

    override fun getOverlaySettings(presentationTimeUs: Long): OverlaySettings {
        val ms = if (preview) PV.ms else presentationTimeUs / 1000
        val cx = 2f * t.x - 1f
        val cy = 1f - 2f * t.y
        val end = if (t.endMs <= 0L) Long.MAX_VALUE else t.endMs
        var alpha = 1f
        var scale = 1f
        var dy = 0f
        if (ms < t.startMs || ms > end) {
            alpha = 0f
        } else if (t.anim != "none") {
            val p = ((ms - t.startMs) / 600f).coerceIn(0f, 1f)
            val e = 1f - (1f - p) * (1f - p)
            when (t.anim) {
                "fade" -> alpha = e
                "slide" -> { alpha = e; dy = -(1f - e) * 0.3f }
                "pop" -> { alpha = e; scale = (e * (1f + 0.15f * sin(PI.toFloat() * p))).coerceAtLeast(0.02f) }
            }
            if (end != Long.MAX_VALUE) alpha *= ((end - ms) / 400f).coerceIn(0f, 1f)
        }
        return OverlaySettings.Builder()
            .setBackgroundFrameAnchor(cx, cy + dy)
            .setOverlayFrameAnchor(cx, cy)
            .setScale(scale, scale)
            .setAlphaScale(alpha)
            .build()
    }
}

// ---------- طبقات الصور/الإيموجي/الإطارات ----------
object LayerCache { val map = LinkedHashMap<String, Bitmap>() }

fun loadLayerImage(ctx: Context, uri: String, maxSide: Int): Bitmap? {
    LayerCache.map[uri]?.let { return it }
    return try {
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        ctx.contentResolver.openInputStream(Uri.parse(uri))?.use { BitmapFactory.decodeStream(it, null, o) }
        var s = 1
        while (maxOf(o.outWidth, o.outHeight) / s > maxSide) s *= 2
        val o2 = BitmapFactory.Options().apply { inSampleSize = s }
        val b = ctx.contentResolver.openInputStream(Uri.parse(uri))?.use { BitmapFactory.decodeStream(it, null, o2) }
        if (b != null) {
            if (LayerCache.map.size > 8) LayerCache.map.remove(LayerCache.map.keys.first())
            LayerCache.map[uri] = b
        }
        b
    } catch (e: Exception) { null }
}

fun layerBitmap(ctx: Context, w: Int, h: Int, l: Layer): Bitmap? {
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    when (l.type) {
        "img" -> {
            val src = loadLayerImage(ctx, l.src, 1600) ?: return null
            val k = minOf(w * 0.5f / src.width, h * 0.5f / src.height)
            val dw = src.width * k
            val dh = src.height * k
            c.drawBitmap(
                src, null, android.graphics.RectF((w - dw) / 2f, (h - dh) / 2f, (w + dw) / 2f, (h + dh) / 2f),
                Paint(Paint.FILTER_BITMAP_FLAG)
            )
        }
        "emoji" -> {
            val p = TextPaint(Paint.ANTI_ALIAS_FLAG)
            p.textSize = h * 0.16f
            p.textAlign = Paint.Align.CENTER
            val fm = p.fontMetrics
            c.drawText(l.src, w / 2f, h / 2f - (fm.ascent + fm.descent) / 2f, p)
        }
        "frame" -> {
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            p.style = Paint.Style.STROKE
            p.color = l.color
            p.strokeWidth = l.thick * w
            c.drawRoundRect(android.graphics.RectF(w * 0.06f, h * 0.06f, w * 0.94f, h * 0.94f), w * 0.02f, w * 0.02f, p)
        }
    }
    return bmp
}

fun easeF(kind: String, p: Float): Float = when (kind) {
    "in" -> p * p
    "out" -> 1f - (1f - p) * (1f - p)
    "inout" -> p * p * (3f - 2f * p)
    else -> p
}

class LayerOverlay(private val bmp: Bitmap, private val l: Layer, private val total: Long, private val preview: Boolean) : BitmapOverlay() {
    override fun getBitmap(presentationTimeUs: Long): Bitmap = bmp

    override fun getOverlaySettings(presentationTimeUs: Long): OverlaySettings {
        val ms = if (preview) PV.ms else presentationTimeUs / 1000
        val end = if (l.endMs <= 0L) Long.MAX_VALUE else l.endMs
        var x = l.x
        var y = l.y
        var sc = l.scale
        var rot = l.rot
        var alpha = l.alpha
        var dy = 0f
        var an = 1f
        if (ms < l.startMs || ms > end) {
            alpha = 0f
        } else {
            if (l.move) {
                val span = (minOf(end, total) - l.startMs).coerceAtLeast(1L)
                val pr = ((ms - l.startMs) / span.toFloat()).coerceIn(0f, 1f)
                val e = easeF(l.ease, pr)
                x = l.x + (l.x2 - l.x) * e
                y = l.y + (l.y2 - l.y) * e
                sc = l.scale + (l.scale2 - l.scale) * e
                rot = l.rot + (l.rot2 - l.rot) * e
            }
            if (l.anim != "none") {
                val p = ((ms - l.startMs) / 600f).coerceIn(0f, 1f)
                val e = 1f - (1f - p) * (1f - p)
                when (l.anim) {
                    "fade" -> alpha *= e
                    "slide" -> { alpha *= e; dy = -(1f - e) * 0.3f }
                    "pop" -> { alpha *= e; an = (e * (1f + 0.15f * sin(PI.toFloat() * p))).coerceAtLeast(0.02f) }
                    "spin" -> { alpha *= e; rot += (1f - e) * 360f; an = e.coerceAtLeast(0.02f) }
                    "bounce" -> dy = abs(sin(p * PI.toFloat() * 3f)) * (1f - p) * 0.2f
                }
                if (end != Long.MAX_VALUE) alpha *= ((end - ms) / 400f).coerceIn(0f, 1f)
            }
        }
        val s = (sc * an).coerceAtLeast(0.01f)
        return OverlaySettings.Builder()
            .setOverlayFrameAnchor(0f, 0f)
            .setBackgroundFrameAnchor(2f * x - 1f, 1f - 2f * y + dy)
            .setScale(s, s)
            .setRotationDegrees(rot)
            .setAlphaScale(alpha.coerceIn(0f, 1f))
            .build()
    }
}

fun overlayEffect(ctx: Context, p: Project, w: Int, h: Int, total: Long, preview: Boolean): Effect? {
    val texts = allTexts(p.texts, p.wm)
    if (texts.isEmpty() && p.layers.isEmpty()) return null
    val (bw, bh) = capSz(w, h)
    val b = ImmutableList.builder<TextureOverlay>()
    p.layers.forEach { l -> layerBitmap(ctx, bw, bh, l)?.let { b.add(LayerOverlay(it, l, total, preview)) } }
    texts.forEach { b.add(AnimOverlay(textBitmap(bw, bh, it), it, preview)) }
    val list = b.build()
    if (list.isEmpty()) return null
    return OverlayEffect(list)
}

// ---------- زووم متحرك ----------
fun zoomEffect(f: Fx, total: Long, preview: Boolean): Effect = MatrixTransformation { us ->
    val ms = if (preview) PV.ms else us / 1000
    val t = if (total <= 0L) 0f else (ms.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    val sm = t * t * (3f - 2f * t)
    val s = when (f.zoom) {
        "in" -> 1f + f.zoomAmt * sm
        "out" -> 1f + f.zoomAmt * (1f - sm)
        else -> 1f + f.zoomAmt * 0.5f * (1f + sin((ms / 1000f) * 5.2f - 1.5708f))
    }
    val m = android.graphics.Matrix()
    m.postScale(s, s)
    m
}

// ---------- شيدرز GPU ----------
val VERT = """
attribute vec4 aFramePosition;
varying vec2 vTex;
void main() {
  gl_Position = aFramePosition;
  vTex = aFramePosition.xy * 0.5 + 0.5;
}
"""

val FX_FRAG = """
precision mediump float;
uniform sampler2D uTexSampler;
uniform float uSplit;
uniform float uGap;
uniform float uTileZoom;
uniform float uBlur;
uniform float uVig;
uniform float uGrain;
uniform float uBars;
uniform float uBorder;
uniform float uTime;
uniform float uAspect;
varying vec2 vTex;

vec4 samp(vec2 uv) {
  vec2 d = (uv - vec2(0.5)) * uBlur;
  vec4 sum = vec4(0.0);
  for (int i = 0; i < 8; i++) {
    float k = float(i) / 7.0;
    sum += texture2D(uTexSampler, clamp(uv - d * k, 0.0, 1.0));
  }
  return sum / 8.0;
}

float rnd(vec2 co) {
  return fract(sin(dot(co, vec2(12.9898, 78.233))) * 43758.5453);
}

void main() {
  vec2 uv = vTex;
  bool white = false;
  if (uBorder > 0.0) {
    vec2 q = (uv - vec2(0.5)) / (1.0 - 2.0 * uBorder) + vec2(0.5);
    if (q.x < 0.0 || q.x > 1.0 || q.y < 0.0 || q.y > 1.0) { white = true; }
    uv = clamp(q, 0.0, 1.0);
  }
  vec2 suv = uv;
  if (uSplit > 0.5) {
    float nx = 1.0;
    float ny = 1.0;
    if (uSplit < 1.5) { nx = 2.0; }
    else if (uSplit < 2.5) { ny = 2.0; }
    else if (uSplit < 3.5) { nx = 3.0; }
    else { nx = 2.0; ny = 2.0; }
    vec2 g = uv * vec2(nx, ny);
    vec2 cell = floor(g);
    vec2 f = fract(g);
    float gx = uGap * nx * 0.5;
    float gy = uGap * uAspect * ny * 0.5;
    if (f.x < gx || f.x > 1.0 - gx || f.y < gy || f.y > 1.0 - gy) { white = true; }
    float ta = uAspect * ny / nx;
    float rw = 1.0;
    float rh = 1.0;
    if (ta < uAspect) { rw = ta / uAspect; } else { rh = uAspect / ta; }
    vec2 off = (cell - (vec2(nx, ny) - 1.0) * 0.5) * 0.22;
    suv = clamp(vec2(0.5) + off + (f - vec2(0.5)) * vec2(rw, rh) / uTileZoom, 0.0, 1.0);
  }
  vec3 col = samp(suv).rgb;
  float dist = length(vTex - vec2(0.5)) * 1.4;
  col *= 1.0 - uVig * smoothstep(0.35, 1.0, dist);
  col += (rnd(vTex * 1000.0 + uTime) - 0.5) * uGrain;
  if (abs(vTex.y - 0.5) > 0.5 - uBars) { col = vec3(0.0); }
  if (white) { col = vec3(1.0); }
  gl_FragColor = vec4(col, 1.0);
}
"""

val SEG_FRAG = """
precision mediump float;
uniform sampler2D uTexSampler;
uniform sampler2D uMask;
uniform float uMode;
uniform vec3 uColor;
uniform float uWidth;
uniform float uAspect;
uniform float uGlow;
varying vec2 vTex;

float msk(vec2 uv) {
  return smoothstep(0.4, 0.6, texture2D(uMask, clamp(uv, 0.0, 1.0)).r);
}

void main() {
  vec4 c = texture2D(uTexSampler, vTex);
  float s = msk(vTex);
  float d = s;
  float hh = s;
  for (int i = 0; i < 12; i++) {
    float a = float(i) * 0.5235988;
    vec2 dir = vec2(cos(a) / uAspect, sin(a));
    d = max(d, msk(vTex + dir * uWidth * 0.5));
    d = max(d, msk(vTex + dir * uWidth));
    hh = max(hh, msk(vTex + dir * uWidth * 2.2));
  }
  float ring = clamp(d - s, 0.0, 1.0);
  float halo = clamp(hh - d, 0.0, 1.0) * uGlow * 0.55;
  vec3 col = c.rgb;
  if (uMode < 1.5) {
    col = mix(c.rgb, uColor, s);
  } else if (uMode < 2.5) {
    col = mix(c.rgb, uColor, halo);
    col = mix(col, uColor, ring);
  } else if (uMode < 3.5) {
    col = mix(c.rgb, vec3(1.0), s);
    col = mix(col, uColor, halo);
    col = mix(col, uColor, ring);
  } else {
    col = mix(uColor, c.rgb, s);
  }
  gl_FragColor = vec4(col, c.a);
}
"""

class FxProgram(private val f: Fx, private val preview: Boolean) : BaseGlShaderProgram(false, 1) {
    private val gl = GlProgram(VERT, FX_FRAG)
    private var w = 1
    private var h = 1

    init {
        gl.setBufferAttribute("aFramePosition", GlUtil.getNormalizedCoordinateBounds(), GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE)
    }

    override fun configure(inputWidth: Int, inputHeight: Int): Size {
        w = inputWidth
        h = inputHeight
        return Size(inputWidth, inputHeight)
    }

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        try {
            val ms = if (preview) PV.ms else presentationTimeUs / 1000
            val blur = if (f.blurPulse) f.blur * 0.5f * (1f + sin(ms / 1000f * 6f)) else f.blur
            gl.use()
            gl.setSamplerTexIdUniform("uTexSampler", inputTexId, 0)
            gl.setFloatUniform("uSplit", f.split.toFloat())
            gl.setFloatUniform("uGap", f.gap)
            gl.setFloatUniform("uTileZoom", f.tileZoom)
            gl.setFloatUniform("uBlur", blur)
            gl.setFloatUniform("uVig", f.vignette)
            gl.setFloatUniform("uGrain", f.grain)
            gl.setFloatUniform("uBars", f.bars)
            gl.setFloatUniform("uBorder", f.border)
            gl.setFloatUniform("uTime", (ms % 100000L) / 1000f)
            gl.setFloatUniform("uAspect", w.toFloat() / h.toFloat())
            gl.bindAttributesAndUniforms()
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        } catch (e: Exception) {
            throw VideoFrameProcessingException(e)
        }
    }

    override fun release() {
        super.release()
        try { gl.delete() } catch (_: Exception) {}
    }
}

class FxEffect(private val f: Fx, private val preview: Boolean) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram {
        try { return FxProgram(f, preview) } catch (e: Exception) { throw VideoFrameProcessingException(e) }
    }
}

// عزل الشخص بالذكاء الاصطناعي (ML Kit Selfie Segmentation) داخل معالج الفيديو
class SegProgram(private val f: Fx, private val preview: Boolean) : BaseGlShaderProgram(false, 1) {
    private val gl = GlProgram(VERT, SEG_FRAG)
    private val seg = Segmentation.getClient(
        SelfieSegmenterOptions.Builder().setDetectorMode(SelfieSegmenterOptions.STREAM_MODE).enableRawSizeMask().build()
    )
    private var w = 1
    private var h = 1
    private var fbo = 0
    private var maskTex = 0
    private var rb: ByteBuffer? = null
    private var full: Bitmap? = null
    private var small: Bitmap? = null
    private var maskBytes: ByteArray? = null
    private var lastUs = Long.MIN_VALUE

    init {
        gl.setBufferAttribute("aFramePosition", GlUtil.getNormalizedCoordinateBounds(), GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE)
    }

    override fun configure(inputWidth: Int, inputHeight: Int): Size {
        w = inputWidth
        h = inputHeight
        rb = null
        full = null
        small = null
        return Size(inputWidth, inputHeight)
    }

    private fun updateMask(texId: Int) {
        if (fbo == 0) { val a = IntArray(1); GLES20.glGenFramebuffers(1, a, 0); fbo = a[0] }
        val prev = IntArray(1)
        GLES20.glGetIntegerv(GLES20.GL_FRAMEBUFFER_BINDING, prev, 0)
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, fbo)
        GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER, GLES20.GL_COLOR_ATTACHMENT0, GLES20.GL_TEXTURE_2D, texId, 0)
        val bb = rb ?: ByteBuffer.allocateDirect(w * h * 4).also { rb = it }
        bb.rewind()
        GLES20.glReadPixels(0, 0, w, h, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, bb)
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, prev[0])
        bb.rewind()
        val fb = full ?: Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { full = it }
        fb.copyPixelsFromBuffer(bb)
        val k = 288f / minOf(w, h)
        val sw = (((w * k).toInt()) / 4 * 4).coerceAtLeast(16)
        val sh = (((h * k).toInt()) / 4 * 4).coerceAtLeast(16)
        val sm = small?.takeIf { it.width == sw && it.height == sh }
            ?: Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888).also { small = it }
        val m = android.graphics.Matrix()
        m.setScale(sw / w.toFloat(), -sh / h.toFloat())
        m.postTranslate(0f, sh.toFloat())
        Canvas(sm).drawBitmap(fb, m, Paint(Paint.FILTER_BITMAP_FLAG))
        val mask = Tasks.await(seg.process(InputImage.fromBitmap(sm, 0)))
        val mw = mask.width
        val mh = mask.height
        val bbm = mask.buffer
        bbm.rewind()
        val fbuf = bbm.asFloatBuffer()
        val bytes = maskBytes?.takeIf { it.size == mw * mh } ?: ByteArray(mw * mh).also { maskBytes = it }
        for (y in 0 until mh) {
            val row = (mh - 1 - y) * mw
            for (x in 0 until mw) {
                bytes[row + x] = (fbuf.get(y * mw + x) * 255f).toInt().coerceIn(0, 255).toByte()
            }
        }
        if (maskTex == 0) {
            val t = IntArray(1)
            GLES20.glGenTextures(1, t, 0)
            maskTex = t[0]
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, maskTex)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        }
        GLES20.glActiveTexture(GLES20.GL_TEXTURE1)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, maskTex)
        GLES20.glPixelStorei(GLES20.GL_UNPACK_ALIGNMENT, 1)
        GLES20.glTexImage2D(
            GLES20.GL_TEXTURE_2D, 0, GLES20.GL_LUMINANCE, mw, mh, 0,
            GLES20.GL_LUMINANCE, GLES20.GL_UNSIGNED_BYTE, ByteBuffer.wrap(bytes)
        )
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
    }

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        try {
            if (presentationTimeUs != lastUs) {
                try { updateMask(inputTexId) } catch (e: Exception) { }
                lastUs = presentationTimeUs
            }
            val ms = if (preview) PV.ms else presentationTimeUs / 1000
            val pulse = if (f.segGlow) 1f + 0.25f * sin(ms / 1000f * 5f) else 1f
            val col = f.segColor
            gl.use()
            gl.setSamplerTexIdUniform("uTexSampler", inputTexId, 0)
            gl.setSamplerTexIdUniform("uMask", maskTex, 1)
            gl.setFloatUniform("uMode", when (f.seg) { "sil" -> 1f; "outline" -> 2f; "both" -> 3f; else -> 4f })
            gl.setFloatsUniform(
                "uColor",
                floatArrayOf(
                    android.graphics.Color.red(col) / 255f, android.graphics.Color.green(col) / 255f,
                    android.graphics.Color.blue(col) / 255f
                )
            )
            gl.setFloatUniform("uWidth", f.segWidth * pulse)
            gl.setFloatUniform("uAspect", w.toFloat() / h.toFloat())
            gl.setFloatUniform("uGlow", if (f.segGlow) 1f else 0f)
            gl.bindAttributesAndUniforms()
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        } catch (e: Exception) {
            throw VideoFrameProcessingException(e)
        }
    }

    override fun release() {
        super.release()
        try { gl.delete() } catch (_: Exception) {}
        try { seg.close() } catch (_: Exception) {}
    }
}

class SegEffect(private val f: Fx, private val preview: Boolean) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram {
        try { return SegProgram(f, preview) } catch (e: Exception) { throw VideoFrameProcessingException(e) }
    }
}

// ترتيب التأثيرات على مستوى المشروع: عزل الشخص ← زووم ← (تقسيم/بلور/فينيت/حبيبات/شريط/إطار) ← الطبقات والنصوص
fun composeFx(ctx: Context, p: Project, w: Int, h: Int, preview: Boolean): List<Effect> {
    val total = totalMs(p)
    val f = p.fx
    val l = mutableListOf<Effect>()
    if (f.seg != "none" && (!preview || f.segPreview)) l.add(SegEffect(f, preview))
    if (f.zoom != "none") l.add(zoomEffect(f, total, preview))
    if (f.split > 0 || f.blur > 0f || f.vignette > 0f || f.grain > 0f || f.bars > 0f || f.border > 0f) l.add(FxEffect(f, preview))
    overlayEffect(ctx, p, w, h, total, preview)?.let { l.add(it) }
    return l
}

fun videoFx(adj: Adj, w: Int, h: Int, speed: Float?): List<Effect> {
    val l = mutableListOf<Effect>()
    if (speed != null && speed != 1f) l.add(SpeedChangeEffect(speed))
    l.add(Presentation.createForWidthAndHeight(w, h, Presentation.LAYOUT_SCALE_TO_FIT))
    l.addAll(colorEffects(adj))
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

// تحسين صورة واحدة وحفظها JPG (نفس الألوان والفلاتر + النصوص)
fun saveEnhancedImage(ctx: Context, p: Project): Uri? = try {
    val c = p.clips.first()
    var sample = 1
    while (maxOf(c.w, c.h) / sample > 4096) sample *= 2
    val opt = BitmapFactory.Options().apply { inSampleSize = sample }
    var src = ctx.contentResolver.openInputStream(Uri.parse(c.uri))!!.use { BitmapFactory.decodeStream(it, null, opt)!! }
    val ori = ctx.contentResolver.openInputStream(Uri.parse(c.uri))?.use {
        ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)
    } ?: 1
    val deg = when (ori) { 6 -> 90f; 3 -> 180f; 8 -> 270f; else -> 0f }
    if (deg != 0f) {
        val m = android.graphics.Matrix()
        m.postRotate(deg)
        src = Bitmap.createBitmap(src, 0, 0, src.width, src.height, m, true)
    }
    val out = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
    val cv = Canvas(out)
    val paint = Paint()
    paint.colorFilter = ColorMatrixColorFilter(adjMatrix(p.adj))
    cv.drawBitmap(src, 0f, 0f, paint)
    overlayBitmap(out.width, out.height, p.texts, p.wm)?.let { cv.drawBitmap(it, 0f, 0f, null) }
    val v = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, "WazzanEdit_${System.currentTimeMillis()}.jpg")
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/WazzanEdit")
    }
    val u = ctx.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v)!!
    ctx.contentResolver.openOutputStream(u)!!.use { out.compress(Bitmap.CompressFormat.JPEG, 95, it) }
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
        b.setEffects(Effects(ap, videoFx(p.adj, w, h, if (c.img) null else c.speed))).build()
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
    var createMode by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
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
    val tplPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        val t = pendingTpl
        if (uris.isNotEmpty() && t != null) scope.launch {
            val cl = uris.mapNotNull { persist(ctx, it); readClip(ctx, it) }
            if (cl.isEmpty()) toast(ctx, "مقدرتش أقرا الملفات")
            else {
                project = applyTemplate(t, cl, prefs(ctx).getString("wm", "") ?: "")
                createMode = false
                startTab = "text"
                screen = "editor"
            }
        }
    }
    fun newProject(tab: String, create: Boolean = false) { pendingTab = tab; createMode = create; picker.launch(arrayOf("video/*", "image/*")) }
    fun useTemplate(t: Template) {
        pendingTpl = t
        toast(ctx, "اختار ${t.slots.size} فيديو/صورة بالترتيب")
        tplPicker.launch(arrayOf("video/*", "image/*"))
    }

    when (screen) {
        "editor" -> project?.let { p ->
            Editor(p, startTab, createMode) { saved -> saveProject(ctx, saved); project = null; screen = "home" }
        }
        else -> Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (screen) {
                    "templates" -> TemplatesScreen(::useTemplate) { newProject("tpl", true) }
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
fun TplCard(t: Template, onUse: (Template) -> Unit, onDelete: (() -> Unit)?) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cCard).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(cGrad), contentAlignment = Alignment.Center) {
            Text(t.emoji, fontSize = 24.sp)
        }
        Column(Modifier.weight(1f)) {
            Text(t.name, fontWeight = FontWeight.Bold)
            Text(t.desc, fontSize = 12.sp, color = Color.Gray)
            Text("${t.slots.size} مقطع • ${fmt(t.slots.sumOf { it.d })}", fontSize = 11.sp, color = cPink)
        }
        GradButton("استخدم") { onUse(t) }
        if (onDelete != null) TextButton(onClick = onDelete) { Text("🗑") }
    }
}

@Composable
fun TemplatesScreen(onUse: (Template) -> Unit, onCreate: () -> Unit) {
    val ctx = LocalContext.current
    var mine by remember { mutableStateOf(loadTemplates(ctx)) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("القوالب", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        GradButton("➕ إنشاء قالب", Modifier.fillMaxWidth()) { onCreate() }
        Text(
            "إنشاء قالب: اختار فيديوهات أو صور نموذجية، عدّل عليهم (قص، سرعة، فلاتر، نصوص متحركة، موسيقى)، وبعدين من تبويب 🧩 قالب اكتب الاسم واحفظ.",
            fontSize = 12.sp, color = Color.Gray
        )
        if (mine.isNotEmpty()) {
            Text("قوالبي", fontWeight = FontWeight.Bold)
            mine.forEach { t ->
                TplCard(t, onUse) {
                    File(tplDir(ctx), "${t.id}.json").delete()
                    mine = loadTemplates(ctx)
                }
            }
        }
        Text("قوالب جاهزة", fontWeight = FontWeight.Bold)
        builtinTemplates.forEach { TplCard(it, onUse, null) }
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
    fun globalMs(): Long {
        val q = pNow
        var gp = exo.currentPosition
        for (i in 0 until exo.currentMediaItemIndex.coerceAtMost(q.clips.size)) gp += q.clips[i].end - q.clips[i].start
        return gp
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
        while (true) { PV.ms = globalMs(); delay(33) }
    }

    var selLayer by remember { mutableIntStateOf(-1) }
    fun setFx(f: (Fx) -> Fx) { p = p.copy(fx = f(p.fx)) }
    fun addLayer(l: Layer) { p = p.copy(layers = p.layers + l); selLayer = p.layers.lastIndex }
    fun upd(i: Int, f: (Clip) -> Clip) { p = p.copy(clips = p.clips.mapIndexed { k, c -> if (k == i) f(c) else c }) }

    // المعاينة
    val clipKey = p.clips.map { "${it.uri}|${it.start}|${it.end}|${it.img}" }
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
    LaunchedEffect(p.adj, p.texts, p.wm, p.fx, p.layers, p.clips.firstOrNull()?.uri) {
        delay(60)
        try {
            val (w, h) = outSize(p, 540)
            exo.setVideoEffects(videoFx(p.adj, w, h, null) + composeFx(ctx, p, w, h, true))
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
    val pickLayerImg = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u ->
        if (u != null) { persist(ctx, u); addLayer(Layer(UUID.randomUUID().toString(), "img", u.toString())) }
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
                        (if (c.img) "🖼 " else "") + fmt(((c.end - c.start) / c.speed).toLong()) + if (c.speed != 1f) " x${c.speed}" else "",
                        Modifier.align(Alignment.BottomStart).background(Color(0x99000000)).padding(horizontal = 4.dp),
                        fontSize = 10.sp
                    )
                }
            }
            item {
                Box(
                    Modifier.size(width = 56.dp, height = 66.dp).clip(RoundedCornerShape(10.dp)).background(cCard2)
                        .clickable { addVideo.launch(arrayOf("video/*", "image/*")) },
                    contentAlignment = Alignment.Center
                ) { Text("＋", fontSize = 24.sp) }
            }
        }
        // لوحة الأداة
        Column(
            Modifier.fillMaxWidth().height(220.dp).background(cCard).verticalScroll(rememberScrollState()).padding(12.dp),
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
                            valueRange = 1000f..15000f,
                            colors = SliderDefaults.colors(thumbColor = cPink, activeTrackColor = cPur)
                        )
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
                            Text("يظبط الإضاءة والتباين والألوان للفيديو أو الصورة الباهتة", fontSize = 12.sp, color = Color.Gray)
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
                    Text("لو المشروع فيه صور، صوت الفيديوهات الأصلي بيتشال في التصدير وتفضل الموسيقى والتعليق.", fontSize = 12.sp, color = Color.Gray)
                }
                "layers" -> {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip("🖼 صورة", false) { pickLayerImg.launch(arrayOf("image/*")) }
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
                "tpl" -> {
                    Text("🧩 إنشاء قالب", fontWeight = FontWeight.Bold)
                    OutlinedTextField(tplName, { tplName = it }, Modifier.fillMaxWidth(), label = { Text("اسم القالب") })
                    Text(
                        "القالب بيحفظ: عدد المقاطع ومدة كل مقطع وسرعته، الفلتر والألوان، النصوص بحركتها وتوقيتها، والموسيقى. أي حد يستخدمه يختار فيديوهاته وصوره بس.",
                        fontSize = 12.sp, color = Color.Gray
                    )
                    GradButton("💾 حفظ كقالب") {
                        if (tplName.isBlank()) toast(ctx, "اكتب اسم القالب الأول")
                        else { saveTemplate(ctx, buildTemplate(p, tplName.trim())); toast(ctx, "اتحفظ في صفحة القوالب ✅") }
                    }
                }
            }
        }
        // شريط الأدوات
        Row(Modifier.fillMaxWidth().background(cBg).ho
