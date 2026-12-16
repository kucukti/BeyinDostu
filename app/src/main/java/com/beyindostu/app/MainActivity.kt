
package com.beyindostu.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB69AE8),
    onPrimary = Color(0xFF211536),
    secondary = Color(0xFFAAA0D8),
    background = Color(0xFF101018),
    onBackground = Color(0xFFF5F1FA),
    surface = Color(0xFF1C1B25),
    onSurface = Color(0xFFF5F1FA),
    surfaceVariant = Color(0xFF302C3B),
    onSurfaceVariant = Color(0xFFD0C7D9),
    error = Color(0xFFFF8A80)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor =
            android.graphics.Color.rgb(16, 16, 24)
        window.navigationBarColor =
            android.graphics.Color.rgb(16, 16, 24)

        setContent {
            BeyinDostuApp()
        }
    }
}

@Composable
fun BeyinDostuApp() {
    var showGame by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = DarkColors) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            if (showGame) {
                ShoppingGame(
                    onBack = { showGame = false }
                )
            } else {
                HomeScreen(
                    onStartGame = { showGame = true }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(onStartGame: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "🧠",
            fontSize = 72.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "BeyinDostu",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Bugün birlikte güzel bir egzersiz yapalım.",
            fontSize = 21.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = onStartGame,
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Text(
                text = "Alışveriş Listem",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Kendine zaman ayır. Acele etme.",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ShoppingGame(onBack: () -> Unit) {
    val products = listOf(
        "🍎 Elma",
        "🥛 Süt",
        "🍞 Ekmek"
    )

    val options = listOf(
        "🍎 Elma",
        "🥛 Süt",
        "🍞 Ekmek",
        "🧀 Peynir",
        "🍌 Muz",
        "🥚 Yumurta"
    )

    var memorizing by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf(setOf<String>()) }
    var finished by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextButton(onClick = onBack) {
            Text(
                "← Ana ekrana dön",
                fontSize = 19.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Alışveriş Listem",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(28.dp))

        when {
            memorizing -> {
                Text(
                    "Bu üç ürünü aklında tut:",
                    fontSize = 23.sp
                )

                Spacer(modifier = Modifier.height(28.dp))

                products.forEach { product ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 7.dp),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text(
                            text = product,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            fontSize = 27.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = { memorizing = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Text("Hazırım", fontSize = 23.sp)
                }
            }

            finished -> {
                val correct =
                    selected.intersect(products.toSet()).size
                val wrong =
                    selected.minus(products.toSet()).size

                Text(
                    "Egzersiz tamamlandı!",
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    "$correct / 3 doğru ürün seçtin.",
                    fontSize = 25.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    "Yanlış seçim: $wrong",
                    fontSize = 21.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(30.dp))

                Button(
                    onClick = {
                        selected = emptySet()
                        finished = false
                        memorizing = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Text("Tekrar oyna", fontSize = 22.sp)
                }
            }

            else -> {
                Text(
                    "Hatırladığın ürünleri seç:",
                    fontSize = 23.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    verticalArrangement =
                        Arrangement.spacedBy(14.dp),
                    horizontalArrangement =
                        Arrangement.spacedBy(14.dp)
                ) {
                    items(options) { item ->
                        OutlinedButton(
                            onClick = {
                                selected = if (item in selected) {
                                    selected - item
                                } else {
                                    selected + item
                                }
                            },
                            modifier = Modifier.height(82.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor =
                                    if (item in selected)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.surface,
                                contentColor =
                                    if (item in selected)
                                        MaterialTheme.colorScheme.onPrimary
                                    else
                                        MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Text(
                                text = item,
                                fontSize = 19.sp
                            )
                        }
                    }
                }

                Button(
                    onClick = { finished = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Text("Tamamladım", fontSize = 22.sp)
                }
            }
        }
    }
}
