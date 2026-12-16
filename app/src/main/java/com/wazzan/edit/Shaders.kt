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
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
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
import kotlin.math.ln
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
    val tr = transitionData(p)
    if (tr.first.isNotEmpty()) l.add(TransEffect(tr.first, tr.second, tr.third, preview))
    overlayEffect(ctx, p, w, h, total, preview)?.let { l.add(it) }
    return l
}

// ---------- محرك تحسين الجودة (تحليل تلقائي + شيدر GPU) ----------
fun enhKey(c: Clip) = "${c.uri}|${c.start}|${c.end}"

fun histOf(b: Bitmap, hist: IntArray): Int {
    val w = b.width
    val h = b.height
    val px = IntArray(w * h)
    b.getPixels(px, 0, w, 0, 0, w, h)
    for (c in px) {
        val r = (c shr 16) and 255
        val g = (c shr 8) and 255
        val bl = c and 255
        hist[(r * 299 + g * 587 + bl * 114) / 1000]++
    }
    return px.size
}

// [نقطة السواد، نقطة البياض، جاما] من هيستوجرام الإضاءة
fun levelsFromHist(hist: IntArray, total: Int): FloatArray {
    var acc = 0
    var lo = 0
    var hi = 255
    var gotLo = false
    val l1 = (total * 0.01f).toInt()
    val h1 = (total * 0.99f).toInt()
    for (i in 0..255) {
        acc += hist[i]
        if (!gotLo && acc >= l1) { lo = i; gotLo = true }
        if (acc >= h1) { hi = i; break }
    }
    val black = (lo / 255f).coerceIn(0f, 0.18f)
    val white = (hi / 255f).coerceIn(0.82f, 1f)
    var sum = 0.0
    var n = 0
    for (i in 0..255) {
        val v = ((i / 255f - black) / (white - black)).coerceIn(0f, 1f)
        sum += v * hist[i]
        n += hist[i]
    }
    val mean = (sum / n.coerceAtLeast(1)).toFloat().coerceIn(0.05f, 0.95f)
    val gamma = (ln(0.46f) / ln(mean)).coerceIn(0.65f, 1.5f)
    return floatArrayOf(black, white, gamma)
}

