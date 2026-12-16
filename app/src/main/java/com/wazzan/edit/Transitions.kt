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

// ===================== انتقالات عند لحظة القطع =====================
fun transCode(t: String): Int = when (t) {
    "fade" -> 1; "flash" -> 2; "zoom" -> 3; "whip" -> 4; "shake" -> 5; "glitch" -> 6; else -> 0
}

// أوقات القطع (بالمللي ثانية على التايم لاين) + نوع كل انتقال + مدته
fun transitionData(p: Project): Triple<LongArray, IntArray, LongArray> {
    val b = ArrayList<Long>()
    val t = ArrayList<Int>()
    val d = ArrayList<Long>()
    var cum = 0L
    p.clips.forEachIndexed { i, c ->
        if (i > 0) {
            val code = transCode(c.trans)
            if (code > 0) { b.add(cum); t.add(code); d.add(c.transMs) }
        }
        cum += ((c.end - c.start) / c.speed).toLong()
    }
    return Triple(b.toLongArray(), t.toIntArray(), d.toLongArray())
}

val TR_FRAG = """
precision mediump float;
uniform sampler2D uTexSampler;
uniform float uType;
uniform float uP;
uniform float uTime;
uniform float uAspect;
varying vec2 vTex;

float rnd(float x) {
  return fract(sin(x * 91.3458) * 47453.5453);
}

void main() {
  float k = 1.0 - abs(uP);
  vec2 uv = vTex;
  vec3 col;
  if (uType < 0.5) {
    col = texture2D(uTexSampler, uv).rgb;
  } else if (uType < 1.5) {
    col = texture2D(uTexSampler, uv).rgb * (1.0 - k);
  } else if (uType < 2.5) {
    col = mix(texture2D(uTexSampler, uv).rgb, vec3(1.0), k * k);
  } else if (uType < 3.5) {
    vec2 c = vec2(0.5);
    vec3 sum = vec3(0.0);
    for (int i = 0; i < 10; i++) {
      float t = float(i) / 9.0;
      vec2 q = c + (uv - c) * (1.0 - 0.35 * k * t);
      sum += texture2D(uTexSampler, clamp(q, 0.0, 1.0)).rgb;
    }
    col = sum / 10.0;
  } else if (uType < 4.5) {
    float dir = uP < 0.0 ? 1.0 : -1.0;
    vec3 sum = vec3(0.0);
    for (int i = 0; i < 10; i++) {
      float t = float(i) / 9.0;
      vec2 q = uv + vec2(dir * 0.25 * k * t, 0.0);
      sum += texture2D(uTexSampler, clamp(q, 0.0, 1.0)).rgb;
    }
    col = sum / 10.0;
  } else if (uType < 5.5) {
    vec2 o = vec2(rnd(uTime) - 0.5, rnd(uTime + 7.0) - 0.5) * 0.06 * k;
    o.x = o.x / (uAspect * 1.7778);
    col = texture2D(uTexSampler, clamp(uv + o, 0.0, 1.0)).rgb;
  } else {
    float slice = floor(uv.y * 12.0);
    float shift = (rnd(slice + floor(uTime * 20.0)) - 0.5) * 0.12 * k;
    float r = texture2D(uTexSampler, clamp(uv + vec2(shift + 0.01 * k, 0.0), 0.0, 1.0)).r;
    float g = texture2D(uTexSampler, clamp(uv + vec2(shift, 0.0), 0.0, 1.0)).g;
    float b = texture2D(uTexSampler, clamp(uv + vec2(shift - 0.01 * k, 0.0), 0.0, 1.0)).b;
    col = vec3(r, g, b);
  }
  gl_FragColor = vec4(col, 1.0);
}
"""

class TransProgram(
    private val bt: LongArray, private val ty: IntArray, private val du: LongArray, private val preview: Boolean
) : BaseGlShaderProgram(false, 1) {
    private val gl = GlProgram(VERT, TR_FRAG)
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
            var type = 0f
            var pr = 1f
            for (k in bt.indices) {
                val half = du[k] / 2f
                val dt = (ms - bt[k]).toFloat()
                if (abs(dt) < half) { type = ty[k].toFloat(); pr = dt / half; break }
            }
            gl.use()
            gl.setSamplerTexIdUniform("uTexSampler", inputTexId, 0)
            gl.setFloatUniform("uType", type)
            gl.setFloatUniform("uP", pr)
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

class TransEffect(
    private val bt: LongArray, private val ty: IntArray, private val du: LongArray, private val preview: Boolean
) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram {
        try { return TransProgram(bt, ty, du, preview) } catch (e: Exception) { throw VideoFrameProcessingException(e) }
    }
}
