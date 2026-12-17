package com.beyindostu.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import org.json.JSONObject
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

private val ZBg = Color(0xFF121826)
private val ZPanel = Color(0xFF1E293B)
private val ZPanelDeep = Color(0xFF0F172A)
private val ZText = Color(0xFFF8FAFC)
private val ZMuted = Color(0xFF94A3B8)
private val ZYellow = Color(0xFFFBBF24)
private val ZBlue = Color(0xFF38BDF8)
private val ZPurple = Color(0xFFC084FC)
private val ZGreen = Color(0xFF4ADE80)
private val ZBorder = Color(0xFF334155)

private data class ZItem(val id: String, val name: String, val emoji: String, val category: String)
private enum class ZMode(val title: String) {
    LIST("🛒 Liste"), SPEED("⚡ 9-Nokta"), SPATIAL("🧭 Mekân")
}
private enum class ZFeedback { CORRECT, WRONG }
private enum class ZPhase {
    READY, COUNTDOWN, LIST_MEMORIZE, SEQUENTIAL_FLASH, LIST_BOARD,
    SPEED_WAIT, SPEED_FLASH, SPEED_CENTER, SPEED_LOCATION,
    SPATIAL_SHOW, SPATIAL_ASK, DELAYED, RESULT
}
private data class ZStep(val itemMs: Int, val gapMs: Int)
private data class ZSpatialTarget(val cell: Int, val item: ZItem)

private val ZItems = listOf(
    ZItem("kirmizi_elma","Kırmızı Elma","🍎","meyve"), ZItem("yesil_elma","Yeşil Elma","🍏","meyve"),
    ZItem("muz","Muz","🍌","meyve"), ZItem("portakal","Portakal","🍊","meyve"),
    ZItem("limon","Limon","🍋","meyve"), ZItem("cilek","Çilek","🍓","meyve"),
    ZItem("kiraz","Kiraz","🍒","meyve"), ZItem("uzum","Üzüm","🍇","meyve"),
    ZItem("karpuz","Karpuz","🍉","meyve"), ZItem("seftali","Şeftali","🍑","meyve"),
    ZItem("armut","Armut","🍐","meyve"), ZItem("kavun","Kavun","🍈","meyve"),
    ZItem("kivi","Kivi","🥝","meyve"), ZItem("ananas","Ananas","🍍","meyve"),
    ZItem("domates","Domates","🍅","sebze"), ZItem("salatalik","Salatalık","🥒","sebze"),
    ZItem("havuc","Havuç","🥕","sebze"), ZItem("patlican","Patlıcan","🍆","sebze"),
    ZItem("biber","Yeşil Biber","🫑","sebze"), ZItem("aci_biber","Kırmızı Biber","🌶️","sebze"),
    ZItem("patates","Patates","🥔","sebze"), ZItem("sogan","Soğan","🧅","sebze"),
    ZItem("sarimsak","Sarımsak","🧄","sebze"), ZItem("misir","Mısır","🌽","sebze"),
    ZItem("brokoli","Brokoli","🥦","sebze"), ZItem("marul","Marul","🥬","sebze"),
    ZItem("mantar","Mantar","🍄","sebze"), ZItem("ekmek","Ekmek","🍞","kahvalti"),
    ZItem("simit","Simit","🥯","kahvalti"), ZItem("kruvasan","Poğaça","🥐","kahvalti"),
    ZItem("peynir","Peynir","🧀","kahvalti"), ZItem("yumurta","Yumurta","🥚","kahvalti"),
    ZItem("zeytin","Zeytin","🫒","kahvalti"), ZItem("bal","Bal","🍯","kahvalti"),
    ZItem("sut","Süt","🥛","kahvalti"), ZItem("cay","Çay","☕","kahvalti"),
    ZItem("tereyagi","Tereyağı","🧈","kahvalti"), ZItem("ceviz","Ceviz","🌰","kahvalti"),
    ZItem("recel","Kurabiye","🍪","kahvalti"), ZItem("kasik","Kaşık","🥄","mutfak"),
    ZItem("catal_bicak","Çatal Bıçak","🍴","mutfak"), ZItem("tabak","Tabak","🍽️","mutfak"),
    ZItem("tencere","Tencere","🍲","mutfak"), ZItem("tava","Tava","🍳","mutfak"),
    ZItem("caydanlik","Demlik","🫖","mutfak"), ZItem("bardak","Su Bardağı","🥤","mutfak"),
    ZItem("tuzluk","Tuzluk","🧂","mutfak"), ZItem("buz","Buz Küpü","🧊","mutfak"),
    ZItem("anahtar","Anahtar","🔑","ev"), ZItem("eski_anahtar","Eski Anahtar","🗝️","ev"),
    ZItem("kilit","Asma Kilit","🔒","ev"), ZItem("gozluk","Gözlük","👓","ev"),
    ZItem("gunes_gozlugu","Güneş Gözlüğü","🕶️","ev"), ZItem("kol_saati","Kol Saati","⌚","ev"),
    ZItem("calar_saat","Çalar Saat","⏰","ev"), ZItem("makas","Makas","✂️","ev"),
    ZItem("semsiye","Şemsiye","☂️","ev"), ZItem("telefon","Telefon","📱","ev"),
    ZItem("kitap","Kitap","📖","ev"), ZItem("kalem","Kalem","✏️","ev"),
    ZItem("mektup","Zarf","✉️","ev"), ZItem("mum","Mum","🕯️","ev"),
    ZItem("ampul","Ampul","💡","ev"), ZItem("el_feneri","El Feneri","🔦","ev"),
    ZItem("supurge","Süpürge","🧹","ev"), ZItem("sabun","Sabun","🧼","ev"),
    ZItem("sunger","Sünger","🧽","ev"), ZItem("ignelik","İğne İplik","🪡","ev"),
    ZItem("yumak","Yün Yumağı","🧶","ev"), ZItem("sapka","Şapka","👒","giyim"),
    ZItem("kasket","Kasket","🧢","giyim"), ZItem("atki","Atkı","🧣","giyim"),
    ZItem("eldiven","Eldiven","🧤","giyim"), ZItem("corap","Çorap","🧦","giyim"),
    ZItem("canta","El Çantası","👜","giyim"), ZItem("sirt_cantasi","Sırt Çantası","🎒","giyim"),
    ZItem("ayakkabi","Ayakkabı","👞","giyim"), ZItem("terlik","Terlik","🩴","giyim"),
    ZItem("yuzuk","Yüzük","💍","giyim"), ZItem("tac","Taç","👑","giyim"),
    ZItem("aycicegi","Ayçiçeği","🌻","doga"), ZItem("gul","Kırmızı Gül","🌹","doga"),
    ZItem("lale","Lale","🌷","doga"), ZItem("papatya","Papatya","🌼","doga"),
    ZItem("yaprak","Yaprak","🍃","doga"), ZItem("sonbahar_yapragi","Kuru Yaprak","🍂","doga"),
    ZItem("cam_agaci","Çam Ağacı","🌲","doga"), ZItem("kedi","Kedi","🐈","doga"),
    ZItem("kopek","Köpek","🐕","doga"), ZItem("kus","Kuş","🐦","doga"),
    ZItem("kelebek","Kelebek","🦋","doga"), ZItem("ugur_bocegi","Uğur Böceği","🐞","doga"),
    ZItem("ari","Arı","🐝","doga"), ZItem("deniz_kabugu","Deniz Kabuğu","🐚","doga"),
    ZItem("gunes","Güneş","☀️","doga"), ZItem("hilal","Ay Dede","🌙","doga"),
    ZItem("yildiz","Yıldız","⭐","doga")
)