fun analyzeClip(ctx: Context, c: Clip): FloatArray {
    val hist = IntArray(256)
    var total = 0
    try {
        if (c.img) {
            val opt = BitmapFactory.Options().apply { inSampleSize = (maxOf(c.w, c.h) / 400).coerceAtLeast(1) }
            val b = ctx.contentResolver.openInputStream(Uri.parse(c.uri))?.use { BitmapFactory.decodeStream(it, null, opt) }
            if (b != null) total += histOf(b, hist)
        } else {
            val r = MediaMetadataRetriever()
            r.setDataSource(ctx, Uri.parse(c.uri))
            for (f in listOf(0.2f, 0.5f, 0.8f)) {
                val t = (c.start + ((c.end - c.start) * f).toLong()) * 1000
                val fr = r.getFrameAtTime(t, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                if (fr != null) {
                    val s = Bitmap.createScaledBitmap(fr, 160, (160f * fr.height / fr.width).toInt().coerceAtLeast(1), true)
                    total += histOf(s, hist)
                }
            }
            r.release()
        }
    } catch (e: Exception) { }
    return if (total > 0) levelsFromHist(hist, total) else floatArrayOf(0f, 1f, 1f)
}

val ENH_FRAG = """
precision mediump float;
uniform sampler2D uTexSampler;
uniform vec2 uTexel;
uniform float uBlack;
uniform float uWhite;
uniform float uGamma;
uniform float uAmt;
uniform float uSharp;
uniform float uDen;
uniform float uVib;
varying vec2 vTex;

vec3 lv(vec3 c) {
  c = (c - vec3(uBlack)) / max(uWhite - uBlack, 0.05);
  c = clamp(c, 0.0, 1.0);
  return pow(c, vec3(uGamma));
}

void main() {
  vec3 c = texture2D(uTexSampler, vTex).rgb;
  vec3 b = c * 4.0;
  b += texture2D(uTexSampler, vTex + vec2(uTexel.x, 0.0)).rgb * 2.0;
  b += texture2D(uTexSampler, vTex - vec2(uTexel.x, 0.0)).rgb * 2.0;
  b += texture2D(uTexSampler, vTex + vec2(0.0, uTexel.y)).rgb * 2.0;
  b += texture2D(uTexSampler, vTex - vec2(0.0, uTexel.y)).rgb * 2.0;
  b += texture2D(uTexSampler, vTex + uTexel).rgb;
  b += texture2D(uTexSampler, vTex - uTexel).rgb;
  b += texture2D(uTexSampler, vTex + vec2(uTexel.x, -uTexel.y)).rgb;
  b += texture2D(uTexSampler, vTex + vec2(-uTexel.x, uTexel.y)).rgb;
  b = b / 16.0;
  float diff = length(c - b);
  float flatness = 1.0 - smoothstep(0.02, 0.10, diff);
  vec3 base = mix(c, b, flatness * uDen * uAmt);
  vec3 detail = c - b;
  vec3 sharp = base + detail * uSharp * uAmt;
  vec3 outc = mix(sharp, lv(sharp), uAmt);
  float l = dot(outc, vec3(0.299, 0.587, 0.114));
  float mx = max(outc.r, max(outc.g, outc.b));
  float mn = min(outc.r, min(outc.g, outc.b));
  float sat = mx - mn;
  outc = mix(vec3(l), outc, 1.0 + uVib * uAmt * (1.0 - sat));
  gl_FragColor = vec4(clamp(outc, 0.0, 1.0), 1.0);
}
"""

class EnhProgram(private val lv: FloatArray, private val amt: Float) : BaseGlShaderProgram(false, 1) {
    private val gl = GlProgram(VERT, ENH_FRAG)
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
            gl.use()
            gl.setSamplerTexIdUniform("uTexSampler", inputTexId, 0)
            gl.setFloatsUniform("uTexel", floatArrayOf(1f / w, 1f / h))
            gl.setFloatUniform("uBlack", lv[0])
            gl.setFloatUniform("uWhite", lv[1])
            gl.setFloatUniform("uGamma", lv[2])
            gl.setFloatUniform("uAmt", amt)
            gl.setFloatUniform("uSharp", 0.6f)
            gl.setFloatUniform("uDen", 0.5f)
            gl.setFloatUniform("uVib", 0.35f)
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

class EnhEffect(private val lv: FloatArray, private val amt: Float) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram {
        try { return EnhProgram(lv, amt) } catch (e: Exception) { throw VideoFrameProcessingException(e) }
    }
}

fun sstep(a: Float, b: Float, x: Float): Float {
    val t = ((x - a) / (b - a)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

// نفس التحسين للصور (JPG): مستويات تلقائية + شارب + تقليل تشويش + حيوية
fun enhanceBitmapCpu(ctx: Context, src: Bitmap, amt: Float): Bitmap {
    val w = src.width
    val h = src.height
    val hist = IntArray(256)
    val small = Bitmap.createScaledBitmap(src, minOf(200, w), (200f * h / w).toInt().coerceAtLeast(1), true)
    val lv = levelsFromHist(hist, histOf(small, hist))
    var blurred: Bitmap? = null
    try {
        val rs = RenderScript.create(ctx)
        val inA = Allocation.createFromBitmap(rs, src)
        val outB = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val outA = Allocation.createFromBitmap(rs, outB)
        val blur = ScriptIntrinsicBlur.create(rs, Element.U8_4(rs))
        blur.setRadius(2f)
        blur.setInput(inA)
        blur.forEach(outA)
        outA.copyTo(outB)
        rs.destroy()
        blurred = outB
    } catch (e: Throwable) { blurred = null }
    val px = IntArray(w * h)
    src.getPixels(px, 0, w, 0, 0, w, h)
    val bp: IntArray? = blurred?.let { bm -> IntArray(w * h).also { bm.getPixels(it, 0, w, 0, 0, w, h) } }
    val out = IntArray(w * h)
    val range = (lv[1] - lv[0]).coerceAtLeast(0.05f)
    for (i in px.indices) {
        val c = px[i]
        var r = ((c shr 16) and 255) / 255f
        var g = ((c shr 8) and 255) / 255f
        var b = (c and 255) / 255f
        if (bp != null) {
            val bc = bp[i]
            val br = ((bc shr 16) and 255) / 255f
            val bg = ((bc shr 8) and 255) / 255f
            val bb = (bc and 255) / 255f
            val diff = maxOf(abs(r - br), maxOf(abs(g - bg), abs(b - bb)))
            val dn = (1f - sstep(0.02f, 0.10f, diff)) * 0.5f * amt
            val sh = 0.6f * amt
            val r0 = r; val g0 = g; val b0 = b
            r = r0 + (br - r0) * dn + (r0 - br) * sh
            g = g0 + (bg - g0) * dn + (g0 - bg) * sh
            b = b0 + (bb - b0) * dn + (b0 - bb) * sh
        }
        val lr = Math.pow(((r - lv[0]) / range).coerceIn(0f, 1f).toDouble(), lv[2].toDouble()).toFloat()
        val lg = Math.pow(((g - lv[0]) / range).coerceIn(0f, 1f).toDouble(), lv[2].toDouble()).toFloat()
        val lb = Math.pow(((b - lv[0]) / range).coerceIn(0f, 1f).toDouble(), lv[2].toDouble()).toFloat()
        r = (r.coerceIn(0f, 1f) * (1f - amt) + lr * amt)
        g = (g.coerceIn(0f, 1f) * (1f - amt) + lg * amt)
        b = (b.coerceIn(0f, 1f) * (1f - amt) + lb * amt)
        val l = 0.299f * r + 0.587f * g + 0.114f * b
        val sat = maxOf(r, maxOf(g, b)) - minOf(r, minOf(g, b))
        val k = 1f + 0.35f * amt * (1f - sat)
        r = (l + (r - l) * k).coerceIn(0f, 1f)
        g = (l + (g - l) * k).coerceIn(0f, 1f)
        b = (l + (b - l) * k).coerceIn(0f, 1f)
        out[i] = (255 shl 24) or ((r * 255f + 0.5f).toInt() shl 16) or ((g * 255f + 0.5f).toInt() shl 8) or (b * 255f + 0.5f).toInt()
    }
    val res = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    res.setPixels(out, 0, w, 0, 0, w, h)
    return res
}

fun videoFx(adj: Adj, w: Int, h: Int, speed: Float?, lv: FloatArray? = null): List<Effect> {
    val l = mutableListOf<Effect>()
    if (speed != null && speed != 1f) l.add(SpeedChangeEffect(speed))
    l.add(Presentation.createForWidthAndHeight(w, h, Presentation.LAYOUT_SCALE_TO_FIT))
    if (adj.enhance) l.add(EnhEffect(lv ?: floatArrayOf(0f, 1f, 1f), adj.enhAmt))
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
    if (p.adj.enhance) src = enhanceBitmapCpu(ctx, src, p.adj.enhAmt)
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

