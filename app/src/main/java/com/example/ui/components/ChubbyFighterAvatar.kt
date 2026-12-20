package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.BossPhase
import com.example.model.HeroDefinition
import com.example.model.HeroId
import com.example.model.ReactionMood
import com.example.ui.theme.ActionCrimson
import com.example.ui.theme.ActionGold
import com.example.ui.theme.DoomEmerald
import com.example.ui.theme.DoomShieldCyan
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * High-detail animated smug manhua-chibi fighter renderer with bold comic ink outlines,
 * full mood color shifts (fiery red RAGE with popping vein & steam, blue gloom CRY tears,
 * icy SHOCK, gleaming shades COOL, cheeky hand-over-mouth SMIRK / LAUGH), plus bespoke
 * multi-layered armor/hood/chain art for Lord Dread, Dr. Dread, and popular champions.
 */
@Composable
fun ChubbyHeroAvatar(
    hero: HeroDefinition,
    mood: ReactionMood,
    size: Dp = 116.dp,
    isDefending: Boolean = false,
    dodgeReady: Boolean = false,
    hitFlash: Boolean = false,
    modifier: Modifier = Modifier
) {
    SmugChibiCanvas(
        label = "${hero.name} chibi fighter (${mood.name.lowercase()})",
        heroId = hero.id,
        bodyColor = hero.primaryColor,
        trimColor = hero.accentColor,
        glowColor = hero.glowColor,
        isBoss = false,
        mood = mood,
        shieldActive = isDefending,
        dodgeReady = dodgeReady,
        hitFlash = hitFlash,
        size = size,
        modifier = modifier
    )
}

@Composable
fun ChubbyDreadAvatar(
    phase: BossPhase,
    mood: ReactionMood,
    size: Dp = 124.dp,
    shieldActive: Boolean = false,
    hitFlash: Boolean = false,
    weakened: Boolean = false,
    modifier: Modifier = Modifier
) {
    SmugChibiCanvas(
        label = "Lord Dread chibi boss (${mood.name.lowercase()})",
        heroId = null,
        bodyColor = DoomEmerald,
        trimColor = Color(0xFFC0CBD9),
        glowColor = when {
            mood == ReactionMood.RAGE -> ActionCrimson
            weakened -> Color(0xFFFF80AB)
            else -> phase.accentColor
        },
        isBoss = true,
        mood = mood,
        shieldActive = shieldActive,
        dodgeReady = false,
        hitFlash = hitFlash,
        size = size,
        modifier = modifier
    )
}

