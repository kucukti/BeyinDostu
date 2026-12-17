
package com.beyindostu.app

import android.os.Bundle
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DarkBackground = Color(0xFF121826)
private val DarkSurface = Color(0xFF1E293B)
private val Purple = Color(0xFFFBBF24)
private val SoftText = Color(0xFFF8FAFC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BeyinDostuTheme {
                BeyinDostuApp()
            }
        }
    }
}

@Composable
fun BeyinDostuTheme(content: @Composable () -> Unit) {
    val colors = darkColorScheme(
        primary = Purple,
        onPrimary = Color(0xFF24143F),
        secondary = Color(0xFF80CBC4),
        background = DarkBackground,
        surface = DarkSurface,
        onBackground = SoftText,
        onSurface = SoftText
    )

    MaterialTheme(
        colorScheme = colors,
        typography = Typography(),
        content = content
    )
}

@Composable
fun BeyinDostuApp() {
    var selectedGame by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when (selectedGame) {
            "shopping", "ninepoint", "spatial" -> ZihinEgzersiziScreen(
                initialGame = selectedGame ?: "shopping",
                largeText = false,
                onBack = { selectedGame = null },
                onComplete = { _, _ -> },
                speak = {}
            )
            else -> HomeScreen(onSelectGame = { selectedGame = it })
        }
    }
}

@Composable
fun HomeScreen(onSelectGame: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🧠", fontSize = 66.sp)
        Spacer(Modifier.height(12.dp))

        Text(
            "BeyinDostu",
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = SoftText
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "Bugün kendine güzel bir zaman ayır.",
            fontSize = 19.sp,
            color = SoftText
        )

        Spacer(Modifier.height(32.dp))

        GameMenuButton(
            title = "🛒  Liste Hafızası",
            description = "Nesneleri, kelimeleri ve sıralamayı hatırla",
            onClick = { onSelectGame("shopping") }
        )
        GameMenuButton(
            title = "⚡  9 Nokta",
            description = "Merkezdeki nesneyi ve noktanın yerini hatırla",
            onClick = { onSelectGame("ninepoint") }
        )
        GameMenuButton(
            title = "🧭  Mekân Hafızası",
            description = "3×3 alandaki nesnelerin konumlarını hatırla",
            onClick = { onSelectGame("spatial") }
        )

        Spacer(Modifier.height(24.dp))

        Text(
            "Acele etme. Kendi hızında ilerle.",
            fontSize = 16.sp,
            color = Color.LightGray
        )
    }
}

@Composable
fun GameMenuButton(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, Color(0xFF39334A)),
        onClick = onClick
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                title,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = SoftText
            )
            Spacer(Modifier.height(6.dp))
            Text(
                description,
                fontSize = 15.sp,
                color = Color.LightGray
            )
        }
    }
}

@Composable
fun GameTitle(title: String, onBack: () -> Unit) {
    TextButton(onClick = onBack) {
        Text("← Ana ekrana dön", fontSize = 17.sp)
    }
    Spacer(Modifier.height(12.dp))
    Text(
        title,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        color = SoftText
    )
    Spacer(Modifier.height(24.dp))
}

@Composable
fun LargeChoiceButton(
    text: String,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            if (selected) Purple else Color(0xFF555064)
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) Color(0xFF39304F) else DarkSurface,
            contentColor = SoftText
        )
    ) {
        Text(text, fontSize = 20.sp)
    }
    Spacer(Modifier.height(10.dp))
}

// 1. EPISODIK HATIRLAMA: ALIŞVERİŞ LİSTESİ

@Composable
fun ShoppingGame(onBack: () -> Unit) {
    val targets = listOf("🍎 Elma", "🥛 Süt", "🍞 Ekmek")
    val options = listOf(
        "🍎 Elma", "🥛 Süt", "🍞 Ekmek",
        "🧀 Peynir", "🍌 Muz", "🥚 Yumurta"
    )

    var phase by remember { mutableStateOf(0) }
    var selected by remember { mutableStateOf(setOf<String>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameTitle("Alışveriş Listem", onBack)

        when (phase) {
            0 -> {
                Text("Bu üç ürünü aklında tut:", fontSize = 21.sp)
                Spacer(Modifier.height(24.dp))

                targets.forEach {
                    Text(it, fontSize = 28.sp, color = SoftText)
                    Spacer(Modifier.height(18.dp))
                }

                Spacer(Modifier.height(20.dp))
                Text(
                    "Hazır olduğunda devam edebilirsin.",
                    color = Color.LightGray,
                    fontSize = 16.sp
                )
                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = { phase = 1 },
                    modifier = Modifier.fillMaxWidth().height(62.dp)
                ) {
                    Text("Hazırım", fontSize = 21.sp)
                }
            }

            1 -> {
                Text("Hatırladığın ürünleri seç:", fontSize = 21.sp)
                Spacer(Modifier.height(18.dp))

                options.forEach { item ->
                    LargeChoiceButton(
                        text = item,
                        selected = item in selected
                    ) {
                        selected = if (item in selected) {
                            selected - item
                        } else {
                            selected + item
                        }
                    }
                }

                Button(
                    onClick = { phase = 2 },
                    modifier = Modifier.fillMaxWidth().height(62.dp)
                ) {
                    Text("Tamamladım", fontSize = 21.sp)
                }
            }

            else -> {
                val correct = selected.intersect(targets.toSet()).size
                val wrong = selected.minus(targets.toSet()).size

                Text("Egzersiz tamamlandı!", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(20.dp))
                Text("$correct / 3 doğru ürün", fontSize = 23.sp)
                Text("Yanlış seçim: $wrong", fontSize = 18.sp, color = Color.LightGray)
                Spacer(Modifier.height(24.dp))

                Button(onClick = {
                    selected = emptySet()
                    phase = 0
                }) {
                    Text("Tekrar oyna", fontSize = 20.sp)
                }
            }
        }
    }
}

