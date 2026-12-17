package com.beyindostu.app

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.util.Locale

private val DarkBackground = Color(0xFF121826)
private val DarkSurface = Color(0xFF1E293B)
private val Purple = Color(0xFFFBBF24)
private val SoftText = Color(0xFFF8FAFC)
private val MutedText = Color(0xFF94A3B8)

private data class ProgressData(
    val gamesPlayed: Int = 0,
    val points: Int = 0,
    val possiblePoints: Int = 0,
    val recentResults: List<Int> = emptyList(),
    val todayGames: Int = 0
) {
    val accuracy: Int
        get() = if (possiblePoints == 0) 0 else (points * 100 / possiblePoints).coerceIn(0, 100)
}

private enum class Level(val label: String, val itemCount: Int) {
    EASY("Kolay", 3), MEDIUM("Orta", 4), HARD("Zor", 5)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BeyinDostuTheme { BeyinDostuApp() } }
    }
}

@Composable
fun BeyinDostuTheme(content: @Composable () -> Unit) {
    val colors = darkColorScheme(
        primary = Purple, onPrimary = Color(0xFF24143F), secondary = Color(0xFF80CBC4),
        background = DarkBackground, surface = DarkSurface,
        onBackground = SoftText, onSurface = SoftText
    )
    MaterialTheme(colorScheme = colors, typography = Typography(), content = content)
}

@Composable
fun BeyinDostuApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("beyindostu_settings", Context.MODE_PRIVATE) }
    var page by remember { mutableStateOf("home") }
    var selectedGame by remember { mutableStateOf("shopping") }
    var voiceEnabled by remember { mutableStateOf(prefs.getBoolean("voice_enabled", true)) }
    var largeText by remember { mutableStateOf(prefs.getBoolean("large_text", false)) }
    var difficultyMode by remember { mutableStateOf(prefs.getString("difficulty_mode", "auto") ?: "auto") }
    val today = LocalDate.now().toString()

    var progress by remember {
        val savedDate = prefs.getString("today_date", today) ?: today
        val todayCount = if (savedDate == today) prefs.getInt("today_games", 0) else 0
        val recent = (prefs.getString("recent_results", "") ?: "")
            .split(",").mapNotNull { it.toIntOrNull() }.takeLast(10)
        mutableStateOf(
            ProgressData(
                gamesPlayed = prefs.getInt("games_played", 0),
                points = prefs.getInt("points", 0),
                possiblePoints = prefs.getInt("possible_points", 0),
                recentResults = recent,
                todayGames = todayCount
            )
        )
    }

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var ttsReady by remember { mutableStateOf(false) }
    DisposableEffect(context) {
        lateinit var engine: TextToSpeech
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = engine.setLanguage(Locale("tr", "TR"))
                ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
            tts = null
            ttsReady = false
        }
    }

    val speak: (String) -> Unit = { message ->
        if (voiceEnabled && ttsReady) {
            tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "beyindostu_instruction")
        }
    }

    val level = remember(difficultyMode, progress.recentResults) {
        when (difficultyMode) {
            "easy" -> Level.EASY
            "hard" -> Level.HARD
            "medium" -> Level.MEDIUM
            else -> {
                val average = progress.recentResults.takeLast(5).average()
                when {
                    progress.recentResults.size < 3 -> Level.MEDIUM
                    average >= 82.0 -> Level.HARD
                    average < 55.0 -> Level.EASY
                    else -> Level.MEDIUM
                }
            }
        }
    }

    fun savePreferences() {
        prefs.edit()
            .putBoolean("voice_enabled", voiceEnabled)
            .putBoolean("large_text", largeText)
            .putString("difficulty_mode", difficultyMode)
            .apply()
    }

    fun recordGame(score: Int, total: Int) {
        val safeTotal = total.coerceAtLeast(1)
        val safeScore = score.coerceIn(0, safeTotal)
        val percent = safeScore * 100 / safeTotal
        val recent = (progress.recentResults + percent).takeLast(10)
        val savedDate = prefs.getString("today_date", today) ?: today
        val todayCount = if (savedDate == today) prefs.getInt("today_games", 0) + 1 else 1
        val updated = progress.copy(
            gamesPlayed = progress.gamesPlayed + 1,
            points = progress.points + safeScore,
            possiblePoints = progress.possiblePoints + safeTotal,
            recentResults = recent,
            todayGames = todayCount
        )
        progress = updated
        prefs.edit()
            .putInt("games_played", updated.gamesPlayed)
            .putInt("points", updated.points)
            .putInt("possible_points", updated.possiblePoints)
            .putString("recent_results", recent.joinToString(","))
            .putString("today_date", today)
            .putInt("today_games", todayCount)
            .apply()
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        when (page) {
            "progress" -> ProgressScreen(progress, level, largeText, { page = "home" }, speak)
            "settings" -> SettingsScreen(
                voiceEnabled, largeText, difficultyMode, ttsReady,
                { voiceEnabled = it; savePreferences() },
                { largeText = it; savePreferences() },
                { difficultyMode = it; savePreferences() },
                { page = "home" }, speak
            )
            "game" -> if (selectedGame == "shopping" || selectedGame == "ninepoint" || selectedGame == "spatial") {
                ZihinEgzersiziScreen(
                    selectedGame, largeText, { page = "home" },
                    { score, total -> recordGame(score, total) }, speak
                )
            } else {
                GameScreen(
                    selectedGame, level, largeText, { page = "home" },
                    { score, total -> recordGame(score, total) }, speak
                )
            }
            else -> HomeScreen(
                progress, level, largeText,
                { selectedGame = it; page = "game" },
                { page = "progress" }, { page = "settings" }, speak
            )
        }
    }
}