@Composable
private fun SmugChibiCanvas(
    label: String,
    heroId: HeroId?,
    bodyColor: Color,
    trimColor: Color,
    glowColor: Color,
    isBoss: Boolean,
    mood: ReactionMood,
    shieldActive: Boolean,
    dodgeReady: Boolean,
    hitFlash: Boolean,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val isDreadStyle = isBoss || heroId == HeroId.DR_DREAD
    val anim = rememberInfiniteTransition(label = "chibiAnim")
    val fastAnim = mood == ReactionMood.LAUGH || mood == ReactionMood.PANIC ||
        mood == ReactionMood.RAGE || mood == ReactionMood.SHOCK || mood == ReactionMood.CRY
    val breath by anim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (fastAnim) 210 else 1000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    val raySpin by anim.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (mood == ReactionMood.RAGE) 4500 else 12000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "raySpin"
    )

    val targetScaleX = when (mood) {
        ReactionMood.HURT -> 1.15f
        ReactionMood.RAGE -> 1.09f + breath * 0.03f
        ReactionMood.FLEX, ReactionMood.COOL -> 1.06f
        ReactionMood.LAUGH -> 1.05f + breath * 0.04f
        ReactionMood.SMIRK -> 1.03f
        ReactionMood.PANIC, ReactionMood.SHOCK -> 0.94f + breath * 0.04f
        ReactionMood.CRY -> 0.97f
        else -> 1f + breath * 0.025f
    }
    val targetScaleY = when (mood) {
        ReactionMood.HURT -> 0.85f
        ReactionMood.RAGE -> 0.95f + breath * 0.06f
        ReactionMood.ATTACK -> 1.07f
        ReactionMood.LAUGH -> 0.96f + breath * 0.07f
        ReactionMood.PANIC, ReactionMood.SHOCK -> 1.07f
        ReactionMood.CRY -> 0.96f
        else -> 1f - breath * 0.025f
    }
    val targetTilt = when (mood) {
        ReactionMood.ATTACK -> if (isBoss) -8f else 8f
        ReactionMood.HURT -> if (isBoss) 11f else -11f
        ReactionMood.RAGE -> (breath - 0.5f) * 8f
        ReactionMood.LAUGH -> (breath - 0.5f) * 9f
        ReactionMood.SMIRK, ReactionMood.COOL -> if (isBoss) -4f else 4f
        ReactionMood.PANIC, ReactionMood.SHOCK -> (breath - 0.5f) * 12f
        ReactionMood.CRY -> (breath - 0.5f) * 5f
        else -> 0f
    }
    val targetHopY = when (mood) {
        ReactionMood.LAUGH -> -13f * breath
        ReactionMood.RAGE -> -8f * breath
        ReactionMood.ATTACK -> -10f
        ReactionMood.FLEX -> -7f
        ReactionMood.HURT -> 6f
        ReactionMood.CRY -> 4f * breath
        else -> -3.5f * breath
    }

    val scaleX by animateFloatAsState(targetScaleX, spring(stiffness = 520f), label = "sx")
    val scaleY by animateFloatAsState(targetScaleY, spring(stiffness = 520f), label = "sy")
    val tilt by animateFloatAsState(targetTilt, spring(stiffness = 480f), label = "tilt")
    val hopY by animateFloatAsState(targetHopY, spring(stiffness = 520f), label = "hop")

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = label }
            .graphicsLayer {
                this.scaleX = scaleX
                this.scaleY = scaleY
                this.rotationZ = tilt
                this.translationY = hopY
            }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val inkWidth = (w * 0.033f).coerceAtLeast(2.4f)
        val ink = Stroke(width = inkWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // 1. Mood-reactive sunburst aura behind fighter
        val rayColor = when {
            hitFlash -> Color.White.copy(alpha = 0.72f)
            mood == ReactionMood.RAGE -> ActionCrimson.copy(alpha = 0.56f)
            mood == ReactionMood.CRY -> Color(0xFF42A5F5).copy(alpha = 0.34f)
            mood == ReactionMood.SHOCK || mood == ReactionMood.PANIC -> Color(0xFF7E57C2).copy(alpha = 0.36f)
            mood == ReactionMood.SMIRK || mood == ReactionMood.FLEX ||
                mood == ReactionMood.LAUGH || mood == ReactionMood.COOL -> ActionGold.copy(alpha = 0.44f)
            else -> glowColor.copy(alpha = 0.25f)
        }
        val spinRays = mood == ReactionMood.FLEX || mood == ReactionMood.LAUGH ||
            mood == ReactionMood.RAGE || mood == ReactionMood.COOL
        rotate(degrees = if (spinRays) raySpin else 0f, pivot = Offset(cx, h * 0.48f)) {
            val rayCount = if (mood == ReactionMood.RAGE) 12 else 8
            for (i in 0 until rayCount) {
                val angle = (i * 360f / rayCount) * (PI / 180.0)
                val halfSpread = if (mood == ReactionMood.RAGE) 0.12 else 0.16
                val rOut = w * 0.49f
                val path = Path().apply {
                    moveTo(cx, h * 0.48f)
                    lineTo(cx + (cos(angle - halfSpread) * rOut).toFloat(), h * 0.48f + (sin(angle - halfSpread) * rOut).toFloat())
                    lineTo(cx + (cos(angle + halfSpread) * rOut).toFloat(), h * 0.48f + (sin(angle + halfSpread) * rOut).toFloat())
                    close()
                }
                drawPath(path, rayColor)
            }
        }

        // Outer fiery glow ring on RAGE
        if (mood == ReactionMood.RAGE) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ActionCrimson.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(cx, h * 0.46f),
                    radius = w * 0.52f
                ),
                radius = w * 0.52f,
                center = Offset(cx, h * 0.46f)
            )
        }

        // Shield ring (hero guard or Dread barrier)
        if (shieldActive || dodgeReady) {
            val ringCol = if (isBoss) DoomShieldCyan else if (dodgeReady) ActionGold else Color(0xFF4C8BFF)
            drawCircle(ringCol.copy(alpha = 0.22f), radius = w * 0.47f, center = Offset(cx, h * 0.52f))
            drawCircle(ringCol, radius = w * 0.47f, center = Offset(cx, h * 0.52f), style = Stroke(width = w * 0.03f))
        }

        // 2. Ground shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.42f),
            topLeft = Offset(cx - w * 0.30f, h * 0.88f),
            size = Size(w * 0.60f, h * 0.08f)
        )

        // 3. Dramatic cloak / high-collared armor shoulders
        val robeColor = when {
            hitFlash -> Color.White
            mood == ReactionMood.RAGE && !isDreadStyle -> lerp(bodyColor, ActionCrimson, 0.38f)
            else -> bodyColor
        }
        val shoulders = Path().apply {
            moveTo(cx - w * 0.44f, h * 0.88f)
            lineTo(cx - w * 0.38f, h * 0.56f)
            lineTo(cx - w * 0.19f, h * 0.51f)
            lineTo(cx - w * 0.27f, h * 0.39f)
            lineTo(cx, h * 0.57f)
            lineTo(cx + w * 0.27f, h * 0.39f)
            lineTo(cx + w * 0.19f, h * 0.51f)
            lineTo(cx + w * 0.38f, h * 0.56f)
            lineTo(cx + w * 0.44f, h * 0.88f)
            close()
        }
        drawPath(shoulders, robeColor)
        drawPath(shoulders, InkBlack, style = ink)

        if (isDreadStyle) {
            drawDreadArmorDetails(cx, h, w, hitFlash, inkWidth, mood == ReactionMood.RAGE)
        } else {
            // Inner crisp hero chest vest + metallic shoulder sash
            val vest = Path().apply {
                moveTo(cx - w * 0.16f, h * 0.58f)
                lineTo(cx + w * 0.16f, h * 0.58f)
                lineTo(cx + w * 0.11f, h * 0.88f)
                lineTo(cx - w * 0.11f, h * 0.88f)
                close()
            }
            drawPath(vest, Color(0xFFF6F7FB))
            drawPath(vest, InkBlack, style = Stroke(width = inkWidth * 0.75f))
            drawLine(trimColor, Offset(cx - w * 0.33f, h * 0.62f), Offset(cx - w * 0.13f, h * 0.74f), w * 0.04f, StrokeCap.Round)
            drawLine(trimColor, Offset(cx + w * 0.33f, h * 0.62f), Offset(cx + w * 0.13f, h * 0.74f), w * 0.04f, StrokeCap.Round)
            drawHeroChestEmblem(cx, h, w, heroId, trimColor, glowColor)
        }

        // 4. Sculpted hood (Lord Dread / Dr. Dread) OR flowing manhua hair
        if (isDreadStyle) {
            drawDreadHood(cx, h, w, hitFlash, mood == ReactionMood.RAGE, ink)
        } else {
            val hairColor = when (heroId) {
                HeroId.SOLAR_FLARE, HeroId.JARL_VOLT, HeroId.TREMAP -> ActionGold
                HeroId.CRIMSON_HEX, HeroId.NIGHT_RECLUSE -> Color(0xFF7B1024)
                HeroId.TITAN_SMASH -> Color(0xFF1B5E20)
                HeroId.MBAPU -> Color(0xFF606978)
                else -> Color(0xFF171923)
            }
            val backHair = Path().apply {
                moveTo(cx - w * 0.32f, h * 0.25f)
                quadraticTo(cx, h * 0.05f, cx + w * 0.32f, h * 0.25f)
                lineTo(cx + w * 0.38f, h * 0.65f)
                lineTo(cx + w * 0.24f, h * 0.56f)
                lineTo(cx - w * 0.24f, h * 0.56f)
                lineTo(cx - w * 0.38f, h * 0.65f)
                close()
            }
            drawPath(backHair, if (hitFlash) Color.White else hairColor)
            drawPath(backHair, InkBlack, style = ink)
        }

        // 5. Base face/mask tone shifted dynamically by emotional mood!
        val rawFaceColor = when {
            isDreadStyle -> Color(0xFFD6DFE8) // brushed titanium iron mask
            heroId == HeroId.TITAN_SMASH -> Color(0xFF6AE07C)
            heroId == HeroId.ALLOY_KNIGHT -> Color(0xFFFFD86F)
            heroId == HeroId.SILK_STRIKER -> Color(0xFFE53935)
            heroId == HeroId.OBSIDIAN_KING -> Color(0xFF3A3550)
            else -> Color(0xFFFFF3E6)
        }
        val faceColor = when {
            hitFlash -> Color.White
            mood == ReactionMood.RAGE -> lerp(rawFaceColor, Color(0xFFFF1744), if (isDreadStyle) 0.72f else 0.80f)
            mood == ReactionMood.CRY -> lerp(rawFaceColor, Color(0xFF90CAF9), 0.34f)
            mood == ReactionMood.SHOCK || mood == ReactionMood.PANIC -> lerp(rawFaceColor, Color(0xFFB3E5FC), 0.36f)
            else -> rawFaceColor
        }

        if (isDreadStyle) {
            drawDreadMask(cx, h, w, faceColor, mood, ink, inkWidth)
        } else {
            drawRoundRect(
                color = faceColor,
                topLeft = Offset(cx - w * 0.26f, h * 0.16f),
                size = Size(w * 0.52f, h * 0.44f),
                cornerRadius = CornerRadius(w * 0.24f, w * 0.22f)
            )
            drawRoundRect(
                color = InkBlack,
                topLeft = Offset(cx - w * 0.26f, h * 0.16f),
                size = Size(w * 0.52f, h * 0.44f),
                cornerRadius = CornerRadius(w * 0.24f, w * 0.22f),
                style = ink
            )
            // Side hair locks
            val lockCol = if (hitFlash) Color.White else when (heroId) {
                HeroId.SOLAR_FLARE, HeroId.JARL_VOLT, HeroId.TREMAP -> ActionGold
                HeroId.CRIMSON_HEX, HeroId.NIGHT_RECLUSE -> Color(0xFF7B1024)
                HeroId.TITAN_SMASH -> Color(0xFF1B5E20)
                HeroId.MBAPU -> Color(0xFF606978)
                else -> Color(0xFF171923)
            }
            drawPath(Path().apply {
                moveTo(cx - w * 0.25f, h * 0.20f)
                lineTo(cx - w * 0.19f, h * 0.39f)
                lineTo(cx - w * 0.28f, h * 0.35f)
                close()
            }, lockCol)
            drawPath(Path().apply {
                moveTo(cx + w * 0.25f, h * 0.20f)
                lineTo(cx + w * 0.19f, h * 0.39f)
                lineTo(cx + w * 0.28f, h * 0.35f)
                close()
            }, lockCol)
        }

        // Forehead gloom stripes for CRY / PANIC / SHOCK
        if (mood == ReactionMood.CRY || mood == ReactionMood.PANIC || mood == ReactionMood.SHOCK) {
            val gloomCol = Color(0xFF1A237E).copy(alpha = 0.45f)
            for (i in -2..2) {
                val gx = cx + i * w * 0.065f
                drawLine(gloomCol, Offset(gx, h * 0.18f), Offset(gx, h * 0.29f), w * 0.018f, StrokeCap.Round)
            }
        }

        // 6. Signature crown / ears / tiara / diamond crest
        drawForeheadAccent(cx, h, w, heroId, isDreadStyle, trimColor, glowColor)

        // Rosy cheeks (intense fiery blush on RAGE)
        val cheekCol = when {
            mood == ReactionMood.RAGE -> Color(0xFFD50000).copy(alpha = 0.60f)
            isDreadStyle -> DoomEmerald.copy(alpha = 0.24f)
            else -> Color(0xFFFF7A96).copy(alpha = 0.45f)
        }
        drawOval(cheekCol, Offset(cx - w * 0.21f, h * 0.42f), Size(w * 0.10f, h * 0.055f))
        drawOval(cheekCol, Offset(cx + w * 0.11f, h * 0.42f), Size(w * 0.10f, h * 0.055f))

        // 7. Expressive mood eyes, brows & mouth!
        drawExpressiveFace(cx, h, w, isDreadStyle, mood, glowColor, inkWidth)

        // 8. Dramatic FX overlays per mood (anger vein, steam puffs, tears, sparkles, hand-over-mouth!)
        drawMoodPropsAndHands(cx, h, w, bodyColor, isDreadStyle, hitFlash, mood, breath, inkWidth)
    }
}

