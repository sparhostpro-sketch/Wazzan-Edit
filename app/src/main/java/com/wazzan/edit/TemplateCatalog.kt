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

// ===================== كتالوج القوالب الجاهزة =====================
// لإضافة قالب جديد: أضف سطر tpl(...) في القسم المناسب. كل قالب له مدد لقطات، سرعة، انتقال، فلتر،
// تأثيرات، نصوص متحركة وطبقات فعلية، وبيتطبق بنفس محرك المعاينة والتصدير.
private val GOLD = 0xFFFFD166.toInt()
private val PINKC = 0xFFEC4899.toInt()
private val SKY = 0xFF7DD3FC.toInt()

private fun tx(
    text: String, color: Int, size: Float, y: Float, font: String, anim: String,
    start: Long, end: Long = 0L, bold: Boolean = true, x: Float = 0.5f
) = TextItem(text, color, size, x, y, bold, font, anim, start, end)

private fun tpl(
    id: String, cat: String, name: String, desc: String, emoji: String, durs: List<Long>,
    adj: Adj = Adj(), fx: Fx = Fx(), texts: List<TextItem> = emptyList(),
    trans: String = "none", transMs: Long = 500L, speeds: List<Float> = emptyList(), layers: List<Layer> = emptyList()
) = Template(
    id, name, desc,
    durs.mapIndexed { i, d -> Slot(d, speeds.getOrElse(i) { 1f }, if (i > 0) trans else "none", transMs) },
    adj, texts, null, 0.7f, "", true, emoji, fx, layers, null, false, cat, null, 0
)

