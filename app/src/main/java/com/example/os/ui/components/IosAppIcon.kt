package com.example.os.ui.components

import androidx.annotation.DrawableRes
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.R
import com.example.os.model.BuiltInAppId
import com.example.os.model.InstalledAndroidApp
import com.example.ui.theme.IosRed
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
        BuiltInAppId.PHONE -> VectorSquircleDrawable(R.drawable.ic_os_phone, "Phone", size)
        BuiltInAppId.FACETIME -> VectorSquircleDrawable(R.drawable.ic_os_facetime, "FaceTime", size)
        BuiltInAppId.MESSAGES -> VectorSquircleDrawable(R.drawable.ic_os_messages, "Messages", size)
        BuiltInAppId.MUSIC -> VectorSquircleDrawable(R.drawable.ic_os_music, "Music", size)
        BuiltInAppId.SAFARI -> VectorSquircleDrawable(R.drawable.ic_os_safari, "Safari", size)
        BuiltInAppId.CAMERA -> VectorSquircleDrawable(R.drawable.ic_os_camera, "Camera", size)
        BuiltInAppId.MAIL -> VectorSquircleDrawable(R.drawable.ic_os_mail, "Mail", size)
        BuiltInAppId.REMINDERS -> VectorSquircleDrawable(R.drawable.ic_os_reminders, "Reminders", size)
        BuiltInAppId.WEATHER -> VectorSquircleDrawable(R.drawable.ic_os_weather, "Weather", size)
        BuiltInAppId.APP_STORE -> VectorSquircleDrawable(R.drawable.ic_os_app_store, "App Store", size)
        BuiltInAppId.MAPS -> VectorSquircleDrawable(R.drawable.ic_os_maps, "Maps", size)
        BuiltInAppId.CALCULATOR -> VectorSquircleDrawable(R.drawable.ic_os_calculator, "Calculator", size)
        BuiltInAppId.SETTINGS -> VectorSquircleDrawable(R.drawable.ic_os_settings, "Settings", size)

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
    }
}

@Composable
private fun VectorSquircleDrawable(
    @DrawableRes resId: Int,
    contentDescription: String,
    size: Dp
) {
    val shape = RoundedCornerShape(size * 0.24f)
    Image(
        painter = painterResource(id = resId),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(size)
            .shadow(4.dp, shape)
            .clip(shape)
    )
}