private fun DrawScope.drawDreadHood(
    cx: Float,
    h: Float,
    w: Float,
    hitFlash: Boolean,
    raging: Boolean,
    ink: Stroke
) {
    val hoodOuter = if (hitFlash) Color.White else if (raging) Color(0xFF3E0A16) else Color(0xFF0A4736)
    val hoodInner = Color(0xFF061B15)
    val outerPath = Path().apply {
        moveTo(cx - w * 0.36f, h * 0.60f)
        lineTo(cx - w * 0.34f, h * 0.23f)
        quadraticTo(cx, h * 0.02f, cx + w * 0.34f, h * 0.23f)
        lineTo(cx + w * 0.36f, h * 0.60f)
        lineTo(cx + w * 0.24f, h * 0.56f)
        lineTo(cx - w * 0.24f, h * 0.56f)
        close()
    }
    drawPath(outerPath, hoodOuter)
    // Inner dark shadow cowl around iron mask
    val cowlShadow = Path().apply {
        moveTo(cx - w * 0.29f, h * 0.54f)
        quadraticTo(cx - w * 0.31f, h * 0.15f, cx, h * 0.12f)
        quadraticTo(cx + w * 0.31f, h * 0.15f, cx + w * 0.29f, h * 0.54f)
        close()
    }
    drawPath(cowlShadow, hoodInner)
    // Gold hood trim border
    val trim = Path().apply {
        moveTo(cx - w * 0.28f, h * 0.52f)
        quadraticTo(cx - w * 0.29f, h * 0.16f, cx, h * 0.13f)
        quadraticTo(cx + w * 0.29f, h * 0.16f, cx + w * 0.28f, h * 0.52f)
    }
    drawPath(trim, ActionGold, style = Stroke(width = w * 0.024f, cap = StrokeCap.Round))
    drawPath(outerPath, InkBlack, style = ink)
}

