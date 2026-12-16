
package com.beyindostu.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            BeyinDostuApp()
        }
    }
}

@Composable
fun BeyinDostuApp() {
    var showGame by remember { mutableStateOf(false) }

    MaterialTheme {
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
            fontSize = 64.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "BeyinDostu",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Bugün birlikte güzel bir egzersiz yapalım.",
            fontSize = 20.sp
        )

        Spacer(modifier = Modifier.height(36.dp))

        Button(
            onClick = onStartGame,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Text(
                text = "Alışveriş Listem",
                fontSize = 21.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Kendine zaman ayır. Acele etme.",
            fontSize = 16.sp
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
            Text("← Ana ekrana dön", fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Alışveriş Listem",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        when {
            memorizing -> {
                Text(
                    "Bu üç ürünü aklında tut:",
                    fontSize = 21.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                products.forEach {
                    Text(it, fontSize = 28.sp)
                    Spacer(modifier = Modifier.height(18.dp))
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = { memorizing = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                ) {
                    Text("Hazırım", fontSize = 22.sp)
                }
            }

            finished -> {
                val correct = selected.intersect(products.toSet()).size
                val wrong = selected.minus(products.toSet()).size

                Text(
                    "Egzersiz tamamlandı!",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    "$correct / 3 doğru ürün seçtin.",
                    fontSize = 23.sp
                )

                Text(
                    "Yanlış seçim: $wrong",
                    fontSize = 19.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(onClick = {
                    selected = emptySet()
                    finished = false
                    memorizing = true
                }) {
                    Text("Tekrar oyna", fontSize = 20.sp)
                }
            }

            else -> {
                Text(
                    "Hatırladığın ürünleri seç:",
                    fontSize = 21.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                            modifier = Modifier.height(76.dp)
                        ) {
                            Text(
                                text = item,
                                fontSize = 17.sp
                            )
                        }
                    }
                }

                Button(
                    onClick = { finished = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                ) {
                    Text("Tamamladım", fontSize = 21.sp)
                }
            }
        }
    }
}
