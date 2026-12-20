package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ActionGold
import com.example.ui.theme.BangersFontFamily
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.DoomEmerald
import com.example.ui.theme.DoomShieldCyan
import com.example.ui.theme.HpAmber
import com.example.ui.theme.HpGhost
import com.example.ui.theme.HpGreen
import com.example.ui.theme.HpRed
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkNight
import com.example.ui.theme.InkVoid
import com.example.ui.theme.InkWhite
import com.example.ui.theme.PanelDark
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

import androidx.compose.ui.draw.drawWithCache

@Composable
fun HalftoneComicBackground(
    accentColor: Color = DoomEmerald,
    secondaryAccent: Color = ActionGold,
    showSpeedLines: Boolean = false,
    modifier: Modifier = Modifier
) {
    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val baseBrush = Brush.verticalGradient(
                    colors = listOf(InkNight, InkVoid, Color(0xFF07080D))
                )
                val accentCenter = Offset(size.width * 0.85f, size.height * 0.22f)
                val accentRadius = size.maxDimension * 0.65f
                val accentBrush = Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.22f), Color.Transparent),
                    center = accentCenter,
                    radius = accentRadius
                )
                val secCenter = Offset(size.width * 0.15f, size.height * 0.35f)
                val secRadius = size.maxDimension * 0.55f
                val secBrush = Brush.radialGradient(
                    colors = listOf(secondaryAccent.copy(alpha = 0.14f), Color.Transparent),
                    center = secCenter,
                    radius = secRadius
                )

                val spacing = 24.dp.toPx()
                val dots = ArrayList<Triple<Offset, Float, Float>>()
                var row = 0
                var y = 0f
                while (y < size.height + spacing) {
                    val xOffset = if (row % 2 == 0) 0f else spacing * 0.5f
                    var x = xOffset
                    val normalizedY = (y / size.height).coerceIn(0f, 1f)
                    val dotRadius = (1.6f + normalizedY * 1.4f).dp.toPx() * 0.65f
                    val dotAlpha = 0.045f + normalizedY * 0.04f
                    while (x < size.width + spacing) {
                        dots.add(Triple(Offset(x, y), dotRadius, dotAlpha))
                        x += spacing
                    }
                    y += spacing * 0.92f
                    row++
                }

                val speedLines = if (showSpeedLines) {
                    val center = Offset(size.width * 0.5f, size.height * 0.34f)
                    val rayCount = 24
                    val maxR = size.maxDimension
                    List(rayCount) { i ->
                        val angle = (i * (360f / rayCount)) * (PI / 180.0)
                        val innerR = size.minDimension * if (i % 2 == 0) 0.36f else 0.44f
                        val start = Offset(
                            center.x + (cos(angle) * innerR).toFloat(),
                            center.y + (sin(angle) * innerR).toFloat()
                        )
                        val end = Offset(
                            center.x + (cos(angle) * maxR).toFloat(),
                            center.y + (sin(angle) * maxR).toFloat()
                        )
                        Triple(start, end, if (i % 3 == 0) 4f else 2f)
                    }
                } else {
                    emptyList()
                }

                onDrawBehind {
                    drawRect(brush = baseBrush)
                    drawCircle(brush = accentBrush, center = accentCenter, radius = accentRadius)
                    drawCircle(brush = secBrush, center = secCenter, radius = secRadius)
                    for (i in dots.indices) {
                        val (pos, r, a) = dots[i]
                        drawCircle(color = accentColor.copy(alpha = a), radius = r, center = pos)
                    }
                    for (i in speedLines.indices) {
                        val (s, e, w) = speedLines[i]
                        drawLine(
                            color = Color.White.copy(alpha = if (i % 2 == 0) 0.045f else 0.025f),
                            start = s,
                            end = e,
                            strokeWidth = w
                        )
                    }
                }
            }
    )
}