private fun DrawScope.drawDreadMask(
    cx: Float,
    h: Float,
    w: Float,
    faceColor: Color,
    mood: ReactionMood,
    ink: Stroke,
    inkWidth: Float
) {
    // Sculpted angular silver faceplate (plump chibi top, sharp heroic jawline)
    val mask = Path().apply {
        moveTo(cx - w * 0.24f, h * 0.21f)
        quadraticTo(cx, h * 0.15f, cx + w * 0.24f, h * 0.21f)
        lineTo(cx + w * 0.26f, h * 0.44f)
        quadraticTo(cx + w * 0.22f, h * 0.59f, cx, h * 0.61f)
        quadraticTo(cx - w * 0.22f, h * 0.59f, cx - w * 0.26f, h * 0.44f)
        close()
    }
    drawPath(
        brush = Brush.horizontalGradient(
            colors = listOf(lerp(faceColor, Color.Black, 0.22f), faceColor, lerp(faceColor, Color.White, 0.35f), lerp(faceColor, Color.Black, 0.26f)),
            startX = cx - w * 0.26f,
            endX = cx + w * 0.26f
        ),
        path = mask
    )
    // Metallic brow bevel shadow
    drawArc(
        color = Color.Black.copy(alpha = 0.22f),
        startAngle = 190f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(cx - w * 0.20f, h * 0.25f),
        size = Size(w * 0.40f, h * 0.08f),
        style = Stroke(width = w * 0.025f, cap = StrokeCap.Round)
    )
    // Specular metallic highlight streak on cheek + center nose bevel ridge
    drawLine(
        color = Color.White.copy(alpha = if (mood == ReactionMood.RAGE) 0.32f else 0.62f),
        start = Offset(cx - w * 0.19f, h * 0.25f),
        end = Offset(cx - w * 0.17f, h * 0.46f),
        strokeWidth = w * 0.028f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color.Black.copy(alpha = 0.22f),
        start = Offset(cx, h * 0.32f),
        end = Offset(cx, h * 0.485f),
        strokeWidth = w * 0.018f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color.White.copy(alpha = 0.45f),
        start = Offset(cx - w * 0.016f, h * 0.32f),
        end = Offset(cx - w * 0.016f, h * 0.485f),
        strokeWidth = w * 0.012f,
        cap = StrokeCap.Round
    )
    // Chin bevel contour
    drawArc(
        color = Color.Black.copy(alpha = 0.24f),
        startAngle = 25f,
        sweepAngle = 130f,
        useCenter = false,
        topLeft = Offset(cx - w * 0.16f, h * 0.49f),
        size = Size(w * 0.32f, h * 0.095f),
        style = Stroke(width = w * 0.018f, cap = StrokeCap.Round)
    )
    // Jaw respirator vent rivets along bottom
    for (i in -2..2) {
        drawLine(
            color = Color(0xFF28323E),
            start = Offset(cx + i * w * 0.042f, h * 0.535f),
            end = Offset(cx + i * w * 0.042f, h * 0.578f),
            strokeWidth = w * 0.016f,
            cap = StrokeCap.Round
        )
    }
    drawPath(mask, InkBlack, style = ink)
}

private fun DrawScope.drawDreadArmorDetails(
    cx: Float,
    h: Float,
    w: Float,
    hitFlash: Boolean,
    inkWidth: Float,
    raging: Boolean
) {
    // Dark armored torso under cloak
    val chest = Path().apply {
        moveTo(cx - w * 0.19f, h * 0.58f)
        lineTo(cx + w * 0.19f, h * 0.58f)
        lineTo(cx + w * 0.14f, h * 0.88f)
        lineTo(cx - w * 0.14f, h * 0.88f)
        close()
    }
    drawPath(chest, if (hitFlash) Color.White else Color(0xFF434E5E))
    drawPath(chest, InkBlack, style = Stroke(width = inkWidth * 0.8f))

    // Draped golden chain linking twin cloak clasps
    val chain = Path().apply {
        moveTo(cx - w * 0.21f, h * 0.65f)
        quadraticTo(cx, h * 0.77f, cx + w * 0.21f, h * 0.65f)
    }
    drawPath(chain, ActionGold, style = Stroke(width = w * 0.032f, cap = StrokeCap.Round))
    drawPath(chain, InkBlack, style = Stroke(width = w * 0.012f, cap = StrokeCap.Round))

    // Twin ornate gold cloak medallions with emerald/crimson core
    val jewelCol = if (raging) ActionCrimson else DoomEmerald
    listOf(cx - w * 0.22f, cx + w * 0.22f).forEach { mx ->
        drawCircle(ActionGold, radius = w * 0.068f, center = Offset(mx, h * 0.64f))
        drawCircle(InkBlack, radius = w * 0.068f, center = Offset(mx, h * 0.64f), style = Stroke(width = w * 0.02f))
        drawCircle(jewelCol, radius = w * 0.036f, center = Offset(mx, h * 0.64f))
    }

    // Center royal belt buckle
    drawRoundRect(
        color = ActionGold,
        topLeft = Offset(cx - w * 0.08f, h * 0.79f),
        size = Size(w * 0.16f, h * 0.075f),
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
    )
    drawRoundRect(
        color = InkBlack,
        topLeft = Offset(cx - w * 0.08f, h * 0.79f),
        size = Size(w * 0.16f, h * 0.075f),
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
        style = Stroke(width = w * 0.016f)
    )
}

