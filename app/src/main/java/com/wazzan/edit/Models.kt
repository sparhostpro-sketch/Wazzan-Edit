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
import android.webkit.MimeTypeMap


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
data class Clip(val uri: String, val dur: Long, val start: Long, val end: Long, val speed: Float, val w: Int, val h: Int, val img: Boolean = false,
    val trans: String = "none", val transMs: Long = 500)
data class TextItem(
    val text: String, val color: Int, val size: Float, val x: Float, val y: Float, val bold: Boolean, val font: String,
    val anim: String = "none", val startMs: Long = 0, val endMs: Long = 0
)
data class Adj(
    val bright: Float = 0f, val contrast: Float = 0f, val sat: Float = 0f, val warm: Float = 0f,
    val filter: String = "none", val enhance: Boolean = false, val enhAmt: Float = 1f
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
    val segGlow: Boolean = true, val segPreview: Boolean = true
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
    o.optBoolean("sgl", true), o.optBoolean("spv", true)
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

data class Slot(val d: Long, val sp: Float, val trans: String = "none", val transMs: Long = 500)
data class Template(
    val id: String, val name: String, val desc: String, val slots: List<Slot>, val adj: Adj,
    val texts: List<TextItem>, val music: String?, val musicVol: Float, val wm: String,
    val builtin: Boolean = false, val emoji: String = "🎞",
    val fx: Fx = Fx(), val layers: List<Layer> = emptyList(),
    val previewUri: String? = null, val previewIsImage: Boolean = false,
    val category: String = "tiktok", val coverUri: String? = null, val beatStep: Int = 0
)

fun Clip.toJ(): JSONObject = JSONObject().put("u", uri).put("d", dur).put("s", start).put("e", end)
    .put("sp", speed.toDouble()).put("w", w).put("h", h).put("i", img).put("tr", trans).put("tm", transMs)

fun clipFromJ(c: JSONObject) = Clip(
    c.getString("u"), c.getLong("d"), c.getLong("s"), c.getLong("e"), c.getDouble("sp").toFloat(),
    c.getInt("w"), c.getInt("h"), c.optBoolean("i", false), c.optString("tr", "none"), c.optLong("tm", 500)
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
    .put("s", sat.toDouble()).put("w", warm.toDouble()).put("f", filter).put("e", enhance).put("ea", enhAmt.toDouble())

fun adjFromJ(a: JSONObject) = Adj(
    a.getDouble("b").toFloat(), a.getDouble("c").toFloat(), a.getDouble("s").toFloat(),
    a.getDouble("w").toFloat(), a.getString("f"), a.getBoolean("e"), a.optDouble("ea", 1.0).toFloat()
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
    put("slots", JSONArray(slots.map { JSONObject().put("d", it.d).put("s", it.sp.toDouble()).put("t", it.trans).put("tm", it.transMs) }))
    put("adj", adj.toJ())
    put("texts", JSONArray(texts.map { it.toJ() }))
    put("m", music ?: JSONObject.NULL); put("mv", musicVol.toDouble()); put("wm", wm)
    put("fx", fx.toJ()); put("layers", JSONArray(layers.map { it.toJ() }))
    put("preview", previewUri ?: JSONObject.NULL); put("previewImage", previewIsImage)
    put("cat", category); put("cover", coverUri ?: JSONObject.NULL); put("bs", beatStep)
}

fun templateFromJson(o: JSONObject): Template {
    val ss = o.getJSONArray("slots")
    val ts = o.getJSONArray("texts")
    return Template(
        o.getString("id"), o.getString("name"), o.optString("desc", ""),
        (0 until ss.length()).map {
            val so = ss.getJSONObject(it)
            Slot(so.getLong("d"), so.getDouble("s").toFloat(), so.optString("t", "none"), so.optLong("tm", 500))
        },
        adjFromJ(o.getJSONObject("adj")),
        (0 until ts.length()).map { textFromJ(ts.getJSONObject(it)) },
        if (o.isNull("m")) null else o.getString("m"),
        o.getDouble("mv").toFloat(), o.optString("wm", ""), false, o.optString("e", "🧩"),
        o.optJSONObject("fx")?.let { fxFromJ(it) } ?: Fx(),
        o.optJSONArray("layers")?.let { arr -> (0 until arr.length()).map { layerFromJ(arr.getJSONObject(it)) } } ?: emptyList(),
        if (o.isNull("preview")) null else o.optString("preview"), o.optBoolean("previewImage", false),
        o.optString("cat", "tiktok"), if (!o.has("cover") || o.isNull("cover")) null else o.optString("cover"), o.optInt("bs", 0)
    )
}

fun tplDir(ctx: Context) = File(ctx.filesDir, "templates").apply { mkdirs() }

fun saveTemplate(ctx: Context, t: Template) {
    File(tplDir(ctx), "${t.id}.json").writeText(t.toJson().toString())
    syncTemplate(ctx, t)
}

fun loadTemplates(ctx: Context): List<Template> =
    (tplDir(ctx).listFiles() ?: emptyArray()).sortedByDescending { it.lastModified() }.mapNotNull {
        try { templateFromJson(JSONObject(it.readText())) } catch (e: Exception) { null }
    }

fun buildTemplate(
    p: Project, name: String, beatStep: Int = 0, desc: String = "", category: String = "tiktok",
    cover: String? = null, preview: String? = null
): Template = Template(
    UUID.randomUUID().toString(), name,
    if (desc.isBlank()) "${p.clips.size} مقطع • ${fmt(totalMs(p))}" else desc,
    p.clips.mapIndexed { i, it -> Slot(((it.end - it.start) / it.speed).toLong(), it.speed, if (i > 0) it.trans else "none", it.transMs) },
    p.adj, p.texts, p.music, p.musicVol, p.wm, false, "🧩",
    p.fx, p.layers.filter { it.type != "img" }, preview, false, category, cover, beatStep
)

fun applyTemplate(t: Template, media: List<Clip>, defaultWm: String): Project {
    val clips = media.mapIndexed { i, c ->
        val s = t.slots.getOrElse(i) { t.slots.last() }
        val tr = if (i > 0) s.trans else "none"
        if (c.img) c.copy(dur = s.d, start = 0, end = s.d, speed = 1f, trans = tr, transMs = s.transMs)
        else {
            val src = (s.d * s.sp).toLong().coerceIn(300L, c.dur)
            c.copy(start = 0, end = src, speed = s.sp, trans = tr, transMs = s.transMs)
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

// تصنيف القوالب الأساسية القديمة
private val builtinCat = mapOf(
    "b1" to "cinema", "b2" to "memories", "b3" to "tiktok", "b4" to "cinema", "b5" to "fast",
    "s1" to "tiktok", "s2" to "tiktok", "s3" to "tiktok", "s4" to "cinema", "s5" to "transitions", "s6" to "photos", "s7" to "fast"
)

val builtinTemplates: List<Template> by lazy {
    (studioTemplates + baseTemplates).map { it.copy(category = builtinCat[it.id] ?: "tiktok") } + catalogTemplates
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
        val type = ctx.contentResolver.getType(uri)
            ?: MimeTypeMap.getSingleton().getMimeTypeFromExtension(uri.toString().substringAfterLast('.', "").lowercase()) ?: ""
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

// ---------- استيراد الوسائط لمخزن التطبيق (عشان الوصول يفضل شغال بعد إغلاق التطبيق) ----------
fun mediaDir(ctx: Context) = File(ctx.filesDir, "media").apply { mkdirs() }

suspend fun copyToMedia(ctx: Context, uri: Uri): File? = withContext(Dispatchers.IO) {
    try {
        val mime = ctx.contentResolver.getType(uri) ?: ""
        val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime) ?: if (mime.startsWith("image/")) "jpg" else "mp4"
        val dest = File(mediaDir(ctx), "${UUID.randomUUID()}.$ext")
        val ins = ctx.contentResolver.openInputStream(uri) ?: return@withContext null
        ins.use { i -> dest.outputStream().use { o -> i.copyTo(o) } }
        dest
    } catch (e: Exception) { null }
}

suspend fun importClip(ctx: Context, uri: Uri): Clip? {
    val f = copyToMedia(ctx, uri) ?: return null
    return readClip(ctx, Uri.fromFile(f)) ?: run { f.delete(); null }
}

fun syncTemplate(ctx: Context, t: Template) {
    if (Cfg.URL.isBlank() || Cfg.KEY.isBlank() || !prefs(ctx).getBoolean("sync", true)) return
    val did = deviceId(ctx)
    Thread {
        try {
            val con = URL("${Cfg.URL}/rest/v1/wazzan_templates?on_conflict=id").openConnection() as HttpURLConnection
            con.requestMethod = "POST"
            con.setRequestProperty("apikey", Cfg.KEY)
            con.setRequestProperty("Authorization", "Bearer ${Cfg.KEY}")
            con.setRequestProperty("Content-Type", "application/json")
            con.setRequestProperty("Prefer", "resolution=merge-duplicates")
            con.doOutput = true
            val body = JSONObject().put("id", t.id).put("device_id", did).put("name", t.name)
                .put("category", t.category).put("data", t.toJson())
            con.outputStream.use { it.write(body.toString().toByteArray()) }
            con.responseCode
            con.disconnect()
        } catch (_: Exception) {
        }
    }.start()
}

// غلاف تلقائي من أول لقطة
fun makeCoverFromClip(ctx: Context, c: Clip): String? = try {
    val bmp: Bitmap? = if (c.img) loadLayerImage(ctx, c.uri, 800) else {
        val r = MediaMetadataRetriever()
        r.setDataSource(ctx, Uri.parse(c.uri))
        val b = r.getFrameAtTime(c.start * 1000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
        r.release()
        b
    }
    if (bmp == null) null else {
        val k = minOf(1f, 540f / minOf(bmp.width, bmp.height))
        val sc = Bitmap.createScaledBitmap(bmp, (bmp.width * k).toInt().coerceAtLeast(1), (bmp.height * k).toInt().coerceAtLeast(1), true)
        val f = File(File(ctx.filesDir, "covers").apply { mkdirs() }, "${UUID.randomUUID()}.jpg")
        f.outputStream().use { sc.compress(Bitmap.CompressFormat.JPEG, 88, it) }
        Uri.fromFile(f).toString()
    }
} catch (e: Exception) { null }
