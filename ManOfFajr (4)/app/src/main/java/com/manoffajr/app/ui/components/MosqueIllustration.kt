package com.manoffajr.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import com.manoffajr.app.ui.theme.GoldLight
import com.manoffajr.app.ui.theme.GoldPrimary
import com.manoffajr.app.ui.theme.NavyDeep
import com.manoffajr.app.ui.theme.NavySurface

@Composable
fun MosqueIllustration(
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sky_twinkle")
    val starPulse by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_pulse"
    )

    val silhouetteColor = if (isDarkTheme) Color(0xFF091326) else Color(0xFF142850)
    val domeAccent = if (isDarkTheme) GoldPrimary.copy(alpha = 0.85f) else GoldPrimary
    val windowGlow = GoldLight.copy(alpha = 0.85f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp)
    ) {
        val w = size.width
        val h = size.height

        // Subtle horizon glow behind mosque
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    GoldPrimary.copy(alpha = if (isDarkTheme) 0.22f else 0.18f),
                    Color.Transparent
                ),
                center = Offset(w * 0.5f, h * 0.65f),
                radius = w * 0.48f
            ),
            radius = w * 0.48f,
            center = Offset(w * 0.5f, h * 0.65f)
        )

        // Twinkling Stars
        val stars = listOf(
            Offset(w * 0.14f, h * 0.22f) to 2.5f,
            Offset(w * 0.28f, h * 0.14f) to 2.0f,
            Offset(w * 0.42f, h * 0.25f) to 1.8f,
            Offset(w * 0.64f, h * 0.16f) to 2.3f,
            Offset(w * 0.85f, h * 0.26f) to 2.5f,
            Offset(w * 0.91f, h * 0.40f) to 1.8f
        )
        stars.forEachIndexed { idx, (pos, radius) ->
            val alpha = if (idx % 2 == 0) starPulse else (1.35f - starPulse).coerceIn(0.3f, 1f)
            drawCircle(
                color = GoldLight.copy(alpha = alpha),
                radius = radius.dp.toPx(),
                center = pos
            )
        }

        // Crescent Moon in top-right sky
        val moonCenter = Offset(w * 0.78f, h * 0.28f)
        val moonRadius = 16.dp.toPx()
        drawCircle(
            color = GoldLight,
            radius = moonRadius,
            center = moonCenter
        )
        drawCircle(
            color = if (isDarkTheme) NavySurface else Color(0xFF1A315E),
            radius = moonRadius * 0.82f,
            center = Offset(moonCenter.x + moonRadius * 0.38f, moonCenter.y - moonRadius * 0.18f)
        )

        // Mosque Ground Base
        val baseTop = h * 0.78f
        drawRect(
            color = silhouetteColor,
            topLeft = Offset(0f, baseTop),
            size = Size(w, h - baseTop)
        )

        // Left & Right Minarets
        val leftMinaretX = w * 0.20f
        val rightMinaretX = w * 0.80f
        val minaretW = 14.dp.toPx()
        val minaretTop = h * 0.28f

        listOf(leftMinaretX, rightMinaretX).forEach { mx ->
            // Shaft
            drawRect(
                color = silhouetteColor,
                topLeft = Offset(mx - minaretW / 2f, minaretTop),
                size = Size(minaretW, baseTop - minaretTop)
            )
            // Balcony
            drawRoundRect(
                color = domeAccent,
                topLeft = Offset(mx - minaretW * 0.75f, minaretTop + 18.dp.toPx()),
                size = Size(minaretW * 1.5f, 4.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx())
            )
            // Spire Cone
            val spirePath = Path().apply {
                moveTo(mx, minaretTop - 16.dp.toPx())
                lineTo(mx - minaretW * 0.55f, minaretTop)
                lineTo(mx + minaretW * 0.55f, minaretTop)
                close()
            }
            drawPath(path = spirePath, color = domeAccent)
        }

        // Side Domes
        val sideDomeRadius = 24.dp.toPx()
        listOf(w * 0.34f, w * 0.66f).forEach { dx ->
            drawArc(
                color = silhouetteColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(dx - sideDomeRadius, h * 0.50f),
                size = Size(sideDomeRadius * 2, sideDomeRadius * 1.6f)
            )
        }

        // Main Central Dome
        val mainDomeRadius = 42.dp.toPx()
        val centerX = w * 0.5f
        val domeTopY = h * 0.26f
        val mainDomePath = Path().apply {
            moveTo(centerX - mainDomeRadius, h * 0.58f)
            cubicTo(
                centerX - mainDomeRadius, domeTopY + 12.dp.toPx(),
                centerX - mainDomeRadius * 0.45f, domeTopY,
                centerX, domeTopY - 8.dp.toPx()
            )
            cubicTo(
                centerX + mainDomeRadius * 0.45f, domeTopY,
                centerX + mainDomeRadius, domeTopY + 12.dp.toPx(),
                centerX + mainDomeRadius, h * 0.58f
            )
            close()
        }
        drawPath(path = mainDomePath, color = silhouetteColor)

        // Gold Finial on Main Dome
        drawLine(
            color = GoldLight,
            start = Offset(centerX, domeTopY - 8.dp.toPx()),
            end = Offset(centerX, domeTopY - 22.dp.toPx()),
            strokeWidth = 2.dp.toPx()
        )
        drawCircle(
            color = GoldLight,
            radius = 3.dp.toPx(),
            center = Offset(centerX, domeTopY - 22.dp.toPx())
        )

        // Main Prayer Hall Body
        val hallLeft = w * 0.24f
        val hallRight = w * 0.76f
        drawRect(
            color = silhouetteColor,
            topLeft = Offset(hallLeft, h * 0.56f),
            size = Size(hallRight - hallLeft, baseTop - h * 0.56f)
        )

        // Glowing Arch Windows & Doorway
        val archPositions = listOf(w * 0.34f, w * 0.50f, w * 0.66f)
        archPositions.forEachIndexed { idx, ax ->
            val aw = if (idx == 1) 18.dp.toPx() else 10.dp.toPx()
            val ah = if (idx == 1) 24.dp.toPx() else 16.dp.toPx()
            val archTop = baseTop - ah
            val archPath = Path().apply {
                moveTo(ax - aw / 2f, baseTop)
                lineTo(ax - aw / 2f, archTop + aw / 2f)
                quadraticTo(ax, archTop - 4.dp.toPx(), ax + aw / 2f, archTop + aw / 2f)
                lineTo(ax + aw / 2f, baseTop)
                close()
            }
            drawPath(
                path = archPath,
                color = if (idx == 1) windowGlow else GoldPrimary.copy(alpha = 0.55f)
            )
        }

        // Gold horizon trim line
        drawLine(
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, GoldPrimary.copy(alpha = 0.7f), Color.Transparent)
            ),
            start = Offset(w * 0.08f, baseTop),
            end = Offset(w * 0.92f, baseTop),
            strokeWidth = 1.5.dp.toPx()
        )
    }
}