private fun DrawScope.drawHeroChestEmblem(
    cx: Float,
    h: Float,
    w: Float,
    heroId: HeroId?,
    trimColor: Color,
    glowColor: Color
) {
    when (heroId) {
        HeroId.ALLOY_KNIGHT -> {
            drawCircle(Color(0xFF00E5FF), radius = w * 0.068f, center = Offset(cx, h * 0.71f))
            drawCircle(InkWhite, radius = w * 0.036f, center = Offset(cx, h * 0.71f))
            drawCircle(InkBlack, radius = w * 0.068f, center = Offset(cx, h * 0.71f), style = Stroke(w * 0.018f))
        }
        HeroId.AEGIS_SENTINEL -> {
            drawCircle(ActionGold, radius = w * 0.065f, center = Offset(cx, h * 0.71f))
            drawCircle(InkWhite, radius = w * 0.030f, center = Offset(cx, h * 0.71f))
            drawCircle(InkBlack, radius = w * 0.065f, center = Offset(cx, h * 0.71f), style = Stroke(w * 0.018f))
        }
        HeroId.SOLAR_FLARE -> {
            drawCircle(ActionGold, radius = w * 0.062f, center = Offset(cx, h * 0.71f))
            drawCircle(glowColor, radius = w * 0.034f, center = Offset(cx, h * 0.71f))
        }
        HeroId.ASTRAL_SAGE, HeroId.OBSIDIAN_KING -> {
            val diamond = Path().apply {
                moveTo(cx, h * 0.65f)
                lineTo(cx + w * 0.055f, h * 0.71f)
                lineTo(cx, h * 0.77f)
                lineTo(cx - w * 0.055f, h * 0.71f)
                close()
            }
            drawPath(diamond, trimColor)
            drawPath(diamond, InkBlack, style = Stroke(w * 0.016f))
        }
        else -> Unit
    }
}

private fun DrawScope.drawForeheadAccent(
    cx: Float,
    h: Float,
    w: Float,
    heroId: HeroId?,
    isDreadStyle: Boolean,
    trimColor: Color,
    glowColor: Color
) {
    if (isDreadStyle) {
        // Ornate winged sovereign crown
        val crown = Path().apply {
            moveTo(cx - w * 0.19f, h * 0.20f)
            lineTo(cx - w * 0.16f, h * 0.07f)
            lineTo(cx - w * 0.06f, h * 0.14f)
            lineTo(cx, h * 0.04f)
            lineTo(cx + w * 0.06f, h * 0.14f)
            lineTo(cx + w * 0.16f, h * 0.07f)
            lineTo(cx + w * 0.19f, h * 0.20f)
            close()
        }
        drawPath(crown, ActionGold)
        drawPath(crown, InkBlack, style = Stroke(width = w * 0.023f, join = StrokeJoin.Round))
        drawCircle(DoomEmerald, radius = w * 0.024f, center = Offset(cx, h * 0.145f))
    }
    if (heroId == HeroId.CRIMSON_HEX) {
        // Iconic mystic crimson M-crown
        val tiara = Path().apply {
            moveTo(cx - w * 0.17f, h * 0.21f)
            lineTo(cx - w * 0.11f, h * 0.09f)
            lineTo(cx, h * 0.18f)
            lineTo(cx + w * 0.11f, h * 0.09f)
            lineTo(cx + w * 0.17f, h * 0.21f)
            lineTo(cx + w * 0.08f, h * 0.23f)
            lineTo(cx, h * 0.28f)
            lineTo(cx - w * 0.08f, h * 0.23f)
            close()
        }
        drawPath(tiara, Color(0xFFFF1744))
        drawPath(tiara, InkBlack, style = Stroke(w * 0.02f))
    }
    if (heroId == HeroId.OBSIDIAN_KING) {
        drawPath(Path().apply {
            moveTo(cx - w * 0.22f, h * 0.20f)
            lineTo(cx - w * 0.16f, h * 0.07f)
            lineTo(cx - w * 0.08f, h * 0.17f)
            close()
        }, InkBlack)
        drawPath(Path().apply {
            moveTo(cx + w * 0.22f, h * 0.20f)
            lineTo(cx + w * 0.16f, h * 0.07f)
            lineTo(cx + w * 0.08f, h * 0.17f)
            close()
        }, InkBlack)
    }
    if (heroId == HeroId.JARL_VOLT) {
        // Silver thunder helm wings
        drawPath(Path().apply {
            moveTo(cx - w * 0.26f, h * 0.24f)
            lineTo(cx - w * 0.36f, h * 0.09f)
            lineTo(cx - w * 0.19f, h * 0.17f)
            close()
        }, Color(0xFFE3F2FD))
        drawPath(Path().apply {
            moveTo(cx + w * 0.26f, h * 0.24f)
            lineTo(cx + w * 0.36f, h * 0.09f)
            lineTo(cx + w * 0.19f, h * 0.17f)
            close()
        }, Color(0xFFE3F2FD))
    }
    // Signature vertical diamond forehead gem (like the manhua chibi reference!)
    val gemColor = when {
        isDreadStyle -> DoomEmerald
        heroId == HeroId.MODINO || heroId == HeroId.CRIMSON_HEX -> Color(0xFFE53935)
        heroId == HeroId.JARL_VOLT || heroId == HeroId.SOLAR_FLARE -> ActionGold
        else -> glowColor
    }
    val gem = Path().apply {
        moveTo(cx, h * 0.215f)
        lineTo(cx + w * 0.028f, h * 0.265f)
        lineTo(cx, h * 0.315f)
        lineTo(cx - w * 0.028f, h * 0.265f)
        close()
    }
    drawPath(gem, gemColor)
    drawPath(gem, InkBlack, style = Stroke(width = w * 0.015f))
    if (heroId == HeroId.MBAPU) {
        drawCircle(InkBlack, radius = w * 0.075f, center = Offset(cx - w * 0.11f, h * 0.37f), style = Stroke(width = w * 0.02f))
        drawCircle(InkBlack, radius = w * 0.075f, center = Offset(cx + w * 0.11f, h * 0.37f), style = Stroke(width = w * 0.02f))
        drawLine(InkBlack, Offset(cx - w * 0.035f, h * 0.37f), Offset(cx + w * 0.035f, h * 0.37f), w * 0.02f)
    }
}

