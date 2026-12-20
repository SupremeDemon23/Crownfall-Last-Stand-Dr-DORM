package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BossPhase
import com.example.model.HeroDefinition
import com.example.model.HeroId
import com.example.ui.theme.ActionCobalt
import com.example.ui.theme.ActionGold
import com.example.ui.theme.DoomCloak
import com.example.ui.theme.DoomEmerald
import com.example.ui.theme.DoomShieldCyan
import com.example.ui.theme.InkBlack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HeroAvatar(
    hero: HeroDefinition,
    size: Dp = 116.dp,
    isDefending: Boolean = false,
    dodgeReady: Boolean = false,
    hitFlash: Boolean = false,
    animateIdle: Boolean = true,
    modifier: Modifier = Modifier
) {
    val bobOffset = if (animateIdle) {
        val infinite = rememberInfiniteTransition(label = "heroBob")
        val y by infinite.animateFloat(
            initialValue = -4f,
            targetValue = 4f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bobY"
        )
        y
    } else 0f

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { translationY = bobOffset },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val r = this.size.minDimension * 0.42f

            // Ground shadow
            drawOval(
                color = Color.Black.copy(alpha = 0.45f),
                topLeft = Offset(cx - r * 0.85f, this.size.height * 0.84f),
                size = Size(r * 1.7f, r * 0.3f)
            )

            // Hero aura glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(hero.glowColor.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = r * 1.25f
                ),
                radius = r * 1.25f,
                center = Offset(cx, cy)
            )

            // Distinct comic shape crest per hero (no external images!)
            when (hero.id) {
                HeroId.ALLOY_KNIGHT -> {
                    // Hexagonal armor collar + arc core rings
                    val hex = Path().apply {
                        for (i in 0 until 6) {
                            val angle = (i * 60 - 30) * PI / 180.0
                            val px = cx + (cos(angle) * r * 0.96f).toFloat()
                            val py = cy + (sin(angle) * r * 0.96f).toFloat()
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(hex, hero.primaryColor)
                    drawPath(hex, InkBlack, style = Stroke(width = 7f))
                    drawCircle(hero.accentColor, radius = r * 0.72f, center = Offset(cx, cy))
                    drawCircle(InkBlack, radius = r * 0.72f, center = Offset(cx, cy), style = Stroke(width = 4f))
                    drawCircle(hero.glowColor, radius = r * 0.46f, center = Offset(cx, cy))
                    drawCircle(Color.White.copy(alpha = 0.8f), radius = r * 0.24f, center = Offset(cx, cy))
                }

                HeroId.AEGIS_SENTINEL -> {
                    // Iconic concentric star-shield emblem
                    drawCircle(hero.accentColor, radius = r * 0.96f, center = Offset(cx, cy))
                    drawCircle(InkBlack, radius = r * 0.96f, center = Offset(cx, cy), style = Stroke(width = 6f))
                    drawCircle(Color(0xFFF3F6FC), radius = r * 0.74f, center = Offset(cx, cy))
                    drawCircle(hero.accentColor, radius = r * 0.56f, center = Offset(cx, cy))
                    drawCircle(hero.primaryColor, radius = r * 0.38f, center = Offset(cx, cy))
                    drawCircle(InkBlack, radius = r * 0.38f, center = Offset(cx, cy), style = Stroke(width = 3f))
                }

                HeroId.JARL_VOLT -> {
                    // Storm cloud ring + jagged thunder bolts
                    drawCircle(Color(0xFF1A2847), radius = r * 0.95f, center = Offset(cx, cy))
                    drawCircle(hero.primaryColor, radius = r * 0.95f, center = Offset(cx, cy), style = Stroke(width = 6f))
                    drawCircle(InkBlack, radius = r * 1.01f, center = Offset(cx, cy), style = Stroke(width = 3f))
                    val bolt1 = Path().apply {
                        moveTo(cx - r * 0.72f, cy - r * 0.65f)
                        lineTo(cx - r * 0.3f, cy - r * 0.1f)
                        lineTo(cx - r * 0.55f, cy)
                        lineTo(cx - r * 0.12f, cy + r * 0.65f)
                    }
                    val bolt2 = Path().apply {
                        moveTo(cx + r * 0.72f, cy - r * 0.65f)
                        lineTo(cx + r * 0.3f, cy - r * 0.1f)
                        lineTo(cx + r * 0.55f, cy)
                        lineTo(cx + r * 0.12f, cy + r * 0.65f)
                    }
                    drawPath(bolt1, hero.accentColor, style = Stroke(width = 6f, cap = StrokeCap.Round))
                    drawPath(bolt2, hero.accentColor, style = Stroke(width = 6f, cap = StrokeCap.Round))
                    drawCircle(hero.glowColor.copy(alpha = 0.25f), radius = r * 0.64f, center = Offset(cx, cy))
                }

                HeroId.TITAN_SMASH -> {
                    // Jagged impact burst
                    val spikes = 10
                    val burst = Path()
                    for (i in 0 until spikes * 2) {
                        val rad = if (i % 2 == 0) r * 1.05f else r * 0.72f
                        val a = i * PI / spikes
                        val px = cx + (cos(a) * rad).toFloat()
                        val py = cy + (sin(a) * rad).toFloat()
                        if (i == 0) burst.moveTo(px, py) else burst.lineTo(px, py)
                    }
                    burst.close()
                    drawPath(burst, hero.primaryColor)
                    drawPath(burst, InkBlack, style = Stroke(width = 6f))
                    drawCircle(hero.accentColor, radius = r * 0.58f, center = Offset(cx, cy))
                    drawCircle(InkBlack, radius = r * 0.58f, center = Offset(cx, cy), style = Stroke(width = 4f))
                }

                HeroId.NIGHT_RECLUSE -> {
                    // Sleek tactical circle + crimson hourglass diamond
                    drawCircle(Color(0xFF14151E), radius = r * 0.94f, center = Offset(cx, cy))
                    drawCircle(hero.primaryColor, radius = r * 0.94f, center = Offset(cx, cy), style = Stroke(width = 5f))
                    val hourglass = Path().apply {
                        moveTo(cx - r * 0.45f, cy - r * 0.55f)
                        lineTo(cx + r * 0.45f, cy - r * 0.55f)
                        lineTo(cx - r * 0.45f, cy + r * 0.55f)
                        lineTo(cx + r * 0.45f, cy + r * 0.55f)
                        close()
                    }
                    drawPath(hourglass, hero.primaryColor.copy(alpha = 0.85f))
                    drawPath(hourglass, InkBlack, style = Stroke(width = 4f))
                    drawCircle(hero.accentColor, radius = r * 0.8f, center = Offset(cx, cy), style = Stroke(width = 2.5f))
                }

                HeroId.SILK_STRIKER -> {
                    // Crimson & blue mask emblem with comic web lines
                    drawCircle(hero.primaryColor, radius = r * 0.94f, center = Offset(cx, cy))
                    drawCircle(InkBlack, radius = r * 0.94f, center = Offset(cx, cy), style = Stroke(width = 6f))
                    drawCircle(hero.accentColor, radius = r * 0.9f, center = Offset(cx, cy), style = Stroke(width = 4f))
                    for (i in 0 until 8) {
                        val a = i * 45.0 * PI / 180.0
                        drawLine(
                            color = InkBlack.copy(alpha = 0.7f),
                            start = Offset(cx, cy),
                            end = Offset(cx + (cos(a) * r * 0.92f).toFloat(), cy + (sin(a) * r * 0.92f).toFloat()),
                            strokeWidth = 3f
                        )
                    }
                    drawCircle(InkBlack.copy(alpha = 0.5f), radius = r * 0.56f, center = Offset(cx, cy), style = Stroke(width = 2.5f))
                }

                HeroId.MODINO -> {
                    // Saffron & emerald lotus mandala petals
                    val petals = 8
                    for (i in 0 until petals) {
                        val a = (i * 45.0) * PI / 180.0
                        val px = cx + (cos(a) * r * 0.42f).toFloat()
                        val py = cy + (sin(a) * r * 0.42f).toFloat()
                        drawCircle(
                            color = if (i % 2 == 0) hero.primaryColor else hero.accentColor,
                            radius = r * 0.46f,
                            center = Offset(px, py)
                        )
                        drawCircle(
                            color = InkBlack,
                            radius = r * 0.46f,
                            center = Offset(px, py),
                            style = Stroke(width = 3f)
                        )
                    }
                    drawCircle(Color(0xFFFFF8E1), radius = r * 0.56f, center = Offset(cx, cy))
                    drawCircle(InkBlack, radius = r * 0.56f, center = Offset(cx, cy), style = Stroke(width = 4f))
                }

                HeroId.MBAPU -> {
                    // Calm spoked wheel halo symbolizing peace & steady strength
                    drawCircle(Color(0xFF12302E), radius = r * 0.96f, center = Offset(cx, cy))
                    drawCircle(hero.accentColor, radius = r * 0.96f, center = Offset(cx, cy), style = Stroke(width = 6f))
                    drawCircle(InkBlack, radius = r * 1.01f, center = Offset(cx, cy), style = Stroke(width = 3f))
                    for (i in 0 until 12) {
                        val a = (i * 30.0) * PI / 180.0
                        drawLine(
                            color = hero.accentColor.copy(alpha = 0.7f),
                            start = Offset(cx, cy),
                            end = Offset(cx + (cos(a) * r * 0.90f).toFloat(), cy + (sin(a) * r * 0.90f).toFloat()),
                            strokeWidth = 3f
                        )
                    }
                    drawCircle(hero.primaryColor, radius = r * 0.52f, center = Offset(cx, cy))
                    drawCircle(Color.White.copy(alpha = 0.85f), radius = r * 0.52f, center = Offset(cx, cy), style = Stroke(width = 3f))
                }

                HeroId.TREMAP -> {
                    // Bold golden skyline tower crest with crimson banner band
                    val shield = Path().apply {
                        moveTo(cx - r * 0.78f, cy - r * 0.78f)
                        lineTo(cx + r * 0.78f, cy - r * 0.78f)
                        lineTo(cx + r * 0.72f, cy + r * 0.42f)
                        lineTo(cx, cy + r * 0.98f)
                        lineTo(cx - r * 0.72f, cy + r * 0.42f)
                        close()
                    }
                    drawPath(shield, hero.primaryColor)
                    drawPath(shield, InkBlack, style = Stroke(width = 6f))
                    drawRoundRect(
                        color = hero.accentColor,
                        topLeft = Offset(cx - r * 0.54f, cy - r * 0.14f),
                        size = Size(r * 1.08f, r * 0.28f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = InkBlack,
                        topLeft = Offset(cx - r * 0.54f, cy - r * 0.14f),
                        size = Size(r * 1.08f, r * 0.28f),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = Stroke(width = 3f)
                    )
                    drawCircle(Color(0xFFFFF3C4), radius = r * 0.42f, center = Offset(cx, cy - r * 0.08f))
                }

                HeroId.CRIMSON_HEX -> {
                    // Chaos sigil crown + orbiting hex spheres
                    drawCircle(Color(0xFF28081C), radius = r * 0.94f, center = Offset(cx, cy))
                    drawCircle(hero.primaryColor, radius = r * 0.94f, center = Offset(cx, cy), style = Stroke(width = 6f))
                    val crown = Path().apply {
                        moveTo(cx - r * 0.56f, cy - r * 0.10f)
                        lineTo(cx - r * 0.36f, cy - r * 0.72f)
                        lineTo(cx - r * 0.12f, cy - r * 0.30f)
                        lineTo(cx, cy - r * 0.86f)
                        lineTo(cx + r * 0.12f, cy - r * 0.30f)
                        lineTo(cx + r * 0.36f, cy - r * 0.72f)
                        lineTo(cx + r * 0.56f, cy - r * 0.10f)
                        close()
                    }
                    drawPath(crown, hero.primaryColor.copy(alpha = 0.85f))
                    drawPath(crown, InkBlack, style = Stroke(width = 4f))
                    drawCircle(hero.accentColor, radius = r * 0.62f, center = Offset(cx, cy), style = Stroke(width = 3.5f))
                    drawCircle(hero.glowColor.copy(alpha = 0.3f), radius = r * 0.46f, center = Offset(cx, cy))
                }

                HeroId.OBSIDIAN_KING -> {
                    // Geometric royal diamond shield + kinetic cyan energy veins
                    val diamond = Path().apply {
                        moveTo(cx, cy - r * 0.98f)
                        lineTo(cx + r * 0.82f, cy)
                        lineTo(cx, cy + r * 0.98f)
                        lineTo(cx - r * 0.82f, cy)
                        close()
                    }
                    drawPath(diamond, Color(0xFF141126))
                    drawPath(diamond, hero.primaryColor, style = Stroke(width = 6f))
                    drawPath(diamond, InkBlack, style = Stroke(width = 2.5f))
                    for (i in 0 until 4) {
                        val yOff = -r * 0.32f + i * r * 0.22f
                        drawLine(
                            color = hero.accentColor.copy(alpha = 0.8f),
                            start = Offset(cx - r * 0.48f, cy + yOff - r * 0.08f),
                            end = Offset(cx + r * 0.48f, cy + yOff + r * 0.08f),
                            strokeWidth = 3f,
                            cap = StrokeCap.Round
                        )
                    }
                    drawCircle(hero.primaryColor.copy(alpha = 0.35f), radius = r * 0.52f, center = Offset(cx, cy))
                }

                HeroId.DRAGON_FIST -> {
                    // Glowing orbiting golden rings motif
                    drawCircle(Color(0xFF241008), radius = r * 0.95f, center = Offset(cx, cy))
                    drawCircle(hero.primaryColor, radius = r * 0.95f, center = Offset(cx, cy), style = Stroke(width = 5f))
                    for (i in 0 until 5) {
                        val a = (i * 72 - 90) * PI / 180.0
                        val rx = cx + (cos(a) * r * 0.56f).toFloat()
                        val ry = cy + (sin(a) * r * 0.56f).toFloat()
                        drawCircle(hero.accentColor, radius = r * 0.26f, center = Offset(rx, ry), style = Stroke(width = 4.5f))
                    }
                    drawCircle(hero.glowColor.copy(alpha = 0.28f), radius = r * 0.45f, center = Offset(cx, cy))
                }

                HeroId.ASTRAL_SAGE -> {
                    // Rotating mystic rune square & outer portal circle
                    drawCircle(Color(0xFF0A2426), radius = r * 0.96f, center = Offset(cx, cy))
                    drawCircle(hero.accentColor, radius = r * 0.92f, center = Offset(cx, cy), style = Stroke(width = 4.5f))
                    val sq1 = Path().apply {
                        moveTo(cx, cy - r * 0.80f)
                        lineTo(cx + r * 0.80f, cy)
                        lineTo(cx, cy + r * 0.80f)
                        lineTo(cx - r * 0.80f, cy)
                        close()
                    }
                    drawPath(sq1, hero.primaryColor, style = Stroke(width = 4.5f))
                    drawCircle(hero.glowColor, radius = r * 0.52f, center = Offset(cx, cy), style = Stroke(width = 3f))
                    drawCircle(hero.primaryColor.copy(alpha = 0.30f), radius = r * 0.42f, center = Offset(cx, cy))
                }

                HeroId.SOLAR_FLARE -> {
                    // Eight-point cosmic star burst
                    val star = Path()
                    for (i in 0 until 16) {
                        val rad = if (i % 2 == 0) r * 1.02f else r * 0.54f
                        val a = (i * 22.5 - 90.0) * PI / 180.0
                        val px = cx + (cos(a) * rad).toFloat()
                        val py = cy + (sin(a) * rad).toFloat()
                        if (i == 0) star.moveTo(px, py) else star.lineTo(px, py)
                    }
                    star.close()
                    drawPath(star, hero.accentColor)
                    drawPath(star, InkBlack, style = Stroke(width = 5f))
                    drawCircle(hero.primaryColor, radius = r * 0.56f, center = Offset(cx, cy))
                    drawCircle(InkBlack, radius = r * 0.56f, center = Offset(cx, cy), style = Stroke(width = 3.5f))
                    drawCircle(hero.glowColor.copy(alpha = 0.45f), radius = r * 0.36f, center = Offset(cx, cy))
                }

                HeroId.DR_DREAD -> {
                    // Emerald hexagonal iron mask + violet arcane rim
                    val hex = Path()
                    for (i in 0 until 6) {
                        val a = (i * 60.0 - 90.0) * PI / 180.0
                        val px = cx + (cos(a) * r * 1.02f).toFloat()
                        val py = cy + (sin(a) * r * 1.02f).toFloat()
                        if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
                    }
                    hex.close()
                    drawPath(hex, hero.primaryColor)
                    drawPath(hex, InkBlack, style = Stroke(width = 5.5f))
                    drawCircle(hero.glowColor, radius = r * 0.66f, center = Offset(cx, cy), style = Stroke(width = 3.5f))
                    drawCircle(hero.accentColor.copy(alpha = 0.38f), radius = r * 0.46f, center = Offset(cx, cy))
                }
            }

            // Defending / Dodge shield dome
            if (isDefending || dodgeReady) {
                drawCircle(
                    color = if (dodgeReady) ActionGold.copy(alpha = 0.25f) else ActionCobalt.copy(alpha = 0.25f),
                    radius = r * 1.15f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = if (dodgeReady) ActionGold else ActionCobalt,
                    radius = r * 1.15f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 5f)
                )
            }

            // White hit flash overlay
            if (hitFlash) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.78f),
                    radius = r * 1.05f,
                    center = Offset(cx, cy)
                )
            }
        }

        // Bold comic emoji emblem centerpiece
        Text(
            text = hero.emoji,
            fontSize = (size.value * 0.42f).sp,
            modifier = Modifier.offset(y = (-1).dp)
        )
    }
}