private val ZSpeedPairs = listOf(
    listOf(ZItem("cay","Çay","☕",""), ZItem("sut","Süt","🥛","")),
    listOf(ZItem("kirmizi_elma","Kırmızı Elma","🍎",""), ZItem("yesil_elma","Yeşil Elma","🍏","")),
    listOf(ZItem("anahtar","Anahtar","🔑",""), ZItem("kilit","Kilit","🔒","")),
    listOf(ZItem("gozluk","Gözlük","👓",""), ZItem("kol_saati","Saat","⌚","")),
    listOf(ZItem("gul","Gül","🌹",""), ZItem("aycicegi","Ayçiçeği","🌻","")),
    listOf(ZItem("kedi","Kedi","🐈",""), ZItem("kus","Kuş","🐦",""))
)

private fun zEffectiveListMs(base: Int, count: Int, rule: String): Int {
    val safeBase = base.coerceIn(2000, 9000)
    val bonus = if (rule == "reverse") 900 else if (rule == "forward") 450 else 0
    val total = safeBase + max(0, count - 2) * 550 + bonus
    return total.coerceIn(max(2000, count * 750), max(9000, count * 2200))
}
private fun zEffectiveSpatialMs(base: Int, count: Int): Int {
    val total = base.coerceIn(2000, 9000) + max(0, count - 3) * 600
    return total.coerceIn(max(2000, count * 700), max(8500, count * 2100))
}
private fun zSequentialSchedule(items: List<ZItem>, base: Int, reverse: Boolean): List<ZStep> {
    val n = items.size
    val baseMs = base.coerceIn(950, 3400)
    val ruleMultiplier = if (reverse) 1.18 else 1.0
    val loadMultiplier = 1.0 + max(0, n - 3) * 0.08
    return items.mapIndexed { index, item ->
        var duration = baseMs * ruleMultiplier * loadMultiplier
        if (n >= 3) {
            val center = (n - 1) / 2.0
            val normalizedDistance = abs(index - center) / center
            duration += (1 - normalizedDistance) * 180
        }
        if (index == 0) duration += 100
        if (item.name.length >= 10) duration += 130 else if (item.name.length >= 7) duration += 60
        if (index > 0 && items[index - 1].category == item.category) duration += 160
        val itemMs = duration.toInt().coerceIn(950, 3800)
        val gapMs = (220 + (itemMs - 1000) * 0.08 + if (reverse) 60 else 0).toInt().coerceIn(240, 480)
        ZStep(itemMs, gapMs)
    }
}
private fun zAveragePace(current: Int, duration: Long, count: Int): Int {
    val pace = (duration.toDouble() / max(1, count)).toInt().coerceIn(400, 9000)
    return if (current <= 0) pace else (current * 0.6 + pace * 0.4).toInt()
}

