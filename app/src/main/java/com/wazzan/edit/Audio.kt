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

// ===================== الصوت: فك الترميز، الإيقاع، الترجمة التلقائية =====================

// يفك صوت ملف (من startMs لحد endMs) ويبعت العينات PCM16 للـ sink
fun decodeAudio(ctx: Context, uri: Uri, startMs: Long, endMs: Long, sink: (ShortArray, Int, Int) -> Unit) {
    val ex = MediaExtractor()
    ex.setDataSource(ctx, uri, null)
    var track = -1
    for (i in 0 until ex.trackCount) {
        val m = ex.getTrackFormat(i).getString(MediaFormat.KEY_MIME) ?: ""
        if (m.startsWith("audio/")) { track = i; break }
    }
    if (track < 0) { ex.release(); return }
    ex.selectTrack(track)
    val fmt = ex.getTrackFormat(track)
    val mime = fmt.getString(MediaFormat.KEY_MIME) ?: return
    val codec = MediaCodec.createDecoderByType(mime)
    codec.configure(fmt, null, null, 0)
    codec.start()
    if (startMs > 0) ex.seekTo(startMs * 1000, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
    val info = MediaCodec.BufferInfo()
    var rate = fmt.getInteger(MediaFormat.KEY_SAMPLE_RATE)
    var ch = fmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
    var inDone = false
    var outDone = false
    while (!outDone) {
        if (!inDone) {
            val ii = codec.dequeueInputBuffer(10000)
            if (ii >= 0) {
                val buf = codec.getInputBuffer(ii)!!
                val n = ex.readSampleData(buf, 0)
                val t = ex.sampleTime
                if (n < 0 || (endMs > 0 && t > endMs * 1000)) {
                    codec.queueInputBuffer(ii, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                    inDone = true
                } else {
                    codec.queueInputBuffer(ii, 0, n, t, 0)
                    ex.advance()
                }
            }
        }
        val oi = codec.dequeueOutputBuffer(info, 10000)
        if (oi >= 0) {
            val ob = codec.getOutputBuffer(oi)!!
            if (info.size > 0) {
                ob.position(info.offset)
                ob.limit(info.offset + info.size)
                val sb = ob.order(ByteOrder.nativeOrder()).asShortBuffer()
                val arr = ShortArray(sb.remaining())
                sb.get(arr)
                sink(arr, rate, ch)
            }
            codec.releaseOutputBuffer(oi, false)
            if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) outDone = true
        } else if (oi == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
            val nf = codec.outputFormat
            rate = nf.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            ch = nf.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
        }
    }
    codec.stop()
    codec.release()
    ex.release()
}

// ضربات الإيقاع (بالمللي ثانية) من ملف موسيقى
fun detectBeats(ctx: Context, uri: String, maxMs: Long): List<Long> {
    val hop = ArrayList<Float>()
    var acc = 0.0
    var cnt = 0
    var hopSize = -1
    decodeAudio(ctx, Uri.parse(uri), 0, maxMs) { arr, rate, ch ->
        if (hopSize < 0) hopSize = rate / 50
        var i = 0
        while (i + ch <= arr.size) {
            var s = 0f
            for (k in 0 until ch) s += arr[i + k] / 32768f
            val m = s / ch
            acc += (m * m).toDouble()
            cnt++
            if (cnt >= hopSize) {
                hop.add(sqrt(acc / cnt).toFloat())
                acc = 0.0
                cnt = 0
            }
            i += ch
        }
    }
    val n = hop.size
    if (n < 10) return emptyList()
    val flux = FloatArray(n)
    for (i in 1 until n) flux[i] = maxOf(0f, hop[i] - hop[i - 1])
    val beats = ArrayList<Long>()
    var last = -1000L
    val w = 25
    for (i in 1 until n - 1) {
        val a = maxOf(0, i - w)
        val b = minOf(n, i + w)
        var mean = 0f
        for (k in a until b) mean += flux[k]
        mean /= (b - a)
        if (flux[i] > mean * 1.6f + 0.002f && flux[i] >= flux[i - 1] && flux[i] >= flux[i + 1]) {
            val t = i * 20L
            if (t - last >= 280) { beats.add(t); last = t }
        }
    }
    return beats
}

// قص المقاطع/الصور على الإيقاع: كل مقطع ياخد مدة (step) ضربات
fun quantizeToBeats(p: Project, beats: List<Long>, step: Int): Project {
    if (beats.size < step || step < 1) return p
    val cuts = mutableListOf(0L)
    var k = step - 1
    while (k < beats.size) { cuts.add(beats[k]); k += step }
    val clips = p.clips.mapIndexed { i, c ->
        if (i + 1 >= cuts.size) c
        else {
            val d = (cuts[i + 1] - cuts[i]).coerceAtLeast(300L)
            if (c.img) c.copy(dur = d, start = 0, end = d)
            else {
                val src = minOf((d * c.speed).toLong(), c.dur - c.start).coerceAtLeast(300L)
                c.copy(end = c.start + src)
            }
        }
    }
    return p.copy(clips = clips)
}

// صوت المقطع -> WAV مونو 16 كيلو (للترجمة التلقائية)
fun clipToWav(ctx: Context, c: Clip, out: File): Boolean {
    val raf = RandomAccessFile(out, "rw")
    var written = 0L
    try {
        raf.setLength(0)
        raf.write(ByteArray(44))
        var n = 0L
        var nextEmit = 0.0
        var sum = 0.0
        var cnt = 0
        val buf = ByteArray(8192)
        var bp = 0
        decodeAudio(ctx, Uri.parse(c.uri), c.start, c.end) { arr, rate, ch ->
            val step = rate / 16000.0
            if (nextEmit == 0.0) nextEmit = step
            var i = 0
            while (i + ch <= arr.size) {
                var s = 0f
                for (k in 0 until ch) s += arr[i + k]
                sum += (s / ch).toDouble()
                cnt++
                n++
                if (n >= nextEmit) {
                    val v = (sum / cnt).toInt().coerceIn(-32768, 32767)
                    buf[bp++] = (v and 255).toByte()
                    buf[bp++] = ((v shr 8) and 255).toByte()
                    if (bp >= buf.size) { raf.write(buf, 0, bp); written += bp; bp = 0 }
                    sum = 0.0
                    cnt = 0
                    nextEmit += step
                }
                i += ch
            }
        }
        if (bp > 0) { raf.write(buf, 0, bp); written += bp }
        val hdr = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
        hdr.put("RIFF".toByteArray())
        hdr.putInt((36 + written).toInt())
        hdr.put("WAVE".toByteArray())
        hdr.put("fmt ".toByteArray())
        hdr.putInt(16)
        hdr.putShort(1.toShort())
        hdr.putShort(1.toShort())
        hdr.putInt(16000)
        hdr.putInt(32000)
        hdr.putShort(2.toShort())
        hdr.putShort(16.toShort())
        hdr.put("data".toByteArray())
        hdr.putInt(written.toInt())
        raf.seek(0)
        raf.write(hdr.array())
    } finally {
        raf.close()
    }
    return written > 0
}

// تفريغ الكلام عن طريق Groq Whisper (محتاج إنترنت ومفتاح)
fun transcribeGroq(key: String, wav: File, lang: String): List<Triple<Long, Long, String>> {
    val boundary = "----wz" + System.currentTimeMillis()
    val con = URL("https://api.groq.com/openai/v1/audio/transcriptions").openConnection() as HttpURLConnection
    con.requestMethod = "POST"
    con.doOutput = true
    con.connectTimeout = 30000
    con.readTimeout = 180000
    con.setRequestProperty("Authorization", "Bearer $key")
    con.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
    val out = DataOutputStream(con.outputStream)
    fun addField(name: String, v: String) {
        out.writeBytes("--$boundary\r\nContent-Disposition: form-data; name=\"$name\"\r\n\r\n$v\r\n")
    }
    addField("model", "whisper-large-v3")
    addField("response_format", "verbose_json")
    if (lang.isNotBlank()) addField("language", lang)
    out.writeBytes("--$boundary\r\nContent-Disposition: form-data; name=\"file\"; filename=\"a.wav\"\r\nContent-Type: audio/wav\r\n\r\n")
    wav.inputStream().use { it.copyTo(out) }
    out.writeBytes("\r\n--$boundary--\r\n")
    out.flush()
    out.close()
    val code = con.responseCode
    val body = (if (code in 200..299) con.inputStream else con.errorStream).bufferedReader().use { it.readText() }
    con.disconnect()
    if (code !in 200..299) throw Exception("HTTP $code " + body.take(160))
    val segs = JSONObject(body).optJSONArray("segments") ?: return emptyList()
    val res = ArrayList<Triple<Long, Long, String>>()
    for (i in 0 until segs.length()) {
        val s = segs.getJSONObject(i)
        val t = s.optString("text", "").trim()
        if (t.isNotEmpty()) res.add(Triple((s.getDouble("start") * 1000).toLong(), (s.getDouble("end") * 1000).toLong(), t))
    }
    return res
}

fun captionsForClip(ctx: Context, key: String, c: Clip, lang: String): List<Triple<Long, Long, String>> {
    val f = File(ctx.cacheDir, "cap_${System.currentTimeMillis()}.wav")
    try {
        if (!clipToWav(ctx, c, f)) return emptyList()
        return transcribeGroq(key, f, lang)
    } finally {
        f.delete()
    }
}