@Composable
private fun HomeScreen(
    progress: ProgressData, level: Level, largeText: Boolean,
    onSelectGame: (String) -> Unit, onProgress: () -> Unit, onSettings: () -> Unit,
    speak: (String) -> Unit
) {
    val size = if (largeText) 23.sp else 19.sp
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🧠", fontSize = 62.sp)
        Text("BeyinDostu", fontSize = if (largeText) 38.sp else 34.sp, fontWeight = FontWeight.Bold, color = SoftText)
        Spacer(Modifier.height(8.dp))
        Text("Bugün kendine güzel bir zaman ayır.", fontSize = size, color = SoftText, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Text("Seviye: ${level.label}", fontSize = 17.sp, color = MutedText)
        Text("Bugünkü oyun: ${progress.todayGames}", fontSize = 16.sp, color = MutedText)
        Spacer(Modifier.height(18.dp))
        GameMenuButton("🛒  Alışveriş Listem", "Hatırlama ve günlük yaşam", size) { onSelectGame("shopping") }
        GameMenuButton("🔢  Sıralamayı Hatırla", "Çalışma belleği ve sıralama", size) { onSelectGame("sequence") }
        GameMenuButton("🍎  Doğru Kategoriyi Bul", "Sınıflandırma ve kavramlar", size) { onSelectGame("category") }
        GameMenuButton("🟦  Görsel Hafıza", "Konumları aklında tut", size) { onSelectGame("visual") }
        GameMenuButton("💭  Kelimeleri Hatırla", "Kelimeleri hatırlama", size) { onSelectGame("words") }
        GameMenuButton("👀  Dikkatli Bak", "Farklı olanı bul", size) { onSelectGame("attention") }
        GameMenuButton("⚡  9 Nokta", "İki bilgiyi aynı anda hatırla", size) { onSelectGame("ninepoint") }
        GameMenuButton("🧭  Mekân Hafızası", "Nesnelerin karelerdeki yerlerini hatırla", size) { onSelectGame("spatial") }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onProgress, modifier = Modifier.weight(1f).heightIn(min = 58.dp)) {
                Text("📊 İlerlemem", fontSize = 16.sp)
            }
            OutlinedButton(onClick = onSettings, modifier = Modifier.weight(1f).heightIn(min = 58.dp)) {
                Text("⚙️ Ayarlar", fontSize = 16.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Acele etme. Kendi hızında ilerle.", fontSize = 16.sp, color = MutedText, textAlign = TextAlign.Center)
        Text("Bu uygulama zihinsel egzersiz ve keyif içindir; tıbbi tanı veya tedavi yerine geçmez.", fontSize = 12.sp, color = MutedText, textAlign = TextAlign.Center)
        SpeechButton(speak, "Ana ekranda altı oyun var. İlerleme ve ayarlarını da açabilirsin.")
    }
}

@Composable
private fun GameMenuButton(title: String, description: String, textSize: TextUnit, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, Color(0xFF39334A))
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(title, fontSize = textSize, fontWeight = FontWeight.Bold, color = SoftText)
            Spacer(Modifier.height(5.dp))
            Text(description, fontSize = 15.sp, color = MutedText)
        }
    }
}