@Composable
fun DreadAvatar(
    phase: BossPhase,
    shieldActive: Boolean,
    hitFlash: Boolean,
    weakened: Boolean,
    size: Dp = 132.dp,
    animateIdle: Boolean = true,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "dreadAnim")
    val hoverY by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "doomHover"
    )
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "doomGlow"
    )

    val eyeColor = phase.accentColor
    val hoodColor = when (phase) {
        BossPhase.PHASE_1 -> DoomCloak
        BossPhase.PHASE_2 -> Color(0xFF0A4D3C)
        BossPhase.PHASE_3 -> Color(0xFF33145C)
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { if (animateIdle) translationY = hoverY },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h * 0.50f
            val r = this.size.minDimension * 0.44f

            // Ground shadow
            drawOval(
                color = Color.Black.copy(alpha = 0.55f),
                topLeft = Offset(cx - r * 0.9f, h * 0.86f),
                size = Size(r * 1.8f, r * 0.28f)
            )

            // Menacing phase aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(eyeColor.copy(alpha = pulseAlpha * 0.55f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = r * 1.38f
                ),
                radius = r * 1.38f,
                center = Offset(cx, cy)
            )

            // Wide Drakonian armored cloak shoulders
            val cape = Path().apply {
                moveTo(cx - r * 0.92f, h * 0.88f)
                lineTo(cx - r * 0.72f, cy - r * 0.08f)
                lineTo(cx, cy - r * 0.45f)
                lineTo(cx + r * 0.72f, cy - r * 0.08f)
                lineTo(cx + r * 0.92f, h * 0.88f)
                close()
            }
            drawPath(cape, hoodColor)
            drawPath(cape, InkBlack, style = Stroke(width = 7f))

            // Gold cape clasps
            drawCircle(ActionGold, radius = r * 0.14f, center = Offset(cx - r * 0.46f, cy + r * 0.48f))
            drawCircle(InkBlack, radius = r * 0.14f, center = Offset(cx - r * 0.46f, cy + r * 0.48f), style = Stroke(width = 3f))
            drawCircle(ActionGold, radius = r * 0.14f, center = Offset(cx + r * 0.46f, cy + r * 0.48f))
            drawCircle(InkBlack, radius = r * 0.14f, center = Offset(cx + r * 0.46f, cy + r * 0.48f), style = Stroke(width = 3f))

            // Gold clasp chain
            drawLine(
                color = ActionGold,
                start = Offset(cx - r * 0.34f, cy + r * 0.52f),
                end = Offset(cx + r * 0.34f, cy + r * 0.52f),
                strokeWidth = 5f
            )

            // Outer pointed hood silhouette
            val hood = Path().apply {
                moveTo(cx, cy - r * 0.92f)
                lineTo(cx + r * 0.68f, cy - r * 0.46f)
                lineTo(cx + r * 0.64f, cy + r * 0.36f)
                lineTo(cx, cy + r * 0.64f)
                lineTo(cx - r * 0.64f, cy + r * 0.36f)
                lineTo(cx - r * 0.68f, cy - r * 0.46f)
                close()
            }
            drawPath(hood, hoodColor)
            drawPath(hood, InkBlack, style = Stroke(width = 7f))
            drawPath(hood, eyeColor.copy(alpha = 0.5f), style = Stroke(width = 2.5f))

            // Deep shadow cavity inside hood
            val innerHood = Path().apply {
                moveTo(cx, cy - r * 0.66f)
                lineTo(cx + r * 0.48f, cy - r * 0.32f)
                lineTo(cx + r * 0.46f, cy + r * 0.28f)
                lineTo(cx, cy + r * 0.48f)
                lineTo(cx - r * 0.46f, cy + r * 0.28f)
                lineTo(cx - r * 0.48f, cy - r * 0.32f)
                close()
            }
            drawPath(innerHood, Color(0xFF040808))

            // Metallic Iron Faceplate
            val mask = Path().apply {
                moveTo(cx, cy - r * 0.50f)
                lineTo(cx + r * 0.38f, cy - r * 0.30f)
                lineTo(cx + r * 0.36f, cy + r * 0.20f)
                lineTo(cx + r * 0.18f, cy + r * 0.40f)
                lineTo(cx - r * 0.18f, cy + r * 0.40f)
                lineTo(cx - r * 0.36f, cy + r * 0.20f)
                lineTo(cx - r * 0.38f, cy - r * 0.30f)
                close()
            }
            drawPath(
                mask,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF9EAAB8), Color(0xFFE3ECF5), Color(0xFF7B8796)),
                    startX = cx - r * 0.38f,
                    endX = cx + r * 0.38f
                )
            )
            drawPath(mask, InkBlack, style = Stroke(width = 5f))

            // Glowing menacing eyes
            val leftEye = Path().apply {
                moveTo(cx - r * 0.30f, cy - r * 0.12f)
                lineTo(cx - r * 0.08f, cy - r * 0.03f)
                lineTo(cx - r * 0.12f, cy + r * 0.06f)
                lineTo(cx - r * 0.30f, cy - r * 0.01f)
                close()
            }
            val rightEye = Path().apply {
                moveTo(cx + r * 0.30f, cy - r * 0.12f)
                lineTo(cx + r * 0.08f, cy - r * 0.03f)
                lineTo(cx + r * 0.12f, cy + r * 0.06f)
                lineTo(cx + r * 0.30f, cy - r * 0.01f)
                close()
            }
            drawPath(leftEye, eyeColor)
            drawPath(rightEye, eyeColor)
            drawCircle(eyeColor.copy(alpha = 0.65f), radius = r * 0.12f, center = Offset(cx - r * 0.19f, cy))
            drawCircle(eyeColor.copy(alpha = 0.65f), radius = r * 0.12f, center = Offset(cx + r * 0.19f, cy))

            // Metallic mouth grille slits
            for (row in 0..1) {
                val gy = cy + r * (0.14f + row * 0.10f)
                drawRoundRect(
                    color = InkBlack,
                    topLeft = Offset(cx - r * 0.22f, gy),
                    size = Size(r * 0.44f, r * 0.06f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
            }

            // Phase 3 floating arcane crown ring behind hood
            if (phase == BossPhase.PHASE_3) {
                drawCircle(
                    color = eyeColor.copy(alpha = pulseAlpha),
                    radius = r * 1.1f,
                    center = Offset(cx, cy - r * 0.1f),
                    style = Stroke(width = 4f)
                )
            }

            // Hexagonal force-field barrier when Doom activates his shield
            if (shieldActive) {
                val hexShield = Path().apply {
                    for (i in 0 until 6) {
                        val a = (i * 60 - 90) * PI / 180.0
                        val px = cx + (cos(a) * r * 1.16f).toFloat()
                        val py = cy + (sin(a) * r * 1.16f).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(hexShield, DoomShieldCyan.copy(alpha = 0.22f))
                drawPath(hexShield, DoomShieldCyan, style = Stroke(width = 6f))
            }

            // Weakened purple warning tint ring
            if (weakened) {
                drawCircle(
                    color = Color(0xFFFF80AB).copy(alpha = 0.55f),
                    radius = r * 1.03f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3f)
                )
            }

            // Hit flash
            if (hitFlash) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.8f),
                    radius = r * 1.06f,
                    center = Offset(cx, cy)
                )
            }
        }

        // Boss crown emoji perched atop his hood for Phase 3 Emperor Dread (and subtle crest in 1/2)
        if (phase != BossPhase.PHASE_1) {
            Text(
                text = if (phase == BossPhase.PHASE_3) "👑" else "✨",
                fontSize = (size.value * 0.20f).sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-2).dp)
            )
        }
    }
}
