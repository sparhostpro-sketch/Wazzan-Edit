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