@Composable
private fun ProgressScreen(progress: ProgressData, level: Level, largeText: Boolean, onBack: () -> Unit, speak: (String) -> Unit) {
    val size = if (largeText) 23.sp else 19.sp
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ScreenHeader("İlerlemem", onBack, largeText)
        Text("Her deneme değerlidir.", fontSize = size, color = SoftText)
        Spacer(Modifier.height(18.dp))
        ProgressCard("🎮 Tamamlanan oyun", "${progress.gamesPlayed}", size)
        ProgressCard("⭐ Genel doğru oranı", "%${progress.accuracy}", size)
        ProgressCard("📅 Bugünkü oyun", "${progress.todayGames}", size)
        ProgressCard("🌱 Önerilen seviye", level.label, size)
        Spacer(Modifier.height(16.dp))
        Text("Son oyunların ortalama başarısı", fontSize = size, color = SoftText, textAlign = TextAlign.Center)
        Text(
            if (progress.recentResults.isEmpty()) "Henüz kayıt yok. İlk oyununla başlayabilirsin."
            else "%${progress.recentResults.average().toInt()}  ·  Son ${progress.recentResults.size} oyun",
            fontSize = 18.sp, color = MutedText, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(18.dp))
        Text("Kayıtlar yalnızca bu telefonda tutulur.", fontSize = 14.sp, color = MutedText, textAlign = TextAlign.Center)
        SpeechButton(speak, "Toplam ${progress.gamesPlayed} oyun tamamladın. Genel doğru oranın yüzde ${progress.accuracy}.")
    }
}

@Composable
private fun ProgressCard(title: String, value: String, size: TextUnit) {
    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp), colors = CardDefaults.cardColors(containerColor = DarkSurface)) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontSize = size, color = SoftText, modifier = Modifier.weight(1f))
            Text(value, fontSize = size, fontWeight = FontWeight.Bold, color = Purple)
        }
    }
}

@Composable
private fun SettingsScreen(
    voiceEnabled: Boolean, largeText: Boolean, difficultyMode: String, ttsReady: Boolean,
    onVoiceChange: (Boolean) -> Unit, onLargeTextChange: (Boolean) -> Unit,
    onDifficultyChange: (String) -> Unit, onBack: () -> Unit, speak: (String) -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        ScreenHeader("Ayarlar", onBack, largeText)
        SettingSwitch("🔊 Sesli yönergeler", "Oyun talimatlarını Türkçe dinle", voiceEnabled, onVoiceChange)
        Text(if (ttsReady) "Türkçe ses hazır." else "Ses motoru hazırlanıyor veya cihazda Türkçe ses bulunmuyor.", fontSize = 13.sp, color = MutedText)
        Spacer(Modifier.height(12.dp))
        SettingSwitch("🔎 Büyük yazılar", "Daha büyük metin ve düğmeler kullan", largeText, onLargeTextChange)
        Spacer(Modifier.height(20.dp))
        Text("Zorluk ayarı", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = SoftText)
        Text("Otomatik mod, son oyunlardaki başarıya göre seviyeyi ayarlar.", fontSize = 15.sp, color = MutedText, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        DifficultyOption("Otomatik", "auto", difficultyMode, onDifficultyChange)
        DifficultyOption("Kolay", "easy", difficultyMode, onDifficultyChange)
        DifficultyOption("Orta", "medium", difficultyMode, onDifficultyChange)
        DifficultyOption("Zor", "hard", difficultyMode, onDifficultyChange)
        Spacer(Modifier.height(16.dp))
        SpeechButton(speak, "Otomatik zorluk ayarı son oyunlardaki sonuçlarına göre seviye seçer.")
    }
}

