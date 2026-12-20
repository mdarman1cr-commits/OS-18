package com.example.os.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.example.os.model.WallpaperStyle

@Composable
fun OsWallpaper(
    style: WallpaperStyle,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        when (style) {
            WallpaperStyle.MOUNTAIN_SUNSET -> {
                // Deep alpine sky -> warm golden horizon -> serene lake reflection
                drawRect(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xFF0A2463),
                            0.32f to Color(0xFF1D4ED8),
                            0.55f to Color(0xFFF59E0B),
                            0.65f to Color(0xFFFBBF24),
                            0.68f to Color(0xFF1E3A5F),
                            1.0f to Color(0xFF071327)
                        )
                    )
                )
                // Warm sun glow near ridge
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x99FDE68A), Color(0x33F59E0B), Color.Transparent),
                        center = Offset(w * 0.25f, h * 0.56f),
                        radius = w * 0.7f
                    ),
                    center = Offset(w * 0.25f, h * 0.56f),
                    radius = w * 0.7f
                )
                // Distant ridge
                val backPeak = Path().apply {
                    moveTo(0f, h * 0.67f)
                    lineTo(w * 0.18f, h * 0.55f)
                    lineTo(w * 0.42f, h * 0.62f)
                    lineTo(w * 0.72f, h * 0.43f)
                    lineTo(w, h * 0.58f)
                    lineTo(w, h * 0.68f)
                    close()
                }
                drawPath(
                    path = backPeak,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF3B4D7A), Color(0xFF1A2642)),
                        startY = h * 0.43f,
                        endY = h * 0.68f
                    )
                )
                // Foreground alpine mountain peak
                val mainPeak = Path().apply {
                    moveTo(w * 0.18f, h * 0.68f)
                    lineTo(w * 0.56f, h * 0.49f)
                    lineTo(w * 0.80f, h * 0.37f)
                    lineTo(w * 1.02f, h * 0.54f)
                    lineTo(w * 1.02f, h * 0.68f)
                    close()
                }
                drawPath(
                    path = mainPeak,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF60A5FA).copy(alpha = 0.45f), Color(0xFF0F172A)),
                        start = Offset(w * 0.8f, h * 0.37f),
                        end = Offset(w * 0.4f, h * 0.68f)
                    )
                )
                // Lake mirror reflection
                val reflection = Path().apply {
                    moveTo(w * 0.25f, h * 0.68f)
                    lineTo(w * 0.80f, h * 0.68f)
                    lineTo(w * 0.96f, h * 0.92f)
                    lineTo(w * 0.55f, h * 0.98f)
                    close()
                }
                drawPath(
                    path = reflection,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0x55F59E0B), Color(0x110B1E3D)),
                        startY = h * 0.68f,
                        endY = h * 0.98f
                    )
                )
            }

            WallpaperStyle.OCEAN_AURORA -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF0284C7), Color(0xFF2563EB), Color(0xFF1E1B4B)),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xAA38BDF8), Color.Transparent),
                        center = Offset(w * 0.8f, h * 0.25f),
                        radius = w * 0.8f
                    ),
                    center = Offset(w * 0.8f, h * 0.25f),
                    radius = w * 0.8f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x8834D399), Color.Transparent),
                        center = Offset(w * 0.2f, h * 0.72f),
                        radius = w * 0.75f
                    ),
                    center = Offset(w * 0.2f, h * 0.72f),
                    radius = w * 0.75f
                )
            }

            WallpaperStyle.COSMIC_NIGHT -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF090D1F), Color(0xFF1E1B4B), Color(0xFF311042))
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x778B5CF6), Color.Transparent),
                        center = Offset(w * 0.35f, h * 0.32f),
                        radius = w * 0.7f
                    ),
                    center = Offset(w * 0.35f, h * 0.32f),
                    radius = w * 0.7f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x66EC4899), Color.Transparent),
                        center = Offset(w * 0.75f, h * 0.68f),
                        radius = w * 0.65f
                    ),
                    center = Offset(w * 0.75f, h * 0.68f),
                    radius = w * 0.65f
                )
            }

            WallpaperStyle.SOLAR_FLARE -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF7C2D12), Color(0xFFEA580C), Color(0xFFF59E0B), Color(0xFF1E293B)),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x99FDE047), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.42f),
                        radius = w * 0.65f
                    ),
                    center = Offset(w * 0.5f, h * 0.42f),
                    radius = w * 0.65f
                )
            }
        }
    }
}
