package com.example.reservasespacios.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Chispa(
    val anguloRad: Float,
    val distanciaPx: Float,
    val radioPx: Float,
    val color: Color,
    val origenX: Float?,
    val origenY: Float?
)

@Composable
fun ChispasColores(
    disparos: Int,
    origen: Offset? = null,
    cantidadChispas: Int = 48,
    modifier: Modifier = Modifier
) {
    val progreso = remember { Animatable(0f) }
    val chispas = remember(disparos, cantidadChispas) {
        if (disparos == 0) emptyList()
        else {
            val origenFijo = origen
            val total = cantidadChispas.coerceAtLeast(1)
            val colores = listOf(
                Color(0xFF22C55E),
                Color(0xFFFACC15),
                Color(0xFF38BDF8),
                Color(0xFFF43F5E),
                Color(0xFFA855F7),
                Color(0xFFFB923C)
            )
            List(total) { idx ->
                val angulo = (idx / total.toFloat()) * (Math.PI * 2).toFloat() + Random.nextFloat() * 0.35f
                Chispa(
                    anguloRad = angulo,
                    distanciaPx = Random.nextFloat() * 105f + 35f,
                    radioPx = Random.nextFloat() * 4.5f + 3.5f,
                    color = colores[idx % colores.size],
                    origenX = origenFijo?.x,
                    origenY = origenFijo?.y
                )
            }
        }
    }

    LaunchedEffect(disparos) {
        if (disparos > 0) {
            progreso.snapTo(0f)
            progreso.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
            )
        }
    }

    val p = progreso.value
    if (p > 0f && p < 1f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val alfa = (1f - p).coerceIn(0f, 1f)

            chispas.forEach { chispa ->
                val cx = chispa.origenX ?: (size.width / 2f)
                val cy = chispa.origenY ?: (size.height / 2f)
                val distActual = chispa.distanciaPx * p
                val x = cx + cos(chispa.anguloRad) * distActual
                val y = cy + sin(chispa.anguloRad) * distActual + (p * p * 40f)
                drawCircle(
                    color = chispa.color.copy(alpha = alfa),
                    radius = chispa.radioPx * (1f - p * 0.4f),
                    center = Offset(x, y)
                )
            }
        }
    }
}