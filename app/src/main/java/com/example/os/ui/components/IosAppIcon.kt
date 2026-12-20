package com.example.os.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.os.model.BuiltInAppId
import com.example.os.model.InstalledAndroidApp
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeAppTileItem(
    label: String,
    builtInAppId: BuiltInAppId?,
    androidApp: InstalledAndroidApp? = null,
    badgeCount: Int = 0,
    calendarDayShort: String = "MON",
    calendarDayNum: String = "22",
    isJiggleMode: Boolean = false,
    showLabel: Boolean = true,
    iconSize: Dp = 60.dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {}
) {
    val jiggleAngle = if (isJiggleMode) {
        val transition = rememberInfiniteTransition(label = "jiggle")
        val rot by transition.animateFloat(
            initialValue = -2.2f,
            targetValue = 2.2f,
            animationSpec = infiniteRepeatable(tween(140), RepeatMode.Reverse),
            label = "rot"
        )
        rot
    } else 0f

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .rotate(jiggleAngle)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 2.dp)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            val effectiveBuiltIn = builtInAppId ?: androidApp?.mappedBuiltInId
            if (effectiveBuiltIn != null) {
                IosBuiltInSquircleIcon(
                    appId = effectiveBuiltIn,
                    calendarDayShort = calendarDayShort,
                    calendarDayNum = calendarDayNum,
                    size = iconSize
                )
            } else if (androidApp != null) {
                IosWrappedAndroidIcon(
                    app = androidApp,
                    size = iconSize
                )
            }

            if (badgeCount > 0 && !isJiggleMode) {
                Box(
                    modifier = Modifier
                        .offset(x = 4.dp, y = (-4).dp)
                        .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
                        .clip(CircleShape)
                        .background(IosRed)
                        .padding(horizontal = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeCount.toString(),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(iconSize + 10.dp)
            )
        }
    }
}