// 2. ÇALIŞMA BELLEĞİ: SIRALAMAYI HATIRLA

@Composable
fun SequenceGame(onBack: () -> Unit) {
    val sequence = listOf("🔑 Anahtar", "🌼 Çiçek", "☕ Fincan")
    val options = listOf("🔑 Anahtar", "🌼 Çiçek", "☕ Fincan")

    var phase by remember { mutableStateOf(0) }
    var answers by remember { mutableStateOf(listOf<String>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameTitle("Sıralamayı Hatırla", onBack)

        when (phase) {
            0 -> {
                Text("Bu sırayı aklında tut:", fontSize = 21.sp)
                Spacer(Modifier.height(24.dp))

                sequence.forEachIndexed { index, item ->
                    Text(
                        "${index + 1}.  $item",
                        fontSize = 25.sp,
                        color = SoftText
                    )
                    Spacer(Modifier.height(18.dp))
                }

                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { phase = 1 },
                    modifier = Modifier.fillMaxWidth().height(62.dp)
                ) {
                    Text("Sıralamayı hatırlıyorum", fontSize = 19.sp)
                }
            }

            1 -> {
                Text(
                    "Şimdi aynı sırayla dokun:",
                    fontSize = 21.sp
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Seçim: ${answers.size} / ${sequence.size}",
                    color = Color.LightGray,
                    fontSize = 17.sp
                )
                Spacer(Modifier.height(18.dp))

                options.filter { it !in answers }.forEach { item ->
                    LargeChoiceButton(text = item) {
                        val updated = answers + item
                        answers = updated
                        if (updated.size == sequence.size) phase = 2
                    }
                }

                TextButton(onClick = { answers = emptyList() }) {
                    Text("Seçimlerimi sıfırla")
                }
            }

            else -> {
                val correct = answers == sequence

                Text(
                    if (correct) "Harika, sırayı doğru hatırladın!" else "Egzersiz tamamlandı!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    if (correct) "3 adımın tamamı doğru sırada." else "Bir kez daha deneyerek pratik yapabilirsin.",
                    fontSize = 19.sp
                )
                Spacer(Modifier.height(24.dp))

                Button(onClick = {
                    answers = emptyList()
                    phase = 0
                }) {
                    Text("Tekrar oyna", fontSize = 20.sp)
                }
            }
        }
    }
}

// 3. ANLAMSAL BELLEK: KATEGORİ BULMA

@Composable
fun CategoryGame(onBack: () -> Unit) {
    val correctItems = setOf("🍎 Elma", "🍐 Armut", "🍌 Muz")
    val options = listOf(
        "🍎 Elma", "🍐 Armut", "🍌 Muz",
        "🚗 Araba", "🪑 Sandalye", "📘 Kitap"
    )

    var selected by remember { mutableStateOf(setOf<String>()) }
    var finished by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameTitle("Doğru Kategoriyi Bul", onBack)

        if (!finished) {
            Text("Meyve olanları seç:", fontSize = 22.sp)
            Spacer(Modifier.height(22.dp))

            options.forEach { item ->
                LargeChoiceButton(
                    text = item,
                    selected = item in selected
                ) {
                    selected = if (item in selected) {
                        selected - item
                    } else {
                        selected + item
                    }
                }
            }

            Button(
                onClick = { finished = true },
                modifier = Modifier.fillMaxWidth().height(62.dp)
            ) {
                Text("Tamamladım", fontSize = 21.sp)
            }
        } else {
            val right = selected.intersect(correctItems).size
            val wrong = selected.minus(correctItems).size

            Text("Egzersiz tamamlandı!", fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(20.dp))
            Text("$right / 3 doğru seçim", fontSize = 23.sp)
            Text("Yanlış seçim: $wrong", fontSize = 18.sp, color = Color.LightGray)
            Spacer(Modifier.height(24.dp))

            Button(onClick = {
                selected = emptySet()
                finished = false
            }) {
                Text("Tekrar oyna", fontSize = 20.sp)
            }
        }
    }
}
