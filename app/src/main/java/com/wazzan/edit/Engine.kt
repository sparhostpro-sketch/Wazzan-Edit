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