@Composable
fun ComicPanel(
    modifier: Modifier = Modifier,
    containerColor: Color = PanelDark,
    borderColor: Color = InkBlack,
    shadowColor: Color = InkBlack,
    highlightBorderColor: Color? = null,
    borderWidth: Dp = 2.5.dp,
    shadowOffset: Dp = 4.dp,
    cornerRadius: Dp = 10.dp,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(modifier = modifier) {
        // Hard offset comic drop shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .clip(shape)
                .background(shadowColor)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(containerColor)
                .border(borderWidth, borderColor, shape)
                .then(
                    if (highlightBorderColor != null) {
                        Modifier
                            .padding(2.dp)
                            .border(1.5.dp, highlightBorderColor.copy(alpha = 0.8f), RoundedCornerShape((cornerRadius - 2.dp).coerceAtLeast(4.dp)))
                    } else {
                        Modifier
                    }
                )
                .padding(contentPadding)
        ) {
            content()
        }
    }
}

@Composable
fun ComicActionButton(
    text: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    emoji: String? = null,
    containerColor: Color,
    shadowColor: Color = InkBlack,
    contentColor: Color = InkWhite,
    enabled: Boolean = true,
    pulseWhenReady: Boolean = false,
    height: Dp = 64.dp,
    testTag: String = "",
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) 3.dp else 0.dp,
        animationSpec = spring(stiffness = 650f),
        label = "btnPressOffset"
    )

    val pulseScale = if (pulseWhenReady && enabled) {
        val infinite = rememberInfiniteTransition(label = "readyPulse")
        val s by infinite.animateFloat(
            initialValue = 1f,
            targetValue = 1.035f,
            animationSpec = infiniteRepeatable(
                animation = tween(720, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scale"
        )
        s
    } else 1f

    val effectiveBg = if (enabled) containerColor else Color(0xFF282D3F)
    val effectiveFg = if (enabled) contentColor else Color(0xFF7B85A1)
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        // Solid comic ink shadow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = 4.dp, y = 4.dp)
                .clip(shape)
                .background(shadowColor.copy(alpha = if (enabled) 1f else 0.5f))
        )
        // Tactile face
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(pressOffset.roundToPx(), pressOffset.roundToPx()) }
                .clip(shape)
                .background(
                    brush = if (enabled) {
                        Brush.verticalGradient(
                            colors = listOf(
                                effectiveBg.copy(alpha = 1f),
                                Color(
                                    red = (effectiveBg.red * 0.82f).coerceIn(0f, 1f),
                                    green = (effectiveBg.green * 0.82f).coerceIn(0f, 1f),
                                    blue = (effectiveBg.blue * 0.82f).coerceIn(0f, 1f)
                                )
                            )
                        )
                    } else {
                        Brush.verticalGradient(listOf(effectiveBg, effectiveBg))
                    }
                )
                .border(2.5.dp, InkBlack, shape)
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = ripple(color = Color.White),
                    onClick = onClick
                )
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            // Subtle comic top highlight slash
            if (enabled) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(4.dp)
                        .padding(horizontal = 6.dp)
                        .background(Color.White.copy(alpha = 0.25f), RoundedCornerShape(2.dp))
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (emoji != null) {
                        Text(text = emoji, fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(5.dp))
                    }
                    Text(
                        text = text,
                        fontFamily = BangersFontFamily,
                        fontSize = if (subtitle != null) 21.sp else 24.sp,
                        letterSpacing = 1.2.sp,
                        color = effectiveFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp,
                        color = effectiveFg.copy(alpha = if (enabled) 0.9f else 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ComicChip(
    text: String,
    backgroundColor: Color,
    contentColor: Color = InkBlack,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = backgroundColor,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.5.dp, InkBlack)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            fontFamily = ChakraPetchFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 0.7.sp,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ComicHpBar(
    label: String,
    hp: Int,
    maxHp: Int,
    shield: Int = 0,
    maxShield: Int = 0,
    barHeight: Dp = 18.dp,
    phaseMarkers: Boolean = false,
    accentColor: Color = HpGreen,
    modifier: Modifier = Modifier
) {
    val hpRatio = (hp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f)
    val animatedFill by animateFloatAsState(
        targetValue = hpRatio,
        animationSpec = tween(durationMillis = 280),
        label = "hpFill"
    )
    val ghostFill by animateFloatAsState(
        targetValue = hpRatio,
        animationSpec = tween(durationMillis = 780, delayMillis = 120),
        label = "hpGhost"
    )
    val dynamicBarColor by animateColorAsState(
        targetValue = when {
            hpRatio > 0.5f -> accentColor
            hpRatio > 0.28f -> HpAmber
            else -> HpRed
        },
        animationSpec = tween(300),
        label = "hpColor"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label.uppercase(),
                fontFamily = ChakraPetchFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 0.7.sp,
                color = InkWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (shield > 0) {
                    Text(
                        text = "🛡 $shield ",
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = DoomShieldCyan
                    )
                }
                Text(
                    text = "$hp / $maxHp",
                    fontFamily = ChakraPetchFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = if (hpRatio <= 0.28f) HpRed else InkWhite
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF0A0C14))
                .border(2.dp, InkBlack, RoundedCornerShape(6.dp))
        ) {
            // Trailing ghost damage bar
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(ghostFill)
                    .background(HpGhost.copy(alpha = 0.85f))
            )
            // Main fill
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedFill)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                dynamicBarColor,
                                Color(
                                    red = (dynamicBarColor.red * 0.72f).coerceIn(0f, 1f),
                                    green = (dynamicBarColor.green * 0.72f).coerceIn(0f, 1f),
                                    blue = (dynamicBarColor.blue * 0.72f).coerceIn(0f, 1f)
                                )
                            )
                        )
                    )
            )
            // Gloss stripe
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFill)
                    .height(barHeight * 0.28f)
                    .background(Color.White.copy(alpha = 0.28f))
            )
            // Shield energy overlay bar if active
            if (shield > 0 && maxShield > 0) {
                val shieldRatio = (shield.toFloat() / maxShield.toFloat()).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(shieldRatio)
                        .height(5.dp)
                        .background(DoomShieldCyan)
                )
            }
            // Phase threshold tick marks at 33% and 66% for Lord Dread
            if (phaseMarkers) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val x1 = size.width * 0.33f
                    val x2 = size.width * 0.66f
                    drawLine(InkBlack, Offset(x1, 0f), Offset(x1, size.height), strokeWidth = 4f)
                    drawLine(InkWhite.copy(alpha = 0.85f), Offset(x1, 0f), Offset(x1, size.height), strokeWidth = 1.5f)
                    drawLine(InkBlack, Offset(x2, 0f), Offset(x2, size.height), strokeWidth = 4f)
                    drawLine(InkWhite.copy(alpha = 0.85f), Offset(x2, 0f), Offset(x2, size.height), strokeWidth = 1.5f)
                }
            }
        }
    }
}

