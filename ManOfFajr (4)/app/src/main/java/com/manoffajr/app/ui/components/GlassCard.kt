package com.manoffajr.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.manoffajr.app.ui.theme.GoldLight
import com.manoffajr.app.ui.theme.GoldPrimary
import com.manoffajr.app.ui.theme.IvoryCardEnd
import com.manoffajr.app.ui.theme.IvoryCardStart
import com.manoffajr.app.ui.theme.NavyCardEnd
import com.manoffajr.app.ui.theme.NavyCardStart

@Composable
fun GlassGradientCard(
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    highlighted: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val gradient = if (isDarkTheme) {
        Brush.linearGradient(
            colors = listOf(
                NavyCardStart.copy(alpha = if (highlighted) 0.96f else 0.82f),
                NavyCardEnd.copy(alpha = if (highlighted) 0.98f else 0.88f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                IvoryCardStart.copy(alpha = 0.96f),
                IvoryCardEnd.copy(alpha = 0.92f)
            )
        )
    }

    val borderBrush = if (highlighted) {
        Brush.linearGradient(listOf(GoldLight, GoldPrimary, GoldLight.copy(alpha = 0.6f)))
    } else {
        Brush.linearGradient(
            listOf(
                GoldPrimary.copy(alpha = if (isDarkTheme) 0.35f else 0.45f),
                Color.White.copy(alpha = if (isDarkTheme) 0.12f else 0.5f)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(gradient)
            .border(
                width = if (highlighted) 1.5.dp else 1.dp,
                brush = borderBrush,
                shape = shape
            ),
        content = content
    )
}

@Composable
fun PillBadge(
    textColor: Color = MaterialTheme.colorScheme.primary,
    backgroundColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
    borderColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        contentColor = textColor
    ) {
        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)) {
            content()
        }
    }
}
