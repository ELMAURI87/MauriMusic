package com.zionhuang.music.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Fondo degradado azul noche de MauriMusic. */
fun mauriBackgroundBrush(): Brush = Brush.verticalGradient(
    listOf(Color(0xFF0A2A63), Color(0xFF041633), Color(0xFF020A1C))
)

/** Tarjeta 3D: degradado, brillo superior, borde cian y sombra con volumen. */
@Composable
fun Mauri3DCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .shadow(14.dp, shape, ambientColor = Color(0xFF19D3FF), spotColor = Color.Black)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1B4C9E), Color(0xFF0D2D63), Color(0xFF071A3D))
                )
            )
            .border(1.5.dp, Brush.verticalGradient(listOf(Color(0xFF8FEAFF), Color(0xFF1E6FD9))), shape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(14.dp)
    ) { content() }
}

/** Botón 3D azul/cian con texto oscuro legible sobre el brillo. */
@Composable
fun Mauri3DButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .shadow(if (enabled) 10.dp else 2.dp, shape, spotColor = Color.Black)
            .clip(shape)
            .background(
                if (enabled) Brush.verticalGradient(
                    listOf(Color(0xFF8FEAFF), Color(0xFF19B8FF), Color(0xFF0E6FD9))
                ) else Brush.verticalGradient(listOf(Color(0xFF33507E), Color(0xFF1B335C)))
            )
            .border(1.dp, Color(0xFFBFF3FF), shape)
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            color = if (enabled) Color(0xFF00131F) else Color(0xFFCFE8FF),
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge
        )
    }
}