val catalogTemplates: List<Template> = listOf(
    // ---------- TikTok ----------
    tpl("t01", "tiktok", "ترند سريع", "4 لقطات سريعة بألوان حيوية وانتقال جليتش وزووم نابض", "🔥", List(4) { 1200L },
        Adj(filter = "vivid", enhance = true), Fx(zoom = "pulse", zoomAmt = 0.14f),
        listOf(tx("ترند 🔥", WHITE, 0.08f, 0.15f, "sans-serif-black", "pop", 100, 1200)), "glitch", 300),
    tpl("t02", "tiktok", "ريمكس الإيقاع", "6 لقطات قصيرة بوميض بين كل لقطة وكلمة بتنزلق", "🥁", List(6) { 1000L },
        Adj(filter = "vivid"), Fx(vignette = 0.2f),
        listOf(tx("ريمكس", YELLOW, 0.07f, 0.85f, "sans-serif-black", "slide", 0)), "flash", 250),
    tpl("t03", "tiktok", "قبل وبعد", "لقطتين: قبل وبعد، بانتقال سحب وكلمة لكل مرحلة", "↔️", listOf(2500L, 2500L),
        Adj(enhance = true), Fx(),
        listOf(tx("قبل", WHITE, 0.09f, 0.12f, "sans-serif-black", "fade", 0, 2400),
            tx("بعد", YELLOW, 0.09f, 0.12f, "sans-serif-black", "pop", 2500, 5000)), "whip", 400),
    tpl("t04", "tiktok", "ستايل نيون", "3 لقطات باردة بتباين عالي ونجوم بتلف وزووم تدريجي", "💜", List(3) { 2000L },
        Adj(filter = "cool", contrast = 0.15f), Fx(vignette = 0.35f, grain = 0.04f, zoom = "in", zoomAmt = 0.18f), emptyList(),
        "zoom", 450, emptyList(),
        listOf(Layer("n1", "emoji", "✨", x = 0.2f, y = 0.25f, anim = "spin"),
            Layer("n2", "emoji", "✨", x = 0.8f, y = 0.7f, anim = "pop", startMs = 800))),
    tpl("t05", "tiktok", "يومي في 5 لقطات", "5 لقطات من يومك بانتقال اهتزاز وعنوان بينزلق", "📅", List(5) { 1500L },
        Adj(enhance = true), Fx(), listOf(tx("يومي", WHITE, 0.07f, 0.1f, "sans-serif-black", "slide", 200, 1500)), "shake", 300),
    tpl("t06", "tiktok", "لوك الفلوجر", "4 لقطات دافئة بإطار أبيض خفيف وكتابة بخط حر", "🎥", List(4) { 2000L },
        Adj(filter = "warm", enhance = true), Fx(border = 0.02f),
        listOf(tx("Vlog", WHITE, 0.06f, 0.9f, "cursive", "fade", 300)), "fade", 400),
    // ---------- الصور ----------
    tpl("p01", "photos", "ألبوم دافئ", "6 صور بألوان دافئة وفينيت ناعم وانتقال تعتيم", "🖼️", List(6) { 3000L },
        Adj(filter = "warm"), Fx(vignette = 0.25f),
        listOf(tx("ألبوم", YELLOW, 0.06f, 0.88f, "serif", "fade", 300, 2800)), "fade", 700),
    tpl("p02", "photos", "بولارويد", "5 صور بإطار أبيض عريض وحبيبات فيلم", "📸", List(5) { 3200L },
        Adj(filter = "warm", contrast = 0.08f), Fx(border = 0.05f, vignette = 0.15f, grain = 0.05f),
        listOf(tx("لحظات", WHITE, 0.05f, 0.92f, "cursive", "fade", 300)), "fade", 600),
    tpl("p03", "photos", "معرض كلاسيك", "4 صور بأبيض وأسود وإطار وزووم بطيء", "🏛️", List(4) { 3500L },
        Adj(filter = "bw"), Fx(border = 0.03f, zoom = "in", zoomAmt = 0.12f), emptyList(), "fade", 800),
    tpl("p04", "photos", "صور بنبض", "6 صور حيوية بزووم نابض وانتقال زووم بلور", "💫", List(6) { 2500L },
        Adj(filter = "vivid"), Fx(zoom = "pulse", zoomAmt = 0.10f), emptyList(), "zoom", 400),
    tpl("p05", "photos", "سلايد ناعم", "8 صور بألوان باردة وزووم أوت هادي", "🌊", List(8) { 2500L },
        Adj(filter = "cool"), Fx(zoom = "out", zoomAmt = 0.15f), emptyList(), "fade", 500),
    tpl("p06", "photos", "صورة وكلمة", "صورة واحدة بتحسين تلقائي وزووم وعنوان بيتكبر", "📝", listOf(4000L),
        Adj(enhance = true), Fx(zoom = "in", zoomAmt = 0.25f, vignette = 0.3f),
        listOf(tx("اكتب عنوانك", WHITE, 0.07f, 0.8f, "sans-serif-black", "pop", 300))),
    // ---------- الذكريات ----------
    tpl("m01", "memories", "ذكريات قديمة", "5 لقطات بلون قديم وحبيبات وفينيت قوي", "📷", List(5) { 3000L },
        Adj(filter = "warm"), Fx(grain = 0.09f, vignette = 0.4f),
        listOf(tx("زمان", YELLOW, 0.07f, 0.85f, "serif", "fade", 300)), "fade", 800),
    tpl("m02", "memories", "نوستالجيا VHS", "4 لقطات بشكل شرائط VHS وبلور نابض وانتقال جليتش", "📼", List(4) { 2500L },
        Adj(filter = "warm", sat = -0.15f), Fx(grain = 0.12f, blur = 0.08f, blurPulse = true, vignette = 0.3f),
        listOf(tx("PLAY ▶", WHITE, 0.05f, 0.1f, "monospace", "fade", 0, 3000, false, 0.2f)), "glitch", 350),
    tpl("m03", "memories", "سنة كاملة", "6 لقطات سينمائية بشريطين وانتقال تعتيم", "🗓️", List(6) { 2500L },
        Adj(filter = "cinema"), Fx(bars = 0.05f, vignette = 0.3f),
        listOf(tx("سنة جديدة", WHITE, 0.07f, 0.5f, "serif", "fade", 200, 2400)), "fade", 600),
    tpl("m04", "memories", "ذكرى حلوة", "3 لقطات بإطار أبيض وقلب بينط", "💝", List(3) { 3500L },
        Adj(filter = "warm"), Fx(border = 0.04f), emptyList(), "fade", 700, emptyList(),
        listOf(Layer("h1", "emoji", "❤️", x = 0.85f, y = 0.12f, anim = "bounce"))),
    tpl("m05", "memories", "رجوع بالزمن", "4 لقطات سلو موشن بأبيض وأسود وحبيبات", "⏳", List(4) { 3000L },
        Adj(filter = "bw", contrast = 0.12f), Fx(grain = 0.1f, vignette = 0.5f), emptyList(), "fade", 900, List(4) { 0.8f }),
    tpl("m06", "memories", "أصحاب", "5 لقطات حيوية وانتقال زووم وضحكة بتتكبر", "😂", List(5) { 2000L },
        Adj(filter = "vivid"), Fx(), listOf(tx("الشلة", GOLD, 0.08f, 0.15f, "sans-serif-black", "pop", 200)),
        "zoom", 350, emptyList(), listOf(Layer("e1", "emoji", "😂", x = 0.82f, y = 0.8f, anim = "pop", startMs = 500))),
    // ---------- السفر ----------
    tpl("v01", "travel", "رحلتي", "5 لقطات بألوان قوية وطيارة بتعدي الشاشة وانتقال سحب", "✈️", List(5) { 2200L },
        Adj(filter = "vivid", enhance = true), Fx(zoom = "in", zoomAmt = 0.15f),
        listOf(tx("رحلتي ✈️", WHITE, 0.07f, 0.12f, "sans-serif-black", "slide", 200, 2200)), "whip", 350, emptyList(),
        listOf(Layer("pl", "emoji", "✈️", x = 0.1f, y = 0.3f, move = true, x2 = 0.9f, y2 = 0.15f, endMs = 3500, ease = "inout"))),
    tpl("v02", "travel", "سفر سينمائي", "4 لقطات بشريطين سينما وفينيت وكلمة السفر", "🎞️", List(4) { 3000L },
        Adj(filter = "cinema"), Fx(bars = 0.08f, vignette = 0.3f),
        listOf(tx("السفر", WHITE, 0.07f, 0.5f, "serif", "fade", 300, 2800)), "fade", 600),
    tpl("v03", "travel", "مغامرة", "6 لقطات سريعة ببلور نابض وانتقال زووم", "🧗", List(6) { 1800L },
        Adj(filter = "vivid"), Fx(blur = 0.18f, blurPulse = true),
        listOf(tx("مغامرة", YELLOW, 0.08f, 0.85f, "sans-serif-black", "pop", 100)), "zoom", 300),
    tpl("v04", "travel", "شاطئ وصيف", "5 لقطات دافئة بشمس بتلف", "🏖️", List(5) { 2500L },
        Adj(filter = "warm", bright = 0.04f), Fx(vignette = 0.15f),
        listOf(tx("الصيف", WHITE, 0.07f, 0.88f, "cursive", "fade", 300)), "fade", 600, emptyList(),
        listOf(Layer("s1", "emoji", "☀️", x = 0.85f, y = 0.12f, anim = "spin"))),
    tpl("v05", "travel", "جبال وطبيعة", "4 لقطات باردة بتحسين تلقائي وزووم أوت", "🏔️", List(4) { 3000L },
        Adj(filter = "cool", enhance = true), Fx(zoom = "out", zoomAmt = 0.2f),
        listOf(tx("طبيعة", WHITE, 0.07f, 0.85f, "sans-serif", "fade", 300)), "fade", 600),
    tpl("v06", "travel", "مدن وليل", "5 لقطات ليلية بتباين وحبيبات ووميض", "🌃", List(5) { 2000L },
        Adj(filter = "cinema", contrast = 0.15f), Fx(vignette = 0.4f, grain = 0.05f),
        listOf(tx("المدينة", WHITE, 0.07f, 0.12f, "sans-serif-black", "slide", 200, 2000)), "flash", 280),
    // ---------- المناسبات ----------
    tpl("e01", "events", "عيد ميلاد", "5 لقطات مبهجة بكلمة عيد ميلاد سعيد واحتفال بينط", "🎂", List(5) { 2500L },
        Adj(filter = "vivid"), Fx(),
        listOf(tx("عيد ميلاد سعيد 🎂", YELLOW, 0.07f, 0.15f, "sans-serif-black", "pop", 200, 2400)), "zoom", 400, emptyList(),
        listOf(Layer("b1", "emoji", "🎉", x = 0.15f, y = 0.8f, anim = "bounce"), Layer("b2", "emoji", "🎉", x = 0.85f, y = 0.8f, anim = "bounce", startMs = 300))),
    tpl("e02", "events", "فرح وزفاف", "5 لقطات دافئة بإطار وفينيت وكلمة مبروك", "💍", List(5) { 3200L },
        Adj(filter = "warm"), Fx(vignette = 0.3f, border = 0.03f),
        listOf(tx("مبروك", GOLD, 0.09f, 0.85f, "serif", "fade", 300, 3000)), "fade", 800),
    tpl("e03", "events", "تخرج", "4 لقطات سينمائية وكلمة مبروك التخرج", "🎓", List(4) { 3000L },
        Adj(filter = "cinema"), Fx(vignette = 0.25f),
        listOf(tx("مبروك التخرج 🎓", WHITE, 0.07f, 0.85f, "sans-serif-black", "slide", 300, 2800)), "fade", 600),
    tpl("e04", "events", "عيد مبارك", "4 لقطات دافئة وهلال بيتكبر", "🌙", List(4) { 2800L },
        Adj(filter = "warm"), Fx(vignette = 0.2f),
        listOf(tx("عيد مبارك", GOLD, 0.09f, 0.15f, "sans-serif-black", "pop", 200, 2600)), "fade", 600, emptyList(),
        listOf(Layer("m1", "emoji", "🌙", x = 0.85f, y = 0.12f, anim = "pop"))),
    tpl("e05", "events", "رمضان كريم", "4 لقطات دافئة بفينيت وهلال ونجوم", "🕌", List(4) { 3000L },
        Adj(filter = "warm", contrast = 0.08f), Fx(vignette = 0.35f),
        listOf(tx("رمضان كريم", GOLD, 0.09f, 0.5f, "serif", "fade", 300, 2800)), "fade", 700, emptyList(),
        listOf(Layer("r1", "emoji", "🌙", x = 0.15f, y = 0.15f, anim = "spin"), Layer("r2", "emoji", "⭐", x = 0.85f, y = 0.85f, anim = "pop", startMs = 500))),
    tpl("e06", "events", "مولود جديد", "4 لقطات بألوان فاتحة هادية وكلمة مولود جديد", "👶", List(4) { 3200L },
        Adj(sat = -0.1f, bright = 0.05f), Fx(vignette = 0.1f),
        listOf(tx("مولود جديد 👶", PINKC, 0.07f, 0.85f, "cursive", "fade", 300, 3000)), "fade", 800),
    // ---------- سينمائية ----------
    tpl("c01", "cinema", "مشهد سينمائي", "3 لقطات بشريطين وفينيت وحبيبات وزووم تدريجي", "🎬", List(3) { 3500L },
        Adj(filter = "cinema"), Fx(bars = 0.1f, vignette = 0.5f, grain = 0.07f, zoom = "in", zoomAmt = 0.2f),
        listOf(tx("فيلم", WHITE, 0.07f, 0.5f, "serif", "fade", 300, 3200)), "fade", 700),
    tpl("c02", "cinema", "دراما أبيض وأسود", "4 لقطات سلو موشن بأبيض وأسود وتباين عالي", "⚫", List(4) { 3000L },
        Adj(filter = "bw", contrast = 0.22f), Fx(grain = 0.1f, vignette = 0.55f), emptyList(), "fade", 800, List(4) { 0.6f }),
    tpl("c03", "cinema", "تيل وبرتقالي", "4 لقطات بلون سينمائي وزووم نابض خفيف", "🎞", List(4) { 2600L },
        Adj(filter = "cinema", warm = -0.1f), Fx(bars = 0.09f, zoom = "pulse", zoomAmt = 0.08f), emptyList(), "zoom", 350),
    tpl("c04", "cinema", "إعلان سينمائي", "5 لقطات سريعة بوميض وكلمة قريبًا", "📽️", List(5) { 1800L },
        Adj(filter = "cinema", contrast = 0.2f), Fx(bars = 0.1f, vignette = 0.4f, zoom = "in", zoomAmt = 0.25f),
        listOf(tx("قريبًا", WHITE, 0.1f, 0.5f, "sans-serif-black", "pop", 6000, 9000)), "flash", 250),
    tpl("c05", "cinema", "سلو موشن درامي", "3 لقطات بسرعة نص وفينيت قوي", "🐢", List(3) { 4000L },
        Adj(filter = "cinema"), Fx(vignette = 0.5f, grain = 0.06f), emptyList(), "fade", 900, List(3) { 0.5f }),
    tpl("c06", "cinema", "سبليت سينمائي", "لقطتين بتقسيم 3 أعمدة وفواصل بيضا وشريطين", "🔲", List(2) { 4000L },
        Adj(filter = "bw"), Fx(split = 3, gap = 0.006f, tileZoom = 1.35f, bars = 0.06f), emptyList(), "fade", 600),
    // ---------- سريعة ----------
    tpl("f01", "fast", "قطع سريع", "8 لقطات خاطفة بانتقال اهتزاز", "⚡", List(8) { 800L },
        Adj(filter = "vivid"), Fx(), listOf(tx("سريع", WHITE, 0.09f, 0.15f, "sans-serif-black", "pop", 0, 800)), "shake", 200),
    tpl("f02", "fast", "وميض الإيقاع", "6 لقطات بوميض وزووم نابض", "💥", List(6) { 900L },
        Adj(enhance = true), Fx(zoom = "pulse", zoomAmt = 0.12f), emptyList(), "flash", 220),
    tpl("f03", "fast", "موشن بلور", "5 لقطات ببلور نابض وانتقال سحب", "💨", List(5) { 1200L },
        Adj(filter = "vivid"), Fx(blur = 0.35f, blurPulse = true, zoom = "pulse", zoomAmt = 0.15f), emptyList(), "whip", 250),
    tpl("f04", "fast", "ثواني", "10 لقطات في ثواني بانتقال جليتش", "⏱️", List(10) { 600L },
        Adj(filter = "vivid"), Fx(), listOf(tx("بسرعة", YELLOW, 0.08f, 0.85f, "sans-serif-black", "pop", 0, 600)), "glitch", 180),
    // ---------- انتقالات احترافية ----------
    tpl("x01", "transitions", "انتقال تعتيم", "3 لقطات بتعتيم ناعم عند كل قطع", "🌑", List(3) { 2500L }, Adj(), Fx(), emptyList(), "fade", 800),
    tpl("x02", "transitions", "انتقال وميض", "3 لقطات بوميض أبيض عند كل قطع", "⚪", List(3) { 2500L }, Adj(), Fx(), emptyList(), "flash", 500),
    tpl("x03", "transitions", "انتقال زووم", "3 لقطات بزووم بلور عند كل قطع", "🔍", List(3) { 2500L }, Adj(), Fx(), emptyList(), "zoom", 600),
    tpl("x04", "transitions", "انتقال سحب", "3 لقطات بسحب أفقي سريع عند كل قطع", "➡️", List(3) { 2500L }, Adj(), Fx(), emptyList(), "whip", 500),
    tpl("x05", "transitions", "انتقال اهتزاز", "3 لقطات باهتزاز عند كل قطع", "📳", List(3) { 2500L }, Adj(), Fx(), emptyList(), "shake", 450),
    tpl("x06", "transitions", "انتقال جليتش", "4 لقطات بتشويش رقمي عند كل قطع", "👾", List(4) { 2000L }, Adj(), Fx(), emptyList(), "glitch", 500)
)