@Composable
fun ZihinEgzersiziScreen(
    initialGame: String,
    largeText: Boolean,
    onBack: () -> Unit,
    onComplete: (Int, Int) -> Unit,
    speak: (String) -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("zihin_klinik_v4", 0) }
    var mode by remember(initialGame) {
        mutableStateOf(when (initialGame) {
            "ninepoint" -> ZMode.SPEED
            "spatial" -> ZMode.SPATIAL
            else -> ZMode.LIST
        })
    }
    var phase by remember { mutableStateOf(ZPhase.READY) }
    var instruction by remember { mutableStateOf("Gösterilen nesneleri aklınızda tutun ve seçin.") }
    var ruleBadge by remember { mutableStateOf("") }
    var countdown by remember { mutableIntStateOf(4) }
    var roundToken by remember { mutableIntStateOf(0) }
    var roundStart by remember { mutableStateOf(0L) }
    var resultMessage by remember { mutableStateOf("") }
    var lastDuration by remember { mutableStateOf(0L) }
    var mistakes by remember { mutableIntStateOf(0) }
    var pazarMistakes by remember { mutableIntStateOf(0) }
    var stepMistakes by remember { mutableIntStateOf(0) }
    var pazarHintUsed by remember { mutableStateOf(false) }

    var level by remember { mutableIntStateOf(prefs.getInt("level", 1)) }
    var maxSpan by remember { mutableIntStateOf(prefs.getInt("max_span", 2)) }
    var successStreak by remember { mutableIntStateOf(prefs.getInt("streak_success", 0)) }
    var failStreak by remember { mutableIntStateOf(prefs.getInt("streak_fail", 0)) }
    var memorizationMs by remember { mutableIntStateOf(prefs.getInt("memorization_ms", 3800)) }
    var pazarAvgRt by remember { mutableIntStateOf(prefs.getInt("pazar_avg_rt", 0)) }
    var seqPerItemMs by remember { mutableIntStateOf(prefs.getInt("seq_per_item_ms", 1850)) }
    var seqAvgRt by remember { mutableIntStateOf(prefs.getInt("seq_avg_rt", 0)) }
    var seqSuccessStreak by remember { mutableIntStateOf(prefs.getInt("seq_streak_success", 0)) }
    var seqFailStreak by remember { mutableIntStateOf(prefs.getInt("seq_streak_fail", 0)) }
    var flashMs by remember { mutableIntStateOf(prefs.getInt("flash_ms", 1200)) }
    var bestFlashMs by remember { mutableIntStateOf(prefs.getInt("best_flash_ms", 1200)) }
    var speedSuccessStreak by remember { mutableIntStateOf(prefs.getInt("speed_streak_success", 0)) }
    var speedFailStreak by remember { mutableIntStateOf(prefs.getInt("speed_streak_fail", 0)) }
    var spatialLevel by remember { mutableIntStateOf(prefs.getInt("spatial_level", 1)) }
    var spatialMaxItems by remember { mutableIntStateOf(prefs.getInt("spatial_max_items", 3)) }
    var spatialMs by remember { mutableIntStateOf(prefs.getInt("spatial_ms", 3800)) }
    var spatialAvgRt by remember { mutableIntStateOf(prefs.getInt("spatial_avg_rt", 0)) }
    var spatialSuccessStreak by remember { mutableIntStateOf(prefs.getInt("spatial_streak_success", 0)) }
    var spatialFailStreak by remember { mutableIntStateOf(prefs.getInt("spatial_streak_fail", 0)) }
    var totalRounds by remember { mutableIntStateOf(prefs.getInt("total_rounds", 0)) }
    var successfulRounds by remember { mutableIntStateOf(prefs.getInt("successful_rounds", 0)) }
    var delayedTotal by remember { mutableIntStateOf(prefs.getInt("delayed_total", 0)) }
    var delayedCorrect by remember { mutableIntStateOf(prefs.getInt("delayed_correct", 0)) }
    var roundsSinceDelayed by remember { mutableIntStateOf(prefs.getInt("rounds_since_delayed", 0)) }
    var todayRounds by remember { mutableIntStateOf(0) }
    var todayPerfect by remember { mutableIntStateOf(0) }
    var reportOpen by remember { mutableStateOf(false) }

    val logs = remember { JSONObject(prefs.getString("daily_logs", "{}") ?: "{}") }
    val today = LocalDate.now().toString()
    LaunchedEffect(today) {
        val todayLog = logs.optJSONObject(today)
        todayRounds = todayLog?.optInt("rounds", 0) ?: 0
        todayPerfect = todayLog?.optInt("perfect", 0) ?: 0
    }

    var targets by remember { mutableStateOf(emptyList<ZItem>()) }
    var boardItems by remember { mutableStateOf(emptyList<ZItem>()) }
    var selectedIds by remember { mutableStateOf(emptySet<String>()) }
    var selectedOrder by remember { mutableStateOf(emptyList<String>()) }
    var expectedOrder by remember { mutableStateOf(emptyList<ZItem>()) }
    var ruleType by remember { mutableStateOf("normal") }
    var sequentialRound by remember { mutableStateOf(false) }
    var activeFlashItem by remember { mutableStateOf<ZItem?>(null) }
    var seqPosition by remember { mutableIntStateOf(0) }
    var delayedTarget by remember { mutableStateOf<ZItem?>(null) }
    var delayedOptions by remember { mutableStateOf(emptyList<ZItem>()) }

    var speedPair by remember { mutableStateOf(ZSpeedPairs.first()) }
    var speedCenter by remember { mutableStateOf(ZSpeedPairs.first().first()) }
    var speedCorner by remember { mutableIntStateOf(0) }
    var speedFlashVisible by remember { mutableStateOf(false) }
    var speedHadMistake by remember { mutableStateOf(false) }
    var spatialTargets by remember { mutableStateOf(emptyList<ZSpatialTarget>()) }
    var spatialQueue by remember { mutableStateOf(emptyList<ZSpatialTarget>()) }
    var spatialIndex by remember { mutableIntStateOf(0) }
    var spatialHadMistake by remember { mutableStateOf(false) }
    var revealedSpatialCells by remember { mutableStateOf(emptySet<Int>()) }
    var spatialCount by remember { mutableIntStateOf(3) }
    var feedbackStates by remember { mutableStateOf<Map<String, ZFeedback>>(emptyMap()) }
    var hintedItemId by remember { mutableStateOf<String?>(null) }
    var spatialStepMistakes by remember { mutableIntStateOf(0) }
    var spatialWrongCell by remember { mutableIntStateOf(-1) }
    var spatialHintCell by remember { mutableIntStateOf(-1) }
    var speedCenterFeedback by remember { mutableStateOf<Map<String, ZFeedback>>(emptyMap()) }
    var speedCenterMistakes by remember { mutableIntStateOf(0) }
    var speedCenterHint by remember { mutableStateOf(false) }
    var speedCenterConfirmed by remember { mutableStateOf(false) }
    var speedFinalSuccess by remember { mutableStateOf(false) }
    var speedWrongCell by remember { mutableIntStateOf(-1) }
    var speedCorrectCell by remember { mutableIntStateOf(-1) }
    var speedLocationMistakes by remember { mutableIntStateOf(0) }
    var speedHintCell by remember { mutableIntStateOf(-1) }
    var displayProgress by remember { mutableFloatStateOf(1f) }
    val localView = LocalView.current
    val vibrator = remember(context) { context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator }
    val coroutineScope = rememberCoroutineScope()
    fun haptic(correct: Boolean? = null) {
        val pattern = when (correct) {
            true -> longArrayOf(0, 38)
            false -> longArrayOf(0, 75, 55, 75)
            null -> longArrayOf(0, 24)
        }
        try {
            vibrator?.takeIf { it.hasVibrator() }?.vibrate(VibrationEffect.createWaveform(pattern, -1))
            localView.performHapticFeedback(
                if (correct == false) HapticFeedbackConstants.LONG_PRESS
                else HapticFeedbackConstants.KEYBOARD_TAP
            )
        } catch (_: SecurityException) {
            localView.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
    }

    fun saveProgress() {
        prefs.edit()
            .putInt("level", level).putInt("max_span", maxSpan)
            .putInt("streak_success", successStreak).putInt("streak_fail", failStreak)
            .putInt("memorization_ms", memorizationMs).putInt("pazar_avg_rt", pazarAvgRt)
            .putInt("seq_per_item_ms", seqPerItemMs).putInt("seq_avg_rt", seqAvgRt)
            .putInt("seq_streak_success", seqSuccessStreak).putInt("seq_streak_fail", seqFailStreak)
            .putInt("flash_ms", flashMs).putInt("best_flash_ms", bestFlashMs)
            .putInt("speed_streak_success", speedSuccessStreak).putInt("speed_streak_fail", speedFailStreak)
            .putInt("spatial_level", spatialLevel).putInt("spatial_max_items", spatialMaxItems)
            .putInt("spatial_ms", spatialMs).putInt("spatial_avg_rt", spatialAvgRt)
            .putInt("spatial_streak_success", spatialSuccessStreak).putInt("spatial_streak_fail", spatialFailStreak)
            .putInt("total_rounds", totalRounds).putInt("successful_rounds", successfulRounds)
            .putInt("delayed_total", delayedTotal).putInt("delayed_correct", delayedCorrect)
            .putInt("rounds_since_delayed", roundsSinceDelayed)
            .putString("daily_logs", logs.toString()).apply()
    }

    fun recordRound(perfect: Boolean, duration: Long) {
        totalRounds += 1
        if (perfect) successfulRounds += 1
        val day = logs.optJSONObject(today) ?: JSONObject()
        val nextRounds = day.optInt("rounds", 0) + 1
        val nextPerfect = day.optInt("perfect", 0) + if (perfect) 1 else 0
        val nextRt = day.optLong("totalRtMs", 0L) + duration
        day.put("rounds", nextRounds).put("perfect", nextPerfect).put("totalRtMs", nextRt)
        logs.put(today, day)
        todayRounds = nextRounds
        todayPerfect = nextPerfect
        saveProgress()
    }

    fun finishListRound() {
        val duration = (System.currentTimeMillis() - roundStart).coerceAtLeast(0L)
        val perfect = mistakes == 0
        lastDuration = duration
        if (targets.size > maxSpan) maxSpan = targets.size
        if (perfect) { successStreak += 1; failStreak = 0 } else { failStreak += 1; successStreak = 0 }
        if (sequentialRound) {
            val pace = (duration.toDouble() / max(1, targets.size)).toInt().coerceIn(400, 9000)
            seqAvgRt = if (seqAvgRt <= 0) pace else (seqAvgRt * 0.6 + pace * 0.4).toInt()
            val blended = (pace * 0.6 + seqAvgRt * 0.4).toInt()
            val expected = if (ruleType == "reverse") 2600 else 2200
            val ratio = blended.toDouble() / expected
            var delta = 0
            if (perfect) {
                seqSuccessStreak += 1
                seqFailStreak = 0
                val factor = min(1.5, 1 + max(0, seqSuccessStreak - 1) * 0.25)
                delta = when {
                    ratio <= 0.72 -> (-180 * factor).toInt()
                    ratio <= 1.05 -> (-115 * factor).toInt()
                    ratio <= 1.35 -> -40
                    else -> 0
                }
            } else {
                seqFailStreak += 1
                seqSuccessStreak = 0
                val penalty = when {
                    pazarMistakes >= 3 || pazarHintUsed -> 290
                    pazarMistakes == 2 -> 210
                    else -> 130
                }
                val failBoost = if (seqFailStreak >= 2) 1.25 else 1.0
                delta = (penalty * failBoost).toInt() + if (ratio > 1.2) 60 else 0
            }
            seqPerItemMs = (seqPerItemMs + delta.coerceIn(-280, 420)).coerceIn(950, 3400)
        } else {
            val pace = (duration.toDouble() / max(1, targets.size)).toInt().coerceIn(400, 8000)
            pazarAvgRt = if (pazarAvgRt <= 0) pace else (pazarAvgRt * 0.6 + pace * 0.4).toInt()
            val blended = (pace * 0.65 + pazarAvgRt * 0.35).toInt()
            val expected = if (ruleType == "reverse") 2400 else if (ruleType == "forward") 2000 else 1700
            val delta = if (perfect) {
                when {
                    blended <= expected * 0.75 -> -420 - if (successStreak >= 2) 120 else 0
                    blended <= expected * 1.15 -> -260 - if (successStreak >= 2) 60 else 0
                    else -> -100
                }
            } else {
                if (failStreak >= 2 || blended > expected * 1.15) 550 else 350
            }
            memorizationMs = (memorizationMs + delta).coerceIn(2000, 9000)
        }

        if (perfect) {
            if (successStreak >= 2) { level += 1; successStreak = 0 }
            resultMessage = if (successStreak == 0) "Tebrikler! Seviye " + level + " açıldı." else "Mükemmel! Hepsini doğru hatırladınız."
            speak("Harika! Tüm nesneleri doğru hatırladınız.")
        } else {
            if (failStreak >= 2 && level > 1) { level -= 1; failStreak = 0 }
            resultMessage = "Tur tamamlandı. Bir sonraki turda tekrar deneyelim."
        }
        recordRound(perfect, duration)
        onComplete(if (perfect) targets.size else (targets.size - mistakes).coerceAtLeast(0), targets.size)
        instruction = resultMessage
        phase = ZPhase.RESULT
        saveProgress()
    }

    fun startRound() {
        haptic()
        roundToken += 1
        mistakes = 0
        pazarMistakes = 0
        stepMistakes = 0
        pazarHintUsed = false
        selectedIds = emptySet()
        selectedOrder = emptyList()
        revealedSpatialCells = emptySet()
        ruleBadge = ""
        resultMessage = ""
        feedbackStates = emptyMap()
        hintedItemId = null
        spatialStepMistakes = 0
        spatialWrongCell = -1
        spatialHintCell = -1
        speedCenterFeedback = emptyMap()
        speedCenterMistakes = 0
        speedCenterHint = false
        speedCenterConfirmed = false
        speedFinalSuccess = false
        speedWrongCell = -1
        speedCorrectCell = -1
        speedLocationMistakes = 0
        speedHintCell = -1
        when (mode) {
            ZMode.LIST -> {
                if (roundsSinceDelayed >= 3 && targets.isNotEmpty()) {
                    delayedTarget = targets.random()
                    delayedOptions = (listOf(delayedTarget!!) + ZItems.filter { it.id != delayedTarget!!.id }.shuffled().take(5)).shuffled()
                    roundsSinceDelayed = 0
                    phase = ZPhase.DELAYED
                    ruleBadge = "🧠 UZUN SÜRELİ HAFIZA KONTROLÜ"
                    instruction = "Az önceki turlardan gösterdiğimiz nesnelerden hangisi vardı?"
                    saveProgress()
                    return
                }
                val targetCount = min(6, 2 + floor((level - 1) / 2.0).toInt())
                val gridCount = min(12, max(6, targetCount * 2 + 2))
                ruleType = when {
                    level >= 7 && Random.nextFloat() < 0.45f -> "reverse"
                    level >= 4 -> "forward"
                    else -> "normal"
                }
                sequentialRound = ruleType != "normal" && level >= 5
                val candidates = ZItems.shuffled()
                targets = candidates.take(targetCount)
                expectedOrder = if (ruleType == "reverse") targets.reversed() else targets
                val distractors = ZItems.filterNot { item -> targets.any { it.id == item.id } }
                val chosenDistractors = if (level >= 3) {
                    val targetCats = targets.map { it.category }.toSet()
                    distractors.filter { it.category in targetCats }.shuffled().take(gridCount - targetCount) +
                        distractors.filter { it.category !in targetCats }.shuffled().take(max(0, gridCount - targetCount))
                } else distractors.shuffled().take(gridCount - targetCount)
                boardItems = (targets + chosenDistractors).distinctBy { it.id }.take(gridCount).shuffled()
                roundsSinceDelayed += 1
                ruleBadge = when (ruleType) {
                    "reverse" -> "🔄 TERS SIRA: Sondan Başa Seçilecek"
                    "forward" -> "➡️ SIRALI HATIRLAMA: Gördüğünüz Sırayla"
                    else -> ""
                }
                val countDescription = targetCount.toString() + " nesne"
                instruction = "Kuralı okuyun ve hazırlanın..."
                countdown = 4
                phase = ZPhase.COUNTDOWN
                saveProgress()
            }
            ZMode.SPEED -> {
                speedPair = ZSpeedPairs.random()
                speedCenter = speedPair.random()
                speedCorner = listOf(0,1,2,3,5,6,7,8).random()
                speedHadMistake = false
                speedFlashVisible = false
                countdown = 4
                instruction = "Hazırlanın. Birazdan merkezdeki nesne ve ayçiçeği gösterilecek."
                phase = ZPhase.COUNTDOWN
            }
            ZMode.SPATIAL -> {
                spatialCount = min(6, 3 + floor((spatialLevel - 1) / 2.0).toInt())
                val chosen = ZItems.shuffled().take(spatialCount)
                spatialTargets = (0..8).shuffled().take(spatialCount).zip(chosen).map { ZSpatialTarget(it.first, it.second) }
                spatialQueue = spatialTargets.shuffled()
                spatialIndex = 0
                spatialHadMistake = false
                ruleBadge = "🧭 NESNE + KONUM EŞLEŞTİRME"
                instruction = "Mekân Hafızası başlıyor. Nesnelerin yerlerini aklınızda tutun."
                countdown = 4
                phase = ZPhase.COUNTDOWN
            }
        }
    }

    fun chooseListItem(item: ZItem) {
        if (phase != ZPhase.LIST_BOARD || item.id in selectedIds) return
        val orderedMode = ruleType == "forward" || ruleType == "reverse"
        val correct = if (orderedMode) {
            expectedOrder.getOrNull(selectedOrder.size)?.id == item.id
        } else targets.any { it.id == item.id }
        if (correct) {
            haptic(true)
            feedbackStates = feedbackStates + (item.id to ZFeedback.CORRECT)
            selectedIds = selectedIds + item.id
            selectedOrder = selectedOrder + item.id
            stepMistakes = 0
            hintedItemId = null
            instruction = if (orderedMode) {
                "Harika! " + (selectedOrder.size + 1) + ". sıradaki nesneyi seçin (" + selectedOrder.size + "/" + targets.size + ")"
            } else {
                "Çok güzel! Kalan " + (targets.size - selectedOrder.size) + " nesneyi seçin."
            }
            if (selectedOrder.size >= targets.size) coroutineScope.launch { delay(520); finishListRound() }
        } else {
            haptic(false)
            feedbackStates = feedbackStates + (item.id to ZFeedback.WRONG)
            coroutineScope.launch {
                delay(800)
                if (feedbackStates[item.id] == ZFeedback.WRONG) {
                    feedbackStates = feedbackStates - item.id
                }
            }
            mistakes += 1
            pazarMistakes += 1
            stepMistakes += 1
            if (stepMistakes >= 2) {
                pazarHintUsed = true
                val expected = if (orderedMode) expectedOrder.getOrNull(selectedOrder.size)
                    else targets.firstOrNull { it.id !in selectedIds }
                hintedItemId = expected?.id
                instruction = "İpucu: Altın çerçeveli karta dokunun" +
                    (expected?.let { " — " + it.name } ?: "")
            } else {
                instruction = when (ruleType) {
                    "reverse" -> "Sondan başa gidiyoruz. " + (selectedOrder.size + 1) + ". sıradaki nesneyi deneyin."
                    "forward" -> "Sıraya dikkat edelim. " + (selectedOrder.size + 1) + ". nesneyi deneyin."
                    else -> "Bu nesne listede yoktu. Tekrar deneyelim."
                }
            }
        }
    }

    fun chooseDelayed(item: ZItem) {
        val correct = item.id == delayedTarget?.id
        haptic(correct)
        feedbackStates = mapOf(item.id to if (correct) ZFeedback.CORRECT else ZFeedback.WRONG)
        delayedTotal += 1
        if (correct) delayedCorrect += 1
        instruction = if (correct) "Harika hafıza! " + item.name + " gerçekten listedeydi." else "Bu nesne önceki listede değildi."
        resultMessage = if (correct) "Gecikmeli hatırlama doğru." else "Gecikmeli hatırlama tamamlandı."
        phase = ZPhase.RESULT
        saveProgress()
    }

    fun finishSpatial() {
        val duration = (System.currentTimeMillis() - roundStart).coerceAtLeast(0L)
        val count = spatialTargets.size
        val perfect = !spatialHadMistake
        val pace = (duration.toDouble() / max(1, count)).toInt().coerceIn(400, 8000)
        spatialAvgRt = if (spatialAvgRt <= 0) pace else (spatialAvgRt * 0.6 + pace * 0.4).toInt()
        val blended = (pace * 0.65 + spatialAvgRt * 0.35).toInt()
        val delta = if (perfect) {
            when {
                blended <= 1900 * 0.75 -> -400 - if (spatialSuccessStreak >= 2) 120 else 0
                blended <= 1900 * 1.15 -> -240 - if (spatialSuccessStreak >= 2) 60 else 0
                else -> -100
            }
        } else {
            if (spatialFailStreak >= 2 || blended > 1900 * 1.15) 550 else 350
        }
        spatialMs = (spatialMs + delta).coerceIn(2000, 9000)
        if (perfect) {
            spatialMaxItems = max(spatialMaxItems, count)
            spatialSuccessStreak += 1
            spatialFailStreak = 0
            if (spatialSuccessStreak >= 2) { spatialLevel += 1; spatialSuccessStreak = 0 }
            resultMessage = if (spatialSuccessStreak == 0) "Tebrikler! Mekân seviyesi " + spatialLevel + " açıldı." else "Harika uzamsal hafıza! Tüm yerleri hatasız bildiniz."
        } else {
            spatialFailStreak += 1
            spatialSuccessStreak = 0
            if (spatialFailStreak >= 2 && spatialLevel > 1) { spatialLevel -= 1; spatialFailStreak = 0 }
            resultMessage = "Tur tamamlandı. Bir sonraki mekân turunda tekrar deneyelim."
        }
        lastDuration = duration
        recordRound(perfect, duration)
        onComplete(if (perfect) count else (count - mistakes).coerceAtLeast(0), count)
        phase = ZPhase.RESULT
        instruction = resultMessage
        saveProgress()
    }

    fun chooseSpatialCell(cell: Int) {
        if (phase != ZPhase.SPATIAL_ASK) return
        val target = spatialQueue.getOrNull(spatialIndex) ?: return
        if (cell == target.cell) {
            haptic(true)
            spatialWrongCell = -1
            spatialHintCell = -1
            spatialStepMistakes = 0
            revealedSpatialCells = revealedSpatialCells + cell
            spatialIndex += 1
            if (spatialIndex >= spatialQueue.size) coroutineScope.launch { delay(520); finishSpatial() }
            else {
                val next = spatialQueue[spatialIndex]
                instruction = next.item.name + " hangi karedeydi? Dokunun."
            }
        } else {
            haptic(false)
            spatialHadMistake = true
            mistakes += 1
            spatialStepMistakes += 1
            spatialWrongCell = cell
            coroutineScope.launch { delay(850); if (spatialWrongCell == cell) spatialWrongCell = -1 }
            if (spatialStepMistakes >= 2) {
                spatialHintCell = target.cell
                instruction = "İpucu: Altın çerçeveli kareyi seçin."
            }
            val occupied = spatialTargets.firstOrNull { it.cell == cell }
            if (spatialStepMistakes < 2) instruction = if (occupied != null) {
                "Orada " + occupied.item.name + " vardı. Biz " + target.item.name + " nesnesini arıyoruz."
            } else {
                "Bu kare boştu. " + target.item.name + " başka bir karedeydi."
            }
        }
    }

    fun chooseSpeedCenter(item: ZItem) {
        if (phase != ZPhase.SPEED_CENTER) return
        if (item.id == speedCenter.id) {
            haptic(true)
            speedCenterFeedback = speedCenterFeedback + (item.id to ZFeedback.CORRECT)
            speedCenterConfirmed = true
            instruction = "2. Adım: Ayçiçeği (🌻) nerede belirdi?"
            coroutineScope.launch { delay(420); phase = ZPhase.SPEED_LOCATION }
        } else {
            haptic(false)
            speedCenterFeedback = speedCenterFeedback + (item.id to ZFeedback.WRONG)
            coroutineScope.launch { delay(850); if (speedCenterFeedback[item.id] == ZFeedback.WRONG) speedCenterFeedback = speedCenterFeedback - item.id }
            speedCenterMistakes += 1
            speedHadMistake = true
            mistakes += 1
            if (speedCenterMistakes >= 2) {
                speedCenterHint = true
                instruction = "İpucu: Doğru nesne altın çerçeveyle gösterildi."
            } else instruction = "Diğer seçenekti, tekrar deneyin."
        }
    }

    fun chooseSpeedCell(cell: Int) {
        if (phase != ZPhase.SPEED_LOCATION) return
        if (cell == speedCorner) {
            haptic(true)
            speedWrongCell = -1
            speedCorrectCell = cell
            speedFinalSuccess = true
            val duration = (System.currentTimeMillis() - roundStart).coerceAtLeast(0L)
            val perfect = !speedHadMistake
            if (perfect) {
                speedSuccessStreak += 1
                speedFailStreak = 0
                if (speedSuccessStreak >= 2) {
                    flashMs = max(250, flashMs - 120)
                    bestFlashMs = min(bestFlashMs, flashMs)
                    speedSuccessStreak = 0
                    resultMessage = "Süper hız! Gösterim süresi " + String.format("%.2f", flashMs / 1000.0) + " sn oldu."
                } else resultMessage = "Harika odaklanma! İkisini de doğru hatırladınız."
            } else {
                speedFailStreak += 1
                speedSuccessStreak = 0
                if (speedFailStreak >= 2) {
                    flashMs = min(1500, flashMs + 150)
                    speedFailStreak = 0
                }
                resultMessage = "Güzel! Bir sonraki turda yeniden deneyelim."
            }
            lastDuration = duration
            recordRound(perfect, duration)
            onComplete(if (perfect) 2 else 1, 2)
            instruction = resultMessage
            coroutineScope.launch { delay(520); phase = ZPhase.RESULT }
            saveProgress()
        } else {
            haptic(false)
            speedHadMistake = true
            mistakes += 1
            speedWrongCell = cell
            coroutineScope.launch { delay(850); if (speedWrongCell == cell) speedWrongCell = -1 }
            speedLocationMistakes += 1
            if (speedLocationMistakes >= 2) {
                speedHintCell = speedCorner
                instruction = "İpucu: Ayçiçeğinin olduğu kare altın çerçeveyle gösterildi."
            } else instruction = "Bu kare değildi. Ayçiçeğinin yerini tekrar düşünün."
        }
    }

    LaunchedEffect(mode) {
        phase = ZPhase.READY
        ruleBadge = ""
        instruction = when (mode) {
            ZMode.LIST -> "Gösterilen nesneleri aklınızda tutun ve seçin."
            ZMode.SPEED -> "Ortadaki işarete ve yanıp sönen noktaya odaklanın."
            ZMode.SPATIAL -> "Nesnelerin hangi karede durduğunu ezberleyin."
        }
        roundsSinceDelayed = 0
        saveProgress()
    }

    LaunchedEffect(phase, roundToken) {
        when (phase) {
            ZPhase.COUNTDOWN -> {
                val title = if (mode == ZMode.SPATIAL) "🧭 Mekân Hafızası Başlıyor" else "🛒 Liste Hafızası Başlıyor"
                for (number in 4 downTo 1) {
                    countdown = number
                    delay(1000)
                }
                phase = when (mode) {
                    ZMode.LIST -> if (sequentialRound) ZPhase.SEQUENTIAL_FLASH else ZPhase.LIST_MEMORIZE
                    ZMode.SPATIAL -> ZPhase.SPATIAL_SHOW
                    else -> ZPhase.SPEED_WAIT
                }
                if (mode == ZMode.LIST) instruction = "Birazdan " + targets.size + " nesne gösterilecek. Hepsini aklınızda tutun."
            }
            ZPhase.LIST_MEMORIZE -> {
                delay(zEffectiveListMs(memorizationMs, targets.size, ruleType).toLong())
                roundStart = System.currentTimeMillis()
                phase = ZPhase.LIST_BOARD
                instruction = if (ruleType == "reverse") "Gördüklerinizi SONDAN BAŞA seçin (0/" + targets.size + ")."
                    else if (ruleType == "forward") "Gördüklerinizi BAŞTAN SONA seçin (0/" + targets.size + ")."
                    else "Az önce gördüğünüz " + targets.size + " nesneyi seçin."
            }
            ZPhase.SEQUENTIAL_FLASH -> {
                val schedule = zSequentialSchedule(targets, seqPerItemMs, ruleType == "reverse")
                for (index in targets.indices) {
                    seqPosition = index
                    activeFlashItem = targets[index]
                    delay(schedule[index].itemMs.toLong())
                    activeFlashItem = null
                    delay(schedule[index].gapMs.toLong())
                }
                roundStart = System.currentTimeMillis()
                phase = ZPhase.LIST_BOARD
                instruction = if (ruleType == "reverse") "Gördüklerinizi SONDAN BAŞA seçin (0/" + targets.size + ")."
                    else "Gördüklerinizi BAŞTAN SONA seçin (0/" + targets.size + ")."
            }
            ZPhase.SPEED_WAIT -> {
                delay(900)
                speedFlashVisible = true
                phase = ZPhase.SPEED_FLASH
            }
            ZPhase.SPEED_FLASH -> {
                delay(flashMs.toLong())
                speedFlashVisible = false
                roundStart = System.currentTimeMillis()
                phase = ZPhase.SPEED_CENTER
                instruction = "1. Adım: Ortada hangi nesne belirdi?"
            }
            ZPhase.SPATIAL_SHOW -> {
                delay(zEffectiveSpatialMs(spatialMs, spatialCount).toLong())
                roundStart = System.currentTimeMillis()
                spatialIndex = 0
                phase = ZPhase.SPATIAL_ASK
                instruction = (spatialQueue.firstOrNull()?.item?.name ?: "Nesne") + " hangi karedeydi? Dokunun."
            }
            else -> Unit
        }
    }

    val textSize = if (largeText) 21.sp else 18.sp
    val activeDisplayDuration = when (phase) {
        ZPhase.LIST_MEMORIZE -> zEffectiveListMs(memorizationMs, targets.size, ruleType)
        ZPhase.SEQUENTIAL_FLASH -> if (activeFlashItem != null && seqPosition in targets.indices)
            zSequentialSchedule(targets, seqPerItemMs, ruleType == "reverse")[seqPosition].itemMs else 0
        ZPhase.SPATIAL_SHOW -> zEffectiveSpatialMs(spatialMs, spatialCount)
        ZPhase.SPEED_FLASH -> flashMs
        else -> 0
    }
    LaunchedEffect(phase, roundToken, seqPosition, activeFlashItem, activeDisplayDuration) {
        if (activeDisplayDuration <= 0) {
            displayProgress = 0f
        } else {
            val startedAt = System.currentTimeMillis()
            displayProgress = 1f
            while (true) {
                val elapsed = System.currentTimeMillis() - startedAt
                displayProgress = (1f - elapsed.toFloat() / activeDisplayDuration).coerceIn(0f, 1f)
                if (elapsed >= activeDisplayDuration) break
                delay(30)
            }
            displayProgress = 0f
        }
    }

    Column(
        Modifier.fillMaxSize().background(ZBg).verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Geri", color = ZMuted, fontSize = 16.sp) }
            Spacer(Modifier.weight(1f))
            Text("ZİHİN EGZERSİZİ", color = ZMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { reportOpen = true }) { Text("Rapor", color = ZYellow, fontSize = 15.sp) }
        }
        Row(
            Modifier.fillMaxWidth().background(ZPanelDeep, RoundedCornerShape(16.dp)).border(1.dp, ZBorder, RoundedCornerShape(16.dp)).padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            ZMode.values().forEach { tab ->
                val selected = mode == tab
                Box(
                    Modifier.weight(1f).background(if (selected) ZYellow else Color.Transparent, RoundedCornerShape(11.dp))
                        .clickable {
                            haptic()
                            mode = tab
                            roundToken += 1
                            phase = ZPhase.READY
                            selectedIds = emptySet()
                            ruleBadge = ""
                        }.padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(tab.title, color = if (selected) ZPanelDeep else ZMuted, fontWeight = FontWeight.Bold, fontSize = if (largeText) 14.sp else 12.sp, textAlign = TextAlign.Center)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            val stat = when (mode) {
                ZMode.LIST -> "Seviye: " + level
                ZMode.SPEED -> "Hız: " + String.format("%.2f", flashMs / 1000.0) + " sn"
                ZMode.SPATIAL -> "Mekân Sv: " + spatialLevel + " (" + spatialCount + " konum)"
            }
            Text(stat, color = ZMuted, fontSize = 15.sp)
            Text("Bugün: " + todayRounds + " Tur", color = ZMuted, fontSize = 15.sp)
        }
        if (ruleBadge.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(ruleBadge, color = ZPurple, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                modifier = Modifier.background(ZPurple.copy(alpha = 0.12f), RoundedCornerShape(20.dp)).border(1.dp, ZPurple, RoundedCornerShape(20.dp)).padding(horizontal = 14.dp, vertical = 7.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(instruction, color = ZYellow, fontWeight = FontWeight.Bold, fontSize = textSize, textAlign = TextAlign.Center, lineHeight = 27.sp)
        Spacer(Modifier.height(14.dp))

        when (phase) {
            ZPhase.READY -> {
                Text(
                    when (mode) {
                        ZMode.LIST -> "Birazdan nesneler gösterilecek. Listenin tamamını hatırlayın; bazı seviyelerde sıra da önemlidir."
                        ZMode.SPEED -> "Ortadaki nesne ile ayçiçeğinin konumunu birlikte hatırlayın. Önce merkezdeki nesne, sonra ayçiçeğinin yeri sorulacak."
                        ZMode.SPATIAL -> "3×3 alanda görünen nesnelerin yerlerini ezberleyin. Ardından her nesne için doğru kareyi seçin."
                    },
                    color = ZMuted, fontSize = textSize, textAlign = TextAlign.Center, lineHeight = 25.sp
                )
                Spacer(Modifier.height(20.dp))
                ZPrimaryButton("Oyuna Başla", largeText) { startRound() }
            }
            ZPhase.COUNTDOWN -> {
                ZPanelCard {
                    Text(
                        when (mode) {
                            ZMode.SPATIAL -> "🧭 Mekân Hafızası"
                            ZMode.SPEED -> "⚡ 9 Nokta"
                            else -> "🛒 Liste Hafızası"
                        },
                        color = ZYellow, fontWeight = FontWeight.Bold, fontSize = 20.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    val countDescription = when (mode) {
                        ZMode.SPATIAL -> spatialCount.toString() + " nesnenin yerleri"
                        ZMode.SPEED -> "merkez nesnesi ve ayçiçeğinin yeri"
                        else -> targets.size.toString() + " nesne"
                    }
                    Text("Hazırlanın. Birazdan " + countDescription + " gösterilecek.", color = ZText, fontSize = textSize, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(18.dp))
                    Box(Modifier.size(88.dp).background(ZYellow.copy(alpha = 0.15f), RoundedCornerShape(50)).border(3.dp, ZYellow, RoundedCornerShape(50)), contentAlignment = Alignment.Center) {
                        Text(countdown.toString(), fontSize = 42.sp, color = ZYellow, fontWeight = FontWeight.Black)
                    }
                }
            }
            ZPhase.LIST_MEMORIZE -> {
                ZGrid(items = targets, columns = 2, largeText = largeText, onClick = {})
                Spacer(Modifier.height(12.dp))
                Text("Ezberleme süresi", color = ZMuted, fontSize = 14.sp)
            }
            ZPhase.SEQUENTIAL_FLASH -> {
                ZPanelCard {
                    Text((seqPosition + 1).toString() + " / " + targets.size + ". Nesne", color = ZPurple, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(16.dp))
                    Text(activeFlashItem?.emoji ?: " ", fontSize = 66.sp)
                    Text(activeFlashItem?.name ?: " ", color = ZText, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("Sırayı aklınızda tutun.", color = ZMuted, fontSize = 15.sp)
                }
            }
            ZPhase.LIST_BOARD -> {
                if (ruleType != "normal") {
                    Text("Seçim: " + selectedOrder.size + " / " + targets.size, color = ZPurple, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                }
                ZGrid(
                    items = boardItems, columns = 3, largeText = largeText,
                    selectedIds = selectedIds, feedbackStates = feedbackStates,
                    selectedOrder = selectedOrder, orderedMode = ruleType != "normal",
                    hintedItemId = hintedItemId
                ) { chooseListItem(it) }
            }
            ZPhase.DELAYED -> {
                Text("Önceki turlarda gördüğünüz nesneyi seçin.", color = ZMuted, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                ZGrid(items = delayedOptions, columns = 2, largeText = largeText, feedbackStates = feedbackStates) { chooseDelayed(it) }
            }
            ZPhase.SPEED_WAIT, ZPhase.SPEED_FLASH, ZPhase.SPEED_CENTER, ZPhase.SPEED_LOCATION -> {
                ZSpeedArena(
                    centerItem = if (speedFlashVisible || phase == ZPhase.SPEED_CENTER || phase == ZPhase.SPEED_LOCATION || phase == ZPhase.RESULT) speedCenter else null,
                    cornerIndex = if (speedFlashVisible) speedCorner else -1,
                    showQuestions = phase == ZPhase.SPEED_LOCATION,
                    wrongCell = speedWrongCell,
                    correctCell = speedCorrectCell,
                    hintCell = speedHintCell,
                    centerConfirmed = speedCenterConfirmed,
                    finalSuccess = speedFinalSuccess,
                    onCellClick = { chooseSpeedCell(it) },
                    largeText = largeText
                )
                if (phase == ZPhase.SPEED_CENTER || phase == ZPhase.SPEED_LOCATION) {
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        speedPair.forEach { item ->
                            ZItemChoice(
                                item, false, largeText, Modifier.weight(1f),
                                feedback = speedCenterFeedback[item.id],
                                hinted = speedCenterHint && item.id == speedCenter.id
                            ) { chooseSpeedCenter(item) }
                        }
                    }
                }
            }
            ZPhase.SPATIAL_SHOW, ZPhase.SPATIAL_ASK -> {
                if (phase == ZPhase.SPATIAL_ASK) {
                    val current = spatialQueue.getOrNull(spatialIndex)
                    if (current != null) {
                        Text("YERİNİ GÖSTERİN: " + current.item.emoji + " " + current.item.name + "    " + (spatialIndex + 1) + " / " + spatialQueue.size,
                            color = ZBlue, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, fontSize = textSize)
                        Spacer(Modifier.height(10.dp))
                    }
                }
                ZSpatialGrid(
                    targets = spatialTargets,
                    reveal = phase == ZPhase.SPATIAL_SHOW,
                    revealed = revealedSpatialCells,
                    askMode = phase == ZPhase.SPATIAL_ASK,
                    largeText = largeText,
                    wrongCell = spatialWrongCell,
                    hintCell = spatialHintCell,
                    onCellClick = { chooseSpatialCell(it) }
                )
            }
            ZPhase.RESULT -> {
                ZPanelCard {
                    Text("Tur tamamlandı", fontSize = 23.sp, color = ZText, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Text(resultMessage, color = ZMuted, fontSize = textSize, textAlign = TextAlign.Center)
                    if (lastDuration > 0) {
                        Spacer(Modifier.height(12.dp))
                        Text("Yanıt süresi: " + String.format("%.1f", lastDuration / 1000.0) + " sn", color = ZYellow, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                    if (mode == ZMode.LIST) Text("Bellek süresi: " + String.format("%.2f", memorizationMs / 1000.0) + " sn", color = ZMuted, fontSize = 14.sp)
                    if (mode == ZMode.SPEED) Text("Gösterim: " + String.format("%.2f", flashMs / 1000.0) + " sn • En iyi: " + String.format("%.2f", bestFlashMs / 1000.0) + " sn", color = ZMuted, fontSize = 14.sp)
                    if (mode == ZMode.SPATIAL) Text("Mekân ezberleme: " + String.format("%.2f", spatialMs / 1000.0) + " sn", color = ZMuted, fontSize = 14.sp)
                }
                Spacer(Modifier.height(14.dp))
                ZPrimaryButton(if (mode == ZMode.LIST && roundsSinceDelayed >= 3) "Gecikmeli Hafıza Kontrolü" else "Sonraki Tur", largeText) { startRound() }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp), border = androidx.compose.foundation.BorderStroke(1.dp, ZBorder)) { Text("Ana ekrana dön", color = ZMuted) }
            }
        }

        if (activeDisplayDuration > 0) {
            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { displayProgress },
                modifier = Modifier.fillMaxWidth().height(5.dp),
                color = when (mode) {
                    ZMode.SPATIAL -> ZBlue
                    ZMode.SPEED -> ZYellow
                    else -> ZPurple
                },
                trackColor = ZBorder
            )
            Text(
                "Ekran gösterim süresi: " +
                    String.format("%.1f", activeDisplayDuration * displayProgress / 1000.0) + " sn",
                color = ZMuted, fontSize = 13.sp
            )
        }

        if (phase != ZPhase.RESULT && phase != ZPhase.READY) {
            Spacer(Modifier.height(18.dp))
            Text("Kendi hızınızda ilerleyin.", color = ZMuted, fontSize = 13.sp)
        }
        Spacer(Modifier.height(24.dp))
    }

    if (reportOpen) {
        val last7Start = LocalDate.now().minusDays(6)
        val prev7Start = LocalDate.now().minusDays(13)
        var last7Rounds = 0
        var last7Perfect = 0
        var last7Rt = 0L
        var prev7Rounds = 0
        var prev7Perfect = 0
        val iterator = logs.keys()
        while (iterator.hasNext()) {
            val date = iterator.next()
            val day = runCatching { LocalDate.parse(date) }.getOrNull() ?: continue
            val entry = logs.optJSONObject(date) ?: continue
            if (!day.isBefore(last7Start) && !day.isAfter(LocalDate.now())) {
                last7Rounds += entry.optInt("rounds", 0)
                last7Perfect += entry.optInt("perfect", 0)
                last7Rt += entry.optLong("totalRtMs", 0L)
            } else if (!day.isBefore(prev7Start) && day.isBefore(last7Start)) {
                prev7Rounds += entry.optInt("rounds", 0)
                prev7Perfect += entry.optInt("perfect", 0)
            }
        }
        val acc7 = if (last7Rounds == 0) 0 else last7Perfect * 100 / last7Rounds
        val accPrev = if (prev7Rounds == 0) null else prev7Perfect * 100 / prev7Rounds
        val delayedRate = if (delayedTotal == 0) 0 else delayedCorrect * 100 / delayedTotal
        AlertDialog(
            onDismissRequest = { reportOpen = false },
            containerColor = ZPanel,
            title = { Text("Bilişsel Takip ve Trend", color = ZYellow, fontWeight = FontWeight.Bold) },
            text = {
                Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                    ZReportRow("Genel tur / doğru tur", "$totalRounds / $successfulRounds")
                    ZReportRow("Bellek kapasite eşiği", "$maxSpan nesne • Seviye $level")
                    ZReportRow("Uzamsal hafıza eşiği", "$spatialMaxItems konum • Seviye $spatialLevel")
                    ZReportRow("Aktif ezberleme süreleri", "Liste " + String.format("%.2f", memorizationMs / 1000.0) + " sn • Tek tek " + String.format("%.2f", seqPerItemMs / 1000.0) + " sn • Mekân " + String.format("%.2f", spatialMs / 1000.0) + " sn")
                    ZReportRow("Görsel işlem hızı (en iyi)", String.format("%.2f", bestFlashMs / 1000.0) + " sn")
                    ZReportRow("Son 7 gün doğruluk", "%$acc7")
                    ZReportRow("Önceki 7 gün doğruluk", if (accPrev == null) "Veri yok" else "%$accPrev")
                    ZReportRow("Son 7 gün ortalama yanıt", if (last7Rounds == 0) "0.0 sn" else String.format("%.1f", last7Rt / last7Rounds / 1000.0) + " sn")
                    ZReportRow("Gecikmeli hatırlama", "%$delayedRate ($delayedCorrect/$delayedTotal)")
                    ZReportRow("Bugünkü egzersiz", "$todayRounds tur • $todayPerfect kusursuz")
                }
            },
            confirmButton = { TextButton(onClick = { reportOpen = false }) { Text("Kapat", color = ZYellow) } }
        )
    }
}

@Composable
private fun ZPanelCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(ZPanel, RoundedCornerShape(22.dp)).border(2.dp, ZBorder, RoundedCornerShape(22.dp)).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}
@Composable
private fun ZPrimaryButton(text: String, largeText: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = if (largeText) 68.dp else 60.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ZYellow, contentColor = ZPanelDeep),
        shape = RoundedCornerShape(16.dp)) {
        Text(text, color = ZPanelDeep, fontSize = if (largeText) 21.sp else 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}
@Composable
private fun ZItemChoice(
    item: ZItem, selected: Boolean, largeText: Boolean, modifier: Modifier = Modifier,
    feedback: ZFeedback? = null, hinted: Boolean = false,
    sequenceNumber: Int? = null, orderedMode: Boolean = false, onClick: () -> Unit
) {
    val pulse = rememberInfiniteTransition(label = "hintPulse").animateFloat(initialValue = 2f, targetValue = 5f, animationSpec = infiniteRepeatable(tween(620, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "hintBorder").value
    val statusColor = when (feedback) {
        ZFeedback.CORRECT -> if (orderedMode) ZBlue else ZGreen
        ZFeedback.WRONG -> Color(0xFFB45309)
        null -> if (selected) ZYellow else ZPanel
    }
    val borderColor = when {
        hinted -> ZYellow
        feedback == ZFeedback.CORRECT -> if (orderedMode) ZBlue else ZGreen
        feedback == ZFeedback.WRONG -> Color(0xFFFB923C)
        selected -> ZYellow
        else -> ZBorder
    }
    Column(
        modifier.background(
            if (feedback == null && !selected) ZPanel else statusColor.copy(alpha = if (feedback == ZFeedback.CORRECT) 0.38f else 0.30f),
            RoundedCornerShape(16.dp)
        )
            .border(if (hinted) pulse.dp else if (feedback != null || selected) 2.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (sequenceNumber != null && orderedMode) Text(sequenceNumber.toString(), color = ZBlue, fontWeight = FontWeight.Black, fontSize = 13.sp)
        Text(item.emoji, fontSize = if (largeText) 40.sp else 34.sp)
        Spacer(Modifier.height(4.dp))
        Text(item.name, color = ZText, fontWeight = FontWeight.Bold, fontSize = if (largeText) 17.sp else 14.sp, textAlign = TextAlign.Center)
    }
}
@Composable
private fun ZGrid(
    items: List<ZItem>, columns: Int, largeText: Boolean,
    selectedIds: Set<String> = emptySet(),
    feedbackStates: Map<String, ZFeedback> = emptyMap(),
    selectedOrder: List<String> = emptyList(), orderedMode: Boolean = false,
    hintedItemId: String? = null,
    onClick: (ZItem) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        items.chunked(columns).forEach { rowItems ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                rowItems.forEach { item ->
                    ZItemChoice(
                        item, item.id in selectedIds, largeText, Modifier.weight(1f),
                        feedback = feedbackStates[item.id], hinted = item.id == hintedItemId,
                        sequenceNumber = selectedOrder.indexOf(item.id).takeIf { it >= 0 }?.plus(1),
                        orderedMode = orderedMode
                    ) { onClick(item) }
                }
                repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
@Composable
private fun ZSpatialGrid(
    targets: List<ZSpatialTarget>, reveal: Boolean, revealed: Set<Int>, askMode: Boolean,
    largeText: Boolean, wrongCell: Int = -1, hintCell: Int = -1, onCellClick: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        for (row in 0..2) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                for (column in 0..2) {
                    val cell = row * 3 + column
                    val item = targets.firstOrNull { it.cell == cell }?.item
                    val showItem = reveal && item != null || cell in revealed
                    val cellColor = when {
                        cell == wrongCell -> Color(0xFFB45309)
                        cell == hintCell -> ZYellow
                        showItem -> ZGreen
                        else -> ZBorder
                    }
                    Box(
                        Modifier.weight(1f).height(if (largeText) 105.dp else 90.dp)
                            .background(
                                if (cell == wrongCell) Color(0xFFB45309).copy(alpha = 0.32f)
                                else if (cell in revealed) ZGreen.copy(alpha = 0.34f)
                                else if (cell == hintCell) ZYellow.copy(alpha = 0.18f)
                                else if (showItem) ZGreen.copy(alpha = 0.22f) else ZPanelDeep,
                                RoundedCornerShape(16.dp)
                            )
                            .border(if (cell == hintCell) 2.dp + (rememberInfiniteTransition(label = "spatialHint").animateFloat(2f, 5f, infiniteRepeatable(tween(620), RepeatMode.Reverse), label = "spatialPulse").value).dp else 2.dp, if (cell == wrongCell) Color(0xFFFB923C) else cellColor, RoundedCornerShape(16.dp))
                            .clickable(enabled = askMode) { onCellClick(cell) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (showItem && item != null) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(item.emoji, fontSize = 32.sp)
                                Text(item.name, color = ZText, fontSize = if (largeText) 13.sp else 11.sp, textAlign = TextAlign.Center)
                            }
                        } else Text(if (askMode) "?" else " ", color = ZMuted, fontSize = 28.sp)
                    }
                }
            }
        }
    }
}
@Composable
private fun ZSpeedArena(
    centerItem: ZItem?, cornerIndex: Int, showQuestions: Boolean,
    wrongCell: Int = -1, correctCell: Int = -1, hintCell: Int = -1,
    centerConfirmed: Boolean = false, finalSuccess: Boolean = false,
    onCellClick: (Int) -> Unit, largeText: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (row in 0..2) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (column in 0..2) {
                    val cell = row * 3 + column
                    val isCenter = cell == 4
                    val content = if (isCenter && centerItem != null) centerItem.emoji else if (cell == cornerIndex && centerItem != null) "🌻" else if (showQuestions && cell != 4) "?" else if (isCenter) "+" else " "
                    val cellColor = when {
                        cell == wrongCell -> Color(0xFFB45309)
                        cell == correctCell -> ZGreen
                        isCenter && centerConfirmed -> ZGreen
                        cell == hintCell -> ZYellow
                        isCenter -> ZYellow
                        else -> ZBorder
                    }
                    Box(
                        Modifier.weight(1f).height(if (largeText) 88.dp else 76.dp)
                            .background(
                                if (cell == wrongCell) Color(0xFFB45309).copy(alpha = 0.32f)
                                else if (cell == hintCell) ZYellow.copy(alpha = 0.18f)
                                else if (isCenter && centerConfirmed) ZGreen.copy(alpha = 0.38f)
                                else if (isCenter) ZPanel else ZPanelDeep,
                                RoundedCornerShape(14.dp)
                            )
                            .border(if (cell == hintCell) 2.dp + (rememberInfiniteTransition(label = "speedHint").animateFloat(2f, 5f, infiniteRepeatable(tween(620), RepeatMode.Reverse), label = "speedPulse").value).dp else 2.dp, if (cell == wrongCell) Color(0xFFFB923C) else cellColor, RoundedCornerShape(14.dp))
                            .clickable(enabled = showQuestions) { onCellClick(cell) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(content, color = ZText, fontSize = if (content.length > 1) 31.sp else 26.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
@Composable
private fun ZReportRow(label: String, value: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
        Text(label, color = ZMuted, fontSize = 13.sp)
        Text(value, color = ZText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        HorizontalDivider(color = ZBorder)
    }
}