@Composable
private fun SettingSwitch(title: String, description: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = DarkSurface)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = SoftText)
                Text(description, fontSize = 14.sp, color = MutedText)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun DifficultyOption(label: String, value: String, selected: String, onSelect: (String) -> Unit) {
    OutlinedButton(
        onClick = { onSelect(value) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).heightIn(min = 54.dp),
        border = BorderStroke(1.dp, if (selected == value) Purple else Color(0xFF555064)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected == value) Color(0xFF39304F) else DarkSurface,
            contentColor = SoftText
        )
    ) {
        Text((if (selected == value) "✓  " else "") + label, fontSize = 18.sp)
    }
}

@Composable
private fun GameScreen(
    gameId: String, level: Level, largeText: Boolean, onBack: () -> Unit,
    onComplete: (Int, Int) -> Unit, speak: (String) -> Unit
) {
    val count = level.itemCount
    val shoppingPool = listOf("🍎 Elma", "🥛 Süt", "🍞 Ekmek", "🧀 Peynir", "🍌 Muz", "🥚 Yumurta", "🥕 Havuç", "🍇 Üzüm", "🍯 Bal", "🥒 Salatalık")
    val wordPool = listOf("Deniz", "Kitap", "Çiçek", "Saat", "Köprü", "Müzik", "Bahçe", "Kalem", "Bulut", "Pencere")
    val sequencePool = listOf("🔑 Anahtar", "🌼 Çiçek", "☕ Fincan", "⭐ Yıldız", "📘 Kitap", "🍋 Limon", "🎈 Balon")
    val fruits = listOf("🍎 Elma", "🍐 Armut", "🍌 Muz")
    val otherItems = listOf("🚗 Araba", "🪑 Sandalye", "📘 Kitap", "🏠 Ev", "⌚ Saat", "⚽ Top", "🖊️ Kalem")

    val targets = remember(gameId, level) {
        when (gameId) {
            "shopping" -> shoppingPool.shuffled().take(count).toSet()
            "words" -> wordPool.shuffled().take(count).toSet()
            "category" -> fruits.toSet()
            else -> emptySet()
        }
    }
    val options = remember(gameId, level, targets) {
        when (gameId) {
            "shopping" -> (targets.toList() + shoppingPool.filterNot { it in targets }.shuffled().take(3)).shuffled()
            "words" -> (targets.toList() + wordPool.filterNot { it in targets }.shuffled().take(3)).shuffled()
            "category" -> (fruits + otherItems.shuffled().take(if (level == Level.EASY) 3 else if (level == Level.MEDIUM) 5 else 7)).shuffled()
            else -> emptyList()
        }
    }
    val sequence = remember(gameId, level) { sequencePool.shuffled().take(count) }
    val sequenceChoices = remember(gameId, level, sequence) { sequenceOptions(sequence, sequencePool) }
    val ninePointPair = remember(gameId, level) { sequencePool.shuffled().take(2) }
    val ninePointCell = remember(gameId, level) { (0..8).random() }
    val spatialPairs = remember(gameId, level) { (0..8).shuffled().take(count).zip(sequencePool.shuffled().take(count)) }
    val visualTargets = remember(gameId, level) { (1..9).shuffled().take(count).toSet() }
    val attentionItems = remember(gameId, level) {
        val total = if (level == Level.EASY) 6 else if (level == Level.MEDIUM) 8 else 10
        val odd = (0 until total).random()
        (0 until total).map { index -> if (index == odd) "🍐" else "🍎" }
    }
    val attentionOddIndex = attentionItems.indexOf("🍐")

    var phase by remember(gameId) { mutableIntStateOf(if (gameId == "category" || gameId == "attention") 1 else 0) }
    var selected by remember(gameId) { mutableStateOf(setOf<String>()) }
    var answers by remember(gameId) { mutableStateOf(emptyList<String>()) }
    var selectedCells by remember(gameId) { mutableStateOf(setOf<Int>()) }
    var selectedAttention by remember(gameId) { mutableIntStateOf(-1) }
    var finalScore by remember(gameId) { mutableIntStateOf(0) }
    var ninePointCenterCorrect by remember(gameId) { mutableStateOf(false) }
    var ninePointMistakes by remember(gameId) { mutableIntStateOf(0) }
    var spatialStep by remember(gameId) { mutableIntStateOf(0) }
    var spatialMistakes by remember(gameId) { mutableIntStateOf(0) }
    val spatialAskOrder = remember(gameId, level, spatialPairs) { spatialPairs.shuffled() }

    val title = when (gameId) {
        "shopping" -> "Alışveriş Listem"
        "sequence" -> "Sıralamayı Hatırla"
        "category" -> "Doğru Kategoriyi Bul"
        "visual" -> "Görsel Hafıza"
        "words" -> "Kelimeleri Hatırla"
        "ninepoint" -> "9 Nokta"
        "spatial" -> "Mekân Hafızası"
        else -> "Dikkatli Bak"
    }
    val instruction = when (gameId) {
        "shopping" -> "Bu ürünleri aklında tut."
        "sequence" -> "Bu sırayı aklında tut."
        "visual" -> "Renkli karelerin yerlerini aklında tut."
        "words" -> "Bu kelimeleri aklında tut."
        "category" -> "Meyve olanların hepsini seç."
        "ninepoint" -> "Ortadaki nesneyi ve yıldızın yerini hatırla."
        "spatial" -> "Nesnelerin hangi karelerde olduğunu hatırla."
        else -> "Aralarında farklı olan armudu bul."
    }
    val textSize = if (largeText) 23.sp else 20.sp

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        ScreenHeader(title, onBack, largeText)
        Text("Seviye: ${level.label}", fontSize = 15.sp, color = MutedText)
        Spacer(Modifier.height(12.dp))
        when (phase) {
            0 -> {
                Text(instruction, fontSize = textSize, color = SoftText, textAlign = TextAlign.Center)
                Spacer(Modifier.height(22.dp))
                when (gameId) {
                    "shopping" -> targets.forEach { Text(it, fontSize = 27.sp, color = SoftText); Spacer(Modifier.height(10.dp)) }
                    "words" -> targets.forEach { Text("•  $it", fontSize = 27.sp, color = SoftText); Spacer(Modifier.height(10.dp)) }
                    "sequence" -> sequence.forEachIndexed { index, item ->
                        Text("${index + 1}.  $item", fontSize = 25.sp, color = SoftText)
                        Spacer(Modifier.height(12.dp))
                    }
                    "visual" -> VisualGrid(visualTargets, emptySet(), true) {}
                    "ninepoint" -> {
                        Text("Ortadaki nesne: ${ninePointPair.first()}", fontSize = 27.sp, color = SoftText)
                        Spacer(Modifier.height(10.dp))
                        Text("Yıldızın bulunduğu kareyi de hatırla.", fontSize = 17.sp, color = MutedText)
                        VisualGrid(setOf(ninePointCell + 1), emptySet(), true) {}
                    }
                    "spatial" -> {
                        Text("Nesnelerin yerlerini aklında tut:", fontSize = 18.sp, color = SoftText)
                        SpatialMemoryGrid(spatialPairs, true, -1) {}
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Hazır olduğunda devam edebilirsin. Acele etme.", fontSize = 16.sp, color = MutedText, textAlign = TextAlign.Center)
                Button(onClick = {
                    phase = 1
                    speak(when (gameId) {
                        "sequence" -> "Şimdi aynı sırayla dokun."
                        "visual" -> "Şimdi hatırladığın kareleri seç."
                        "words" -> "Şimdi hatırladığın kelimeleri seç."
                        else -> "Şimdi hatırladığın ürünleri seç."
                    })
                }, modifier = Modifier.fillMaxWidth().height(62.dp)) {
                    Text("Hazırım", fontSize = textSize)
                }
            }
            1 -> {
                val prompt = when (gameId) {
                    "sequence" -> "Aynı sırayla dokun. Seçim: ${answers.size} / ${sequence.size}"
                    "visual" -> "Hatırladığın kareleri seç."
                    "words" -> "Hatırladığın kelimeleri seç."
                    "category" -> "Meyve olanların hepsini seç."
                    "attention" -> "Farklı olan armudu seç."
                    "ninepoint" -> if (ninePointCenterCorrect) "Yıldız hangi karedeydi?" else "Ortadaki nesne hangisiydi?"
                    "spatial" -> "Hangi karedeydi: ${spatialAskOrder.getOrNull(spatialStep)?.second ?: ""}"
                    else -> "Hatırladığın ürünleri seç."
                }
                Text(prompt, fontSize = textSize, color = SoftText, textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                when (gameId) {
                    "sequence" -> {
                        sequenceChoices.filter { it !in answers }.forEach { item ->
                            LargeChoiceButton(item, false, largeText) {
                                answers = answers + item
                                if (answers.size == sequence.size) {
                                    finalScore = answers.zip(sequence).count { it.first == it.second }
                                    onComplete(finalScore, sequence.size)
                                    phase = 2
                                }
                            }
                        }
                        TextButton(onClick = { answers = emptyList() }) { Text("Seçimlerimi sıfırla", fontSize = 16.sp) }
                    }
                    "visual" -> {
                        VisualGrid(visualTargets, selectedCells, false) { cell ->
                            selectedCells = if (cell in selectedCells) selectedCells - cell else selectedCells + cell
                        }
                        Spacer(Modifier.height(14.dp))
                        ActionButton("Tamamladım", largeText) {
                            val raw = (selectedCells intersect visualTargets).size - (selectedCells - visualTargets).size
                            finalScore = raw.coerceIn(0, visualTargets.size)
                            onComplete(finalScore, visualTargets.size)
                            phase = 2
                        }
                    }
                    "ninepoint" -> {
                        if (!ninePointCenterCorrect) {
                            ninePointPair.forEach { item ->
                                LargeChoiceButton(item, false, largeText) {
                                    if (item == ninePointPair.first()) ninePointCenterCorrect = true else ninePointMistakes++
                                }
                            }
                        } else {
                            VisualGrid(emptySet(), selectedCells, false) { cell ->
                                if (cell - 1 == ninePointCell) {
                                    finalScore = if (ninePointMistakes == 0) 2 else 1
                                    onComplete(finalScore, 2)
                                    phase = 2
                                } else ninePointMistakes++
                            }
                        }
                    }
                    "spatial" -> {
                        val asked = spatialAskOrder.getOrNull(spatialStep)
                        if (asked != null) {
                            SpatialMemoryGrid(spatialPairs, false, -1) { cell ->
                                if (cell == asked.first) {
                                    if (spatialStep + 1 == spatialAskOrder.size) {
                                        finalScore = (spatialPairs.size - spatialMistakes).coerceAtLeast(0)
                                        onComplete(finalScore, spatialPairs.size)
                                        phase = 2
                                    } else spatialStep++
                                } else spatialMistakes++
                            }
                            Text("${spatialStep + 1} / ${spatialAskOrder.size}", fontSize = 16.sp, color = MutedText)
                        }
                    }
                    "attention" -> attentionItems.forEachIndexed { index, item ->
                        LargeChoiceButton("${index + 1}.   $item", selectedAttention == index, largeText) {
                            selectedAttention = index
                            finalScore = if (index == attentionOddIndex) 1 else 0
                            onComplete(finalScore, 1)
                            phase = 2
                        }
                    }
                    else -> {
                        options.forEach { item ->
                            LargeChoiceButton(item, item in selected, largeText) {
                                selected = if (item in selected) selected - item else selected + item
                            }
                        }
                        ActionButton("Tamamladım", largeText) {
                            val hit = (selected intersect targets).size
                            val wrong = (selected - targets).size
                            finalScore = (hit - wrong).coerceIn(0, targets.size)
                            onComplete(finalScore, targets.size)
                            phase = 2
                        }
                    }
                }
            }
            else -> {
                Text("Egzersiz tamamlandı!", fontSize = if (largeText) 28.sp else 25.sp, fontWeight = FontWeight.Bold, color = SoftText)
                Spacer(Modifier.height(18.dp))
                Text("$finalScore puan", fontSize = 30.sp, color = Purple, fontWeight = FontWeight.Bold)
                Text(
                    when {
                        finalScore == 0 -> "Güzel bir denemeydi. Bir kez daha deneyebilirsin."
                        finalScore >= (if (gameId == "attention") 1 else if (gameId == "category") 3 else count) -> "Harika! Çok iyi hatırladın."
                        else -> "Güzel ilerliyorsun. Pratik yapmak yeterli."
                    },
                    fontSize = textSize, color = SoftText, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Button(onClick = {
                    selected = emptySet()
                    answers = emptyList()
                    selectedCells = emptySet()
                    selectedAttention = -1
                    ninePointCenterCorrect = false
                    ninePointMistakes = 0
                    spatialStep = 0
                    spatialMistakes = 0
                    phase = if (gameId == "category" || gameId == "attention") 1 else 0
                }, modifier = Modifier.fillMaxWidth().height(60.dp)) {
                    Text("Tekrar oyna", fontSize = textSize)
                }
                TextButton(onClick = onBack) { Text("Ana ekrana dön", fontSize = 17.sp) }
                SpeechButton(speak, "Egzersiz tamamlandı. $finalScore puan aldın. Güzel bir çalışma oldu.")
            }
        }
        if (phase != 2) SpeechButton(speak, instruction)
    }
}

private fun sequenceOptions(sequence: List<String>, pool: List<String>): List<String> =
    (sequence + pool.filterNot { it in sequence }.shuffled().take(2)).shuffled()

@Composable
private fun VisualGrid(targets: Set<Int>, selected: Set<Int>, reveal: Boolean, onCellClick: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (row in 0..2) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (column in 0..2) {
                    val cell = row * 3 + column + 1
                    val highlighted = if (reveal) cell in targets else cell in selected
                    OutlinedButton(
                        onClick = { if (!reveal) onCellClick(cell) },
                        modifier = Modifier.weight(1f).height(68.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(2.dp, if (highlighted) Purple else Color(0xFF555064)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (highlighted) Color(0xFF39304F) else DarkSurface,
                            contentColor = SoftText
                        )
                    ) { Text(if (highlighted) "★" else "$cell", fontSize = 24.sp) }
                }
            }
        }
    }
}

@Composable
private fun SpatialMemoryGrid(
    pairs: List<Pair<Int, String>>, reveal: Boolean, selectedCell: Int, onCellClick: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (row in 0..2) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (column in 0..2) {
                    val cell = row * 3 + column
                    val item = pairs.firstOrNull { it.first == cell }?.second
                    OutlinedButton(
                        onClick = { if (!reveal) onCellClick(cell) },
                        modifier = Modifier.weight(1f).height(76.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(2.dp, if (selectedCell == cell || (reveal && item != null)) Purple else Color(0xFF555064)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (reveal && item != null) Color(0xFF39304F) else DarkSurface,
                            contentColor = SoftText
                        )
                    ) { Text(if (reveal) item ?: "·" else "?", fontSize = if (reveal && item != null) 18.sp else 25.sp, textAlign = TextAlign.Center) }
                }
            }
        }
    }
}

@Composable
private fun ScreenHeader(title: String, onBack: () -> Unit, largeText: Boolean) {
    TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
        Text("← Ana ekrana dön", fontSize = if (largeText) 19.sp else 17.sp)
    }
    Spacer(Modifier.height(8.dp))
    Text(title, fontSize = if (largeText) 30.sp else 27.sp, fontWeight = FontWeight.Bold, color = SoftText, textAlign = TextAlign.Center)
    Spacer(Modifier.height(18.dp))
}

@Composable
private fun LargeChoiceButton(text: String, selected: Boolean = false, largeText: Boolean = false, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = if (largeText) 72.dp else 64.dp).padding(vertical = 3.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (selected) Purple else Color(0xFF555064)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) Color(0xFF39304F) else DarkSurface,
            contentColor = SoftText
        )
    ) {
        Text(text, fontSize = if (largeText) 24.sp else 20.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ActionButton(text: String, largeText: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().height(62.dp)) {
        Text(text, fontSize = if (largeText) 23.sp else 21.sp)
    }
}

@Composable
private fun SpeechButton(speak: (String) -> Unit, message: String) {
    TextButton(onClick = { speak(message) }) { Text("🔊 Dinle", fontSize = 16.sp, color = Purple) }
}