@Composable
fun ComicStatMiniBar(
    label: String,
    value: Int,
    maxValue: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val ratio = (value.toFloat() / maxValue.toFloat()).coerceIn(0.08f, 1f)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = ChakraPetchFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(30.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF0A0C14))
                .border(1.dp, InkBlack, RoundedCornerShape(4.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(ratio)
                    .background(color)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = value.toString(),
            fontFamily = ChakraPetchFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = InkWhite,
            textAlign = TextAlign.End,
            modifier = Modifier.width(26.dp)
        )
    }
}

@Composable
fun StarburstCallout(
    word: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "burst")
    val wobble by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(160, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wobble"
    )
    Box(
        modifier = modifier
            .size(104.dp)
            .rotate(wobble),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val spikes = 12
            val outerR = size.minDimension * 0.49f
            val innerR = size.minDimension * 0.31f
            val cx = size.width / 2f
            val cy = size.height / 2f
            val path = Path()
            for (i in 0 until spikes * 2) {
                val r = if (i % 2 == 0) outerR else innerR
                val angle = (i * PI / spikes) - (PI / 2.0)
                val x = cx + (cos(angle) * r).toFloat()
                val y = cy + (sin(angle) * r).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color = InkBlack, style = Stroke(width = 10f, join = StrokeJoin.Miter))
            drawPath(path, color = color)
            drawPath(path, color = Color.White.copy(alpha = 0.28f), style = Stroke(width = 3f))
        }
        Text(
            text = word,
            fontFamily = BangersFontFamily,
            fontSize = 22.sp,
            letterSpacing = 1.sp,
            color = InkBlack,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
