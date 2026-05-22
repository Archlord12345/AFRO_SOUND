package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

@Composable
fun CoverArtwork(
    preset: String,
    size: Dp,
    modifier: Modifier = Modifier,
    drawTribalRings: Boolean = true
) {
    // Generate beautiful warm/vibrant gradient brushes based on the song's visual preset
    val brush = remember(preset) {
        val colors = when (preset) {
            "orange_sunset" -> listOf(Color(0xFFE58A18), Color(0xFFF4B237), Color(0xFF8B3A00))
            "emerald_dream" -> listOf(Color(0xFF2E5A44), Color(0xFF63B13C), Color(0xFF11261B))
            "royal_purple" -> listOf(Color(0xFF6A1B9A), Color(0xFFAD1457), Color(0xFF301934))
            "sun_yellow" -> listOf(Color(0xFFF4B237), Color(0xFFFFD54F), Color(0xFFB25E0B))
            "roots_brown" -> listOf(Color(0xFF6E400F), Color(0xFFB25E0B), Color(0xFF2A1502))
            "fiery_red" -> listOf(Color(0xFFC62828), Color(0xFFE58A18), Color(0xFF530606))
            "deep_blue" -> listOf(Color(0xFF1565C0), Color(0xFF2E5A44), Color(0xFF0D1B2A))
            "ocean_breeze" -> listOf(Color(0xFF00838F), Color(0xFF63B13C), Color(0xFF00363A))
            "tribal_gold" -> listOf(Color(0xFFE58A18), Color(0xFFFCEFD2), Color(0xFF11261B))
            "forest_canopy" -> listOf(Color(0xFF11261B), Color(0xFF468B66), Color(0xFF63B13C))
            "sunset_bronze" -> listOf(Color(0xFFB25E0B), Color(0xFFF4B237), Color(0xFF4E1D01))
            else -> listOf(LeafGreen, SunsetOrange, ForestGreen)
        }
        Brush.linearGradient(
            colors = colors,
            start = Offset(0f, 0f),
            end = Offset(300f, 300f)
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(brush)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        if (drawTribalRings) {
            // Draw subtle concentric golden/cream tribal circular patterns matching the logo style
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerOffset = Offset(size.toPx() / 2f, size.toPx() / 2f)
                drawCircle(
                    color = WarmCream.copy(alpha = 0.15f),
                    radius = size.toPx() * 0.35f,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = WarmCream.copy(alpha = 0.08f),
                    radius = size.toPx() * 0.2f,
                    style = Stroke(width = 1.5.dp.toPx())
                )
                // Draw small radiating accent lines reflecting the sunbeams of the logo
                val rayCount = 8
                val innerR = size.toPx() * 0.45f
                val outerR = size.toPx() * 0.5f
                for (i in 0 until rayCount) {
                    val angle = (i * (360f / rayCount)) * (Math.PI / 180f)
                    val startX = centerOffset.x + (innerR * Math.cos(angle)).toFloat()
                    val startY = centerOffset.y + (innerR * Math.sin(angle)).toFloat()
                    val endX = centerOffset.x + (outerR * Math.cos(angle)).toFloat()
                    val endY = centerOffset.y + (outerR * Math.sin(angle)).toFloat()
                    drawLine(
                        color = WarmCream.copy(alpha = 0.12f),
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }
        }
        // Small decorative tribal icon in the center: headphones or music note
        Icon(
            imageVector = Icons.Default.MusicNote,
            contentDescription = null,
            tint = WarmCream.copy(alpha = 0.75f),
            modifier = Modifier.size(size * 0.35f)
        )
    }
}

@Composable
fun EqualizerWaveform(
    bars: List<Float>,
    modifier: Modifier = Modifier,
    barColor: Color = LeafGreen,
    barWidth: Dp = 3.dp,
    spacing: Dp = 2.dp
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.Bottom
    ) {
        bars.forEach { heightRatio ->
            // Beautiful smooth spring-animated height adjustments
            val animatedHeight by animateFloatAsState(
                targetValue = heightRatio,
                animationSpec = spring(stiffness = Spring.StiffnessLow),
                label = "eq"
            )
            Box(
                modifier = Modifier
                    .width(barWidth)
                    .fillMaxHeight(animatedHeight.coerceIn(0.1f, 1.0f))
                    .clip(CircleShape)
                    .background(barColor)
            )
        }
    }
}

@Composable
fun AfroChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: Color = LeafGreen
) {
    val containerColor = if (selected) selectedColor else SurfaceDark
    val contentColor = if (selected) Color.Black else WarmCream

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() },
        color = containerColor,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, if (selected) selectedColor else ForestGreen)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}