@Composable
fun IosWrappedAndroidIcon(
    app: InstalledAndroidApp,
    size: Dp = 60.dp
) {
    val shape = RoundedCornerShape(size * 0.24f)
    val bitmap = remember(app.packageName, app.iconDrawable) {
        app.iconDrawable?.let { drawable ->
            runCatching { drawable.toBitmap(width = 144, height = 144).asImageBitmap() }.getOrNull()
        }
    }

    Box(
        modifier = Modifier
            .size(size)
            .shadow(4.dp, shape)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color.White, Color(0xFFF1F4FA))
                )
            )
            .border(0.8.dp, Color.White.copy(alpha = 0.65f), shape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = app.label,
                modifier = Modifier
                    .size(size * 0.78f)
                    .clip(RoundedCornerShape(size * 0.18f))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(app.iosTintColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = app.label.take(1).uppercase(),
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun IosBuiltInSquircleIcon(
    appId: BuiltInAppId,
    calendarDayShort: String = "MON",
    calendarDayNum: String = "22",
    size: Dp = 60.dp
) {
    val shape = RoundedCornerShape(size * 0.24f)

    when (appId) {
        BuiltInAppId.PHONE -> GradientVectorSquircle(
            colors = listOf(Color(0xFF5DF06E), Color(0xFF28CD41)),
            icon = Icons.Rounded.Call,
            tint = Color.White,
            size = size,
            contentDescription = "Phone"
        )

        BuiltInAppId.FACETIME -> GradientVectorSquircle(
            colors = listOf(Color(0xFF5AF070), Color(0xFF24C13D)),
            icon = Icons.Rounded.Videocam,
            tint = Color.White,
            size = size,
            contentDescription = "FaceTime"
        )

        BuiltInAppId.MESSAGES -> GradientVectorSquircle(
            colors = listOf(Color(0xFF63F275), Color(0xFF27CD41)),
            icon = Icons.Rounded.ChatBubble,
            tint = Color.White,
            size = size,
            contentDescription = "Messages"
        )

        BuiltInAppId.MUSIC -> GradientVectorSquircle(
            colors = listOf(Color(0xFFFA586A), Color(0xFFFA233B)),
            icon = Icons.Rounded.MusicNote,
            tint = Color.White,
            size = size,
            contentDescription = "Music"
        )

        BuiltInAppId.SAFARI -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .shadow(4.dp, shape)
                    .clip(shape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(size * 0.8f)) {
                    drawCircle(
                        brush = Brush.verticalGradient(listOf(Color(0xFF36BFFA), Color(0xFF007AFF)))
                    )
                    // Compass needle
                    drawLine(
                        color = Color(0xFFFF3B30),
                        start = center,
                        end = Offset(center.x + this.size.width * 0.22f, center.y - this.size.height * 0.22f),
                        strokeWidth = 5f
                    )
                    drawLine(
                        color = Color.White,
                        start = center,
                        end = Offset(center.x - this.size.width * 0.22f, center.y + this.size.height * 0.22f),
                        strokeWidth = 5f
                    )
                    drawCircle(color = Color.White, radius = 4f)
                }
            }
        }

        BuiltInAppId.CALENDAR -> {
            Column(
                modifier = Modifier
                    .size(size)
                    .shadow(4.dp, shape)
                    .clip(shape)
                    .background(Color.White)
                    .padding(top = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = calendarDayShort,
                    color = IosRed,
                    fontSize = (size.value * 0.17f).sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = (size.value * 0.18f).sp
                )
                Text(
                    text = calendarDayNum,
                    color = Color(0xFF1C1C1E),
                    fontSize = (size.value * 0.44f).sp,
                    fontWeight = FontWeight.Light,
                    lineHeight = (size.value * 0.46f).sp
                )
            }
        }

        BuiltInAppId.PHOTOS -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .shadow(4.dp, shape)
                    .clip(shape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(size * 0.78f)) {
                    val petalColors = listOf(
                        Color(0xFFFF9500), Color(0xFFFFCC00), Color(0xFF34C759), Color(0xFF5AC8FA),
                        Color(0xFF007AFF), Color(0xFF5856D6), Color(0xFFAF52DE), Color(0xFFFF2D55)
                    )
                    val radius = this.size.minDimension * 0.22f
                    val dist = this.size.minDimension * 0.24f
                    petalColors.forEachIndexed { idx, col ->
                        val angle = (idx * 45.0) * (PI / 180.0)
                        val cx = center.x + (dist * cos(angle)).toFloat()
                        val cy = center.y + (dist * sin(angle)).toFloat()
                        drawCircle(
                            color = col.copy(alpha = 0.85f),
                            radius = radius,
                            center = Offset(cx, cy)
                        )
                    }
                }
            }
        }

        BuiltInAppId.CAMERA -> GradientVectorSquircle(
            colors = listOf(Color(0xFFE5E5EA), Color(0xFFC7C7CC)),
            icon = Icons.Rounded.PhotoCamera,
            tint = Color(0xFF1C1C1E),
            size = size,
            contentDescription = "Camera"
        )

        BuiltInAppId.MAIL -> GradientVectorSquircle(
            colors = listOf(Color(0xFF42A5F5), Color(0xFF007AFF)),
            icon = Icons.Rounded.Email,
            tint = Color.White,
            size = size,
            contentDescription = "Mail"
        )

        BuiltInAppId.NOTES -> {
            Column(
                modifier = Modifier
                    .size(size)
                    .shadow(4.dp, shape)
                    .clip(shape)
                    .background(Color.White)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(size * 0.28f)
                        .background(Brush.verticalGradient(listOf(Color(0xFFFFD60A), Color(0xFFFFB300))))
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    repeat(3) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.5.dp)
                                .background(Color(0xFFD1D1D6))
                        )
                    }
                }
            }
        }

        BuiltInAppId.REMINDERS -> GradientVectorSquircle(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFF2F2F7)),
            icon = Icons.Rounded.FormatListBulleted,
            tint = IosBlue,
            size = size,
            contentDescription = "Reminders"
        )

        BuiltInAppId.CLOCK -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .shadow(4.dp, shape)
                    .clip(shape)
                    .background(Color(0xFF1C1C1E)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(size * 0.78f)) {
                    drawCircle(color = Color.White)
                    drawLine(
                        color = Color.Black,
                        start = center,
                        end = Offset(center.x, center.y - this.size.height * 0.30f),
                        strokeWidth = 3.5f
                    )
                    drawLine(
                        color = Color.Black,
                        start = center,
                        end = Offset(center.x + this.size.width * 0.22f, center.y + this.size.height * 0.08f),
                        strokeWidth = 3.5f
                    )
                    drawLine(
                        color = Color(0xFFFF9500),
                        start = center,
                        end = Offset(center.x - this.size.width * 0.16f, center.y + this.size.height * 0.24f),
                        strokeWidth = 2f
                    )
                }
            }
        }

        BuiltInAppId.WEATHER -> GradientVectorSquircle(
            colors = listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8)),
            icon = Icons.Rounded.WbSunny,
            tint = Color(0xFFFFD60A),
            size = size,
            contentDescription = "Weather"
        )

        BuiltInAppId.APP_STORE -> GradientVectorSquircle(
            colors = listOf(Color(0xFF40B3FF), Color(0xFF007AFF)),
            icon = Icons.Rounded.DesignServices,
            tint = Color.White,
            size = size,
            contentDescription = "App Store"
        )

        BuiltInAppId.MAPS -> GradientVectorSquircle(
            colors = listOf(Color(0xFF5CE186), Color(0xFF0EA5E9)),
            icon = Icons.Rounded.Map,
            tint = Color.White,
            size = size,
            contentDescription = "Maps"
        )

        BuiltInAppId.CALCULATOR -> GradientVectorSquircle(
            colors = listOf(Color(0xFF3A3A3C), Color(0xFF1C1C1E)),
            icon = Icons.Rounded.Calculate,
            tint = IosOrange,
            size = size,
            contentDescription = "Calculator"
        )

        BuiltInAppId.SETTINGS -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .shadow(4.dp, shape)
                    .clip(shape)
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFFA1A1AA), Color(0xFF52525B)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(size * 0.72f)) {
                    drawCircle(
                        color = Color(0xFF27272A),
                        radius = this.size.minDimension * 0.44f,
                        style = Stroke(width = 6f)
                    )
                    drawCircle(
                        color = Color(0xFFE4E4E7),
                        radius = this.size.minDimension * 0.28f,
                        style = Stroke(width = 5f)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = Color(0xFFF4F4F5),
                    modifier = Modifier.size(size * 0.56f)
                )
            }
        }
    }
}

@Composable
private fun GradientVectorSquircle(
    colors: List<Color>,
    icon: ImageVector,
    tint: Color,
    size: Dp,
    contentDescription: String
) {
    val shape = RoundedCornerShape(size * 0.24f)
    Box(
        modifier = Modifier
            .size(size)
            .shadow(4.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(colors)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}