private fun DrawScope.drawExpressiveFace(
    cx: Float,
    h: Float,
    w: Float,
    isDreadStyle: Boolean,
    mood: ReactionMood,
    glowColor: Color,
    inkWidth: Float
) {
    val eyeY = h * 0.375f
    val lx = cx - w * 0.115f
    val rx = cx + w * 0.115f
    val eyeInk = Stroke(width = inkWidth * 0.72f, cap = StrokeCap.Round)
    val pupilColor = when {
        mood == ReactionMood.RAGE -> Color(0xFFFFEA00)
        isDreadStyle -> glowColor
        else -> InkBlack
    }

    when (mood) {
        ReactionMood.RAGE -> {
            // Slanted fury brows + glowing crimson eye recesses + roaring jagged mouth!
            drawLine(InkBlack, Offset(lx - w * 0.075f, eyeY - h * 0.075f), Offset(lx + w * 0.065f, eyeY - h * 0.018f), inkWidth * 0.9f, StrokeCap.Round)
            drawLine(InkBlack, Offset(rx + w * 0.075f, eyeY - h * 0.075f), Offset(rx - w * 0.065f, eyeY - h * 0.018f), inkWidth * 0.9f, StrokeCap.Round)
            drawOval(Color(0xFF3E0008), Offset(lx - w * 0.062f, eyeY - h * 0.024f), Size(w * 0.124f, h * 0.052f))
            drawOval(Color(0xFF3E0008), Offset(rx - w * 0.062f, eyeY - h * 0.024f), Size(w * 0.124f, h * 0.052f))
            drawCircle(pupilColor, radius = w * 0.024f, center = Offset(lx + w * 0.01f, eyeY))
            drawCircle(pupilColor, radius = w * 0.024f, center = Offset(rx - w * 0.01f, eyeY))
            // Jagged angry shout mouth with teeth bar
            val mouth = Path().apply {
                moveTo(cx - w * 0.10f, h * 0.46f)
                lineTo(cx + w * 0.10f, h * 0.46f)
                lineTo(cx + w * 0.08f, h * 0.54f)
                lineTo(cx - w * 0.08f, h * 0.54f)
                close()
            }
            drawPath(mouth, Color(0xFF2B0004))
            drawLine(InkWhite, Offset(cx - w * 0.075f, h * 0.478f), Offset(cx + w * 0.075f, h * 0.478f), w * 0.022f)
            drawPath(mouth, InkBlack, style = eyeInk)
        }
        ReactionMood.CRY -> {
            // Sad upturned brows + bright cyan waterfall tear streams + wobbly pout!
            drawLine(InkBlack, Offset(lx - w * 0.065f, eyeY - h * 0.03f), Offset(lx + w * 0.05f, eyeY - h * 0.075f), inkWidth * 0.68f, StrokeCap.Round)
            drawLine(InkBlack, Offset(rx + w * 0.065f, eyeY - h * 0.03f), Offset(rx - w * 0.05f, eyeY - h * 0.075f), inkWidth * 0.68f, StrokeCap.Round)
            // Waterfall tears
            drawRect(Color(0xFF4FC3F7).copy(alpha = 0.85f), Offset(lx - w * 0.035f, eyeY + h * 0.01f), Size(w * 0.07f, h * 0.18f))
            drawRect(Color(0xFF4FC3F7).copy(alpha = 0.85f), Offset(rx - w * 0.035f, eyeY + h * 0.01f), Size(w * 0.07f, h * 0.18f))
            drawLine(InkBlack, Offset(lx - w * 0.055f, eyeY), Offset(lx + w * 0.055f, eyeY), inkWidth * 0.72f, StrokeCap.Round)
            drawLine(InkBlack, Offset(rx - w * 0.055f, eyeY), Offset(rx + w * 0.055f, eyeY), inkWidth * 0.72f, StrokeCap.Round)
            // Trembling frown
            drawArc(InkBlack, 200f, 140f, false, Offset(cx - w * 0.075f, h * 0.46f), Size(w * 0.15f, h * 0.065f), style = eyeInk)
        }
        ReactionMood.COOL -> {
            // Iconic anime dark sunglasses with white diagonal sheen + smug half-grin!
            val leftLens = Path().apply {
                moveTo(lx - w * 0.095f, eyeY - h * 0.042f)
                lineTo(cx - w * 0.015f, eyeY - h * 0.042f)
                lineTo(cx - w * 0.035f, eyeY + h * 0.048f)
                lineTo(lx - w * 0.075f, eyeY + h * 0.048f)
                close()
            }
            val rightLens = Path().apply {
                moveTo(cx + w * 0.015f, eyeY - h * 0.042f)
                lineTo(rx + w * 0.095f, eyeY - h * 0.042f)
                lineTo(rx + w * 0.075f, eyeY + h * 0.048f)
                lineTo(cx + w * 0.035f, eyeY + h * 0.048f)
                close()
            }
            drawPath(leftLens, Color(0xFF0E131D))
            drawPath(rightLens, Color(0xFF0E131D))
            drawLine(InkBlack, Offset(cx - w * 0.02f, eyeY - h * 0.028f), Offset(cx + w * 0.02f, eyeY - h * 0.028f), w * 0.024f)
            drawLine(Color.White.copy(alpha = 0.85f), Offset(lx - w * 0.055f, eyeY - h * 0.03f), Offset(lx + w * 0.005f, eyeY + h * 0.03f), w * 0.020f, StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.85f), Offset(rx - w * 0.045f, eyeY - h * 0.03f), Offset(rx + w * 0.015f, eyeY + h * 0.03f), w * 0.020f, StrokeCap.Round)
            drawArc(InkBlack, 10f, 145f, false, Offset(cx - w * 0.06f, h * 0.45f), Size(w * 0.14f, h * 0.055f), style = eyeInk)
        }
        ReactionMood.HURT -> {
            drawLine(InkBlack, Offset(lx - w * 0.055f, eyeY - h * 0.028f), Offset(lx + w * 0.045f, eyeY), inkWidth * 0.8f, StrokeCap.Round)
            drawLine(InkBlack, Offset(lx + w * 0.045f, eyeY), Offset(lx - w * 0.055f, eyeY + h * 0.028f), inkWidth * 0.8f, StrokeCap.Round)
            drawLine(InkBlack, Offset(rx + w * 0.055f, eyeY - h * 0.028f), Offset(rx - w * 0.045f, eyeY), inkWidth * 0.8f, StrokeCap.Round)
            drawLine(InkBlack, Offset(rx - w * 0.045f, eyeY), Offset(rx + w * 0.055f, eyeY + h * 0.028f), inkWidth * 0.8f, StrokeCap.Round)
            drawCircle(InkBlack, radius = w * 0.042f, center = Offset(cx, h * 0.49f), style = eyeInk)
        }
        ReactionMood.PANIC, ReactionMood.SHOCK -> {
            drawCircle(InkWhite, radius = w * 0.062f, center = Offset(lx, eyeY))
            drawCircle(InkBlack, radius = w * 0.062f, center = Offset(lx, eyeY), style = Stroke(width = inkWidth * 0.55f))
            drawCircle(pupilColor, radius = w * 0.02f, center = Offset(lx, eyeY))
            drawCircle(InkWhite, radius = w * 0.062f, center = Offset(rx, eyeY))
            drawCircle(InkBlack, radius = w * 0.062f, center = Offset(rx, eyeY), style = Stroke(width = inkWidth * 0.55f))
            drawCircle(pupilColor, radius = w * 0.02f, center = Offset(rx, eyeY))
            drawOval(InkBlack, Offset(cx - w * 0.055f, h * 0.46f), Size(w * 0.11f, h * 0.075f))
        }
        ReactionMood.ATTACK, ReactionMood.FLEX -> {
            drawLine(InkBlack, Offset(lx - w * 0.07f, eyeY - h * 0.065f), Offset(lx + w * 0.05f, eyeY - h * 0.03f), inkWidth * 0.72f, StrokeCap.Round)
            drawLine(InkBlack, Offset(rx + w * 0.07f, eyeY - h * 0.065f), Offset(rx - w * 0.05f, eyeY - h * 0.03f), inkWidth * 0.72f, StrokeCap.Round)
            drawOval(InkWhite, Offset(lx - w * 0.055f, eyeY - h * 0.018f), Size(w * 0.11f, h * 0.036f))
            drawOval(InkBlack, Offset(lx - w * 0.055f, eyeY - h * 0.018f), Size(w * 0.11f, h * 0.036f), style = Stroke(width = inkWidth * 0.52f))
            drawCircle(pupilColor, radius = w * 0.018f, center = Offset(lx, eyeY))
            drawOval(InkWhite, Offset(rx - w * 0.055f, eyeY - h * 0.018f), Size(w * 0.11f, h * 0.036f))
            drawOval(InkBlack, Offset(rx - w * 0.055f, eyeY - h * 0.018f), Size(w * 0.11f, h * 0.036f), style = Stroke(width = inkWidth * 0.52f))
            drawCircle(pupilColor, radius = w * 0.018f, center = Offset(rx, eyeY))
            drawArc(InkBlack, 0f, 180f, false, Offset(cx - w * 0.08f, h * 0.44f), Size(w * 0.16f, h * 0.07f), style = eyeInk)
        }
        else -> {
            // Iconic smug squinted manhua eyes + raised mischievous brows + cute :3 snicker!
            drawArc(InkBlack, 200f, 140f, false, Offset(lx - w * 0.065f, eyeY - h * 0.075f), Size(w * 0.12f, h * 0.055f), style = Stroke(width = inkWidth * 0.62f, cap = StrokeCap.Round))
            drawArc(InkBlack, 200f, 140f, false, Offset(rx - w * 0.055f, eyeY - h * 0.075f), Size(w * 0.12f, h * 0.055f), style = Stroke(width = inkWidth * 0.62f, cap = StrokeCap.Round))
            drawOval(if (isDreadStyle) Color(0xFF0A241C) else InkWhite, Offset(lx - w * 0.06f, eyeY - h * 0.017f), Size(w * 0.12f, h * 0.034f))
            drawOval(InkBlack, Offset(lx - w * 0.06f, eyeY - h * 0.017f), Size(w * 0.12f, h * 0.034f), style = Stroke(width = inkWidth * 0.5f))
            drawCircle(pupilColor, radius = w * 0.018f, center = Offset(lx + w * 0.015f, eyeY))
            drawOval(if (isDreadStyle) Color(0xFF0A241C) else InkWhite, Offset(rx - w * 0.06f, eyeY - h * 0.017f), Size(w * 0.12f, h * 0.034f))
            drawOval(InkBlack, Offset(rx - w * 0.06f, eyeY - h * 0.017f), Size(w * 0.12f, h * 0.034f), style = Stroke(width = inkWidth * 0.5f))
            drawCircle(pupilColor, radius = w * 0.018f, center = Offset(rx + w * 0.015f, eyeY))
            drawLine(InkBlack, Offset(cx, eyeY + h * 0.04f), Offset(cx - w * 0.008f, eyeY + h * 0.068f), w * 0.014f, StrokeCap.Round)
            drawArc(InkBlack, 0f, 175f, false, Offset(cx - w * 0.055f, h * 0.455f), Size(w * 0.056f, h * 0.040f), style = Stroke(width = inkWidth * 0.58f, cap = StrokeCap.Round))
            drawArc(InkBlack, 5f, 175f, false, Offset(cx - w * 0.001f, h * 0.455f), Size(w * 0.056f, h * 0.040f), style = Stroke(width = inkWidth * 0.58f, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.drawMoodPropsAndHands(
    cx: Float,
    h: Float,
    w: Float,
    bodyColor: Color,
    isDreadStyle: Boolean,
    hitFlash: Boolean,
    mood: ReactionMood,
    breath: Float,
    inkWidth: Float
) {
    when (mood) {
        ReactionMood.RAGE -> {
            // Iconic pulsing red anime anger vein mark (💢) on upper right forehead!
            val vx = cx + w * 0.25f
            val vy = h * 0.17f
            val vr = w * (0.048f + breath * 0.015f)
            val veinCol = Color(0xFFFF1744)
            drawArc(veinCol, 190f, 80f, false, Offset(vx - vr * 1.4f, vy - vr * 1.4f), Size(vr * 1.4f, vr * 1.4f), style = Stroke(w * 0.025f, cap = StrokeCap.Round))
            drawArc(veinCol, 280f, 80f, false, Offset(vx, vy - vr * 1.4f), Size(vr * 1.4f, vr * 1.4f), style = Stroke(w * 0.025f, cap = StrokeCap.Round))
            drawArc(veinCol, 10f, 80f, false, Offset(vx, vy), Size(vr * 1.4f, vr * 1.4f), style = Stroke(w * 0.025f, cap = StrokeCap.Round))
            drawArc(veinCol, 100f, 80f, false, Offset(vx - vr * 1.4f, vy), Size(vr * 1.4f, vr * 1.4f), style = Stroke(w * 0.025f, cap = StrokeCap.Round))
            // Steam puffs blasting off both ears!
            drawCircle(Color.White.copy(alpha = 0.85f), radius = w * (0.055f + breath * 0.02f), center = Offset(cx - w * 0.34f, h * 0.30f - breath * 8f))
            drawCircle(Color.White.copy(alpha = 0.85f), radius = w * (0.055f + breath * 0.02f), center = Offset(cx + w * 0.34f, h * 0.30f - breath * 8f))
        }
        ReactionMood.SMIRK, ReactionMood.LAUGH, ReactionMood.FLEX, ReactionMood.COOL -> {
            // Signature cheeky hand-over-mouth snicker pose!
            val handOffsetY = if (mood == ReactionMood.LAUGH) -h * 0.022f * breath else 0f
            val armColor = if (hitFlash) Color.White else if (isDreadStyle) Color(0xFF99A7B8) else Color(0xFFFFF3E6)
            val sleeve = Path().apply {
                moveTo(cx - w * 0.26f, h * 0.78f)
                lineTo(cx - w * 0.08f, h * 0.56f + handOffsetY)
                lineTo(cx + w * 0.01f, h * 0.62f + handOffsetY)
                lineTo(cx - w * 0.14f, h * 0.84f)
                close()
            }
            drawPath(sleeve, if (isDreadStyle) DoomEmerald else bodyColor)
            drawPath(sleeve, InkBlack, style = Stroke(width = inkWidth * 0.78f))
            drawOval(armColor, Offset(cx - w * 0.07f, h * 0.49f + handOffsetY), Size(w * 0.13f, h * 0.11f))
            drawOval(InkBlack, Offset(cx - w * 0.07f, h * 0.49f + handOffsetY), Size(w * 0.13f, h * 0.11f), style = Stroke(width = inkWidth * 0.72f))
            drawLine(ActionGold, Offset(cx - w * 0.09f, h * 0.58f + handOffsetY), Offset(cx + w * 0.01f, h * 0.61f + handOffsetY), w * 0.024f, StrokeCap.Round)
        }
        ReactionMood.ATTACK -> {
            drawCircle(ActionGold, radius = w * 0.045f, center = Offset(cx + (if (isDreadStyle) -w * 0.34f else w * 0.34f), h * 0.19f))
            drawCircle(InkWhite, radius = w * 0.02f, center = Offset(cx + (if (isDreadStyle) -w * 0.34f else w * 0.34f), h * 0.19f))
        }
        ReactionMood.PANIC, ReactionMood.SHOCK -> {
            drawOval(DoomShieldCyan, Offset(cx + w * 0.23f, h * 0.20f), Size(w * 0.065f, h * 0.12f))
            drawOval(InkBlack, Offset(cx + w * 0.23f, h * 0.20f), Size(w * 0.065f, h * 0.12f), style = Stroke(w * 0.015f))
        }
        else -> Unit
    }
}
