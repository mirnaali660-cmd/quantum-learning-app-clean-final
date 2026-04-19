package com.example.bb84qkdsimulator

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Animatable
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.sqrt
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                QKDScreen()
            }
        }
    }
}

@Composable
fun QKDScreen() {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    var key by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var encrypted by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }

    var photonVisible by remember { mutableStateOf(false) }
    val photonAnim = remember { Animatable(0f) }

    suspend fun generateBit() {
        val bit = Random.nextInt(0, 2)
        key += bit.toString()

        photonVisible = true
        photonAnim.snapTo(0f)
        photonAnim.animateTo(1f, tween(700))
        photonVisible = false
    }

    fun encrypt() {
        if (message.isEmpty() || key.isEmpty()) return

        val bits = message.toByteArray()
            .joinToString("") { it.toInt().toString(2).padStart(8, '0') }

        val extendedKey = key.repeat((bits.length / key.length) + 1)

        encrypted = bits.mapIndexed { i, b ->
            if (b == extendedKey[i]) '0' else '1'
        }.joinToString("")
    }

    Box(Modifier.fillMaxSize()) {
        GalaxyBackground()

        Column(
            Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Quantum Galaxy", color = Color.Cyan, fontSize = 22.sp)

            Photon(photonVisible, photonAnim.value)

            Text("Key: $key", color = Color(0xFF00FFAA))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { scope.launch { generateBit() } },
                    modifier = Modifier.weight(1f).height(40.dp)
                ) {
                    Text("Generate")
                }
                Button(
                    onClick = { key = "" },
                    modifier = Modifier.weight(1f).height(40.dp)
                ) {
                    Text("Reset")
                }
            }

            Button(
                onClick = { showDialog = true },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Explain")
            }

            Text("Message", color = Color.White)

            TextField(
                value = message,
                onValueChange = { message = it },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF0B1220),
                    unfocusedContainerColor = Color(0xFF0B1220),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Button(
                onClick = { encrypt() },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Encrypt")
            }

            Text("Encrypted:", color = Color.Cyan)
            Text(encrypted, color = Color.Green)
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Close")
                }
            },
            title = { Text("About") },
            text = {
                Text(
                    "This app simulates Quantum Key Distribution.\n\n" +
                            "Bits are generated randomly.\n" +
                            "These bits form a secret key.\n\n" +
                            "The message is converted to binary and encrypted using XOR.\n\n" +
                            "Shake the phone to add randomness."
                )
            }
        )
    }

    DeviceShake {
        key += List(6) { Random.nextInt(0, 2) }.joinToString("")
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }
}

@Composable
fun Photon(show: Boolean, progress: Float) {
    if (show) {
        Box(Modifier.fillMaxWidth().height(60.dp)) {
            Box(
                Modifier
                    .offset(x = (progress * 300).dp)
                    .size(20.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(Color.Cyan, Color.Transparent)
                        ),
                        CircleShape
                    )
            )
        }
    }
}

@Composable
fun GalaxyBackground() {
    val infinite = rememberInfiniteTransition()
    val starOffset by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 2000f,
        animationSpec = infiniteRepeatable(tween(20000, easing = LinearEasing))
    )

    Canvas(Modifier.fillMaxSize()) {
        drawRect(
            Brush.verticalGradient(
                listOf(Color(0xFF000010), Color(0xFF000000))
            )
        )

        repeat(100) {
            val x = Random.nextFloat() * size.width
            val y = (Random.nextFloat() * size.height + starOffset) % size.height
            drawCircle(Color.White, Random.nextFloat() * 2f, Offset(x, y))
        }
    }
}

@Composable
fun DeviceShake(onShake: () -> Unit) {
    val context = LocalContext.current
    val manager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }

    DisposableEffect(manager) {
        val sensor = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val g = event?.values?.let {
                    sqrt((it[0] * it[0] + it[1] * it[1] + it[2] * it[2]).toDouble())
                } ?: return
                if (g > 18) onShake()
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { manager.unregisterListener(listener) }
    }
}
