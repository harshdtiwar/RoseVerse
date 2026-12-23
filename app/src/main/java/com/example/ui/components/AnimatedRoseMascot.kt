package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.RoseVerseSfx
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure animated vector mascot faithful to the user's two pink flower screenshots:
 * - Plump 6-petal pastel pink blossom with warm rose outline & top glossy arc
 * - Green stem + two expressive leaf arms
 * - Optional round dark spectacles + open blue-covered book (Bookworm/Teacher look)
 * - Blinking glossy eyes, rosy cheeks, waving/swaying animation, tap-to-giggle bounce
 */
enum class MascotMood(val key: String, val label: String, val emoji: String) {
    HAPPY("happy", "Happy Bloom", "🌸"),
    BOOKWORM("bookworm", "Bookworm", "🤓"),
    WAVE("wave", "Friendly Wave", "👋"),
    GUIDE("guide", "Garden Guide", "✨"),
    CELEBRATE("celebrate", "Cheer Star", "🎉"),
    THINK("think", "Thinking", "💭"),
    CHAT("chat", "Chat Buddy", "💬")
}

fun mascotMoodFromKey(key: String?): MascotMood =
    MascotMood.entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: MascotMood.HAPPY

@Composable
fun AnimatedRoseMascot(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    mood: MascotMood = MascotMood.HAPPY,
    showGlasses: Boolean = mood == MascotMood.BOOKWORM || mood == MascotMood.THINK,
    showBook: Boolean = mood == MascotMood.BOOKWORM,
    showSparkles: Boolean = true,
    showGroundShadow: Boolean = false,
    contentDescriptionText: String = "RoseVerse Flower Mascot",
    interactive: Boolean = true,
    onTap: (() -> Unit)? = null
) {
    val motion = LocalMotionSettings.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val bounce = remember { Animatable(1f) }
    val wiggle = remember { Animatable(0f) }

    val t = if (motion.reducedMotion) 0.15f else {
        val inf = rememberInfiniteTransition(label = "rose_mascot_anim")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "mascot_cycle"
        )
        p
    }

    val interactionSource = remember { MutableInteractionSource() }
    val clickMod = if (interactive) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null
        ) {
            RoseVerseSfx.mascotGiggle(haptic, motion.soundEnabled)
            scope.launch {
                launch {
                    bounce.snapTo(1.18f)
                    bounce.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium))
                }
                launch {
                    wiggle.snapTo(10f)
                    wiggle.animateTo(0f, spring(dampingRatio = 0.36f, stiffness = Spring.StiffnessLow))
                }
            }
            onTap?.invoke()
        }
    } else Modifier

    val breath = if (motion.reducedMotion) 1f else 1f + 0.032f * sin(t * 2f * PI).toFloat()
    val bobY = if (motion.reducedMotion) 0f else {
        val amp = if (mood == MascotMood.CELEBRATE) 0.045f else 0.022f
        sin(t * 2f * PI).toFloat() * amp
    }
    val headTilt = if (motion.reducedMotion) 0f else {
        when (mood) {
            MascotMood.WAVE, MascotMood.CELEBRATE -> sin(t * 4f * PI).toFloat() * 5.5f
            MascotMood.THINK -> -4.5f + sin(t * 2f * PI).toFloat() * 2.5f
            else -> sin(t * 2f * PI).toFloat() * 2.8f
        }
    }
    val blink = !motion.reducedMotion && (t > 0.88f && t < 0.93f)

    val petalPath = remember { Path() }
    val leftLeafPath = remember { Path() }
    val rightLeafPath = remember { Path() }
    val smilePath = remember { Path() }
    val bookPath = remember { Path() }
    val starPath = remember { Path() }

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = contentDescriptionText }
            .then(clickMod)
            .graphicsLayer {
                scaleX = bounce.value
                scaleY = bounce.value
                rotationZ = wiggle.value
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.50f
            val baseY = h * (0.45f + bobY)
            val r = minOf(w, h)

            val petalFill = Color(0xFFFF98BA)
            val petalShade = Color(0xFFFF82AC)
            val petalOutline = Color(0xFFEC4B84)
            val stemFill = Color(0xFF53BF69)
            val stemOutline = Color(0xFF349348)
            val leafHighlight = Color(0xFF70D181)
            val faceDark = Color(0xFF2D192E)
            val cheekPink = Color(0xFFFF7A9D)

            // Optional soft ground shadow
            if (showGroundShadow) {
                drawOval(
                    color = Color(0xFF20102A).copy(alpha = 0.28f),
                    topLeft = Offset(cx - r * 0.24f, h * 0.88f),
                    size = Size(r * 0.48f, r * 0.085f)
                )
            }

            // Soft magical halo behind mascot
            drawCircle(
                color = Color(0xFFFFC1D8).copy(alpha = 0.16f + 0.06f * sin(t * 2f * PI).toFloat()),
                radius = r * 0.44f,
                center = Offset(cx, baseY)
            )

            // --- Stem & Leaf Arms (anchored below head) ---
            val sway = if (motion.reducedMotion) 0f else sin(t * 2f * PI).toFloat() * 7f
            val waveArm = if (mood == MascotMood.WAVE || mood == MascotMood.CELEBRATE || mood == MascotMood.GUIDE) {
                sin(t * 6f * PI).toFloat() * 14f
            } else sway

            // Left leaf arm
            rotate(degrees = -12f - sway * 0.6f, pivot = Offset(cx - r * 0.04f, baseY + r * 0.27f)) {
                leftLeafPath.reset()
                leftLeafPath.moveTo(cx - r * 0.02f, baseY + r * 0.28f)
                leftLeafPath.cubicTo(
                    cx - r * 0.22f, baseY + r * 0.29f,
                    cx - r * 0.34f, baseY + r * 0.17f,
                    cx - r * 0.39f, baseY + r * 0.11f
                )
                leftLeafPath.cubicTo(
                    cx - r * 0.26f, baseY + r * 0.06f,
                    cx - r * 0.11f, baseY + r * 0.15f,
                    cx - r * 0.02f, baseY + r * 0.26f
                )
                leftLeafPath.close()
                drawPath(leftLeafPath, stemFill)
                drawPath(leftLeafPath, stemOutline, style = Stroke(width = r * 0.018f, join = StrokeJoin.Round))
                drawLine(
                    leafHighlight,
                    Offset(cx - r * 0.08f, baseY + r * 0.25f),
                    Offset(cx - r * 0.30f, baseY + r * 0.14f),
                    strokeWidth = r * 0.016f,
                    cap = StrokeCap.Round
                )
            }

            // Right leaf arm (waves happily in WAVE/GUIDE/CELEBRATE moods!)
            rotate(degrees = 10f + waveArm, pivot = Offset(cx + r * 0.04f, baseY + r * 0.27f)) {
                rightLeafPath.reset()
                rightLeafPath.moveTo(cx + r * 0.02f, baseY + r * 0.28f)
                rightLeafPath.cubicTo(
                    cx + r * 0.22f, baseY + r * 0.29f,
                    cx + r * 0.34f, baseY + r * 0.17f,
                    cx + r * 0.39f, baseY + r * 0.11f
                )
                rightLeafPath.cubicTo(
                    cx + r * 0.26f, baseY + r * 0.06f,
                    cx + r * 0.11f, baseY + r * 0.15f,
                    cx + r * 0.02f, baseY + r * 0.26f
                )
                rightLeafPath.close()
                drawPath(rightLeafPath, stemFill)
                drawPath(rightLeafPath, stemOutline, style = Stroke(width = r * 0.018f, join = StrokeJoin.Round))
                drawLine(
                    leafHighlight,
                    Offset(cx + r * 0.08f, baseY + r * 0.25f),
                    Offset(cx + r * 0.30f, baseY + r * 0.14f),
                    strokeWidth = r * 0.016f,
                    cap = StrokeCap.Round
                )
            }

            // Thick rounded green trapezoid stem (exact silhouette of Screenshot 2!)
            val stemPath = petalPath.apply {
                reset()
                moveTo(cx - r * 0.095f, baseY + r * 0.22f)
                lineTo(cx + r * 0.095f, baseY + r * 0.22f)
                lineTo(cx + r * 0.145f, baseY + r * 0.45f)
                quadraticTo(cx, baseY + r * 0.485f, cx - r * 0.145f, baseY + r * 0.45f)
                close()
            }
            drawPath(stemPath, stemFill)
            drawPath(stemPath, stemOutline, style = Stroke(width = r * 0.018f, join = StrokeJoin.Round))
            // Center stem rib
            drawLine(
                stemOutline.copy(alpha = 0.6f),
                Offset(cx, baseY + r * 0.24f),
                Offset(cx, baseY + r * 0.45f),
                strokeWidth = r * 0.014f,
                cap = StrokeCap.Round
            )

            // --- Plump 6-Petal Pink Flower Head (faithful to both screenshots!) ---
            rotate(degrees = headTilt, pivot = Offset(cx, baseY)) {
                scale(scaleX = breath, scaleY = breath, pivot = Offset(cx, baseY)) {
                    val petalOrbit = r * 0.195f
                    val petalR = r * 0.168f
                    val angles = listOf(-90.0, -30.0, 30.0, 90.0, 150.0, 210.0)

                    // Outer dark rose border pass (creates seamless plump cartoon flower outline!)
                    drawCircle(petalOutline, radius = r * 0.255f, center = Offset(cx, baseY))
                    angles.forEach { deg ->
                        val rad = deg * PI / 180.0
                        val px = cx + (cos(rad) * petalOrbit).toFloat()
                        val py = baseY + (sin(rad) * petalOrbit).toFloat()
                        drawCircle(petalOutline, radius = petalR + r * 0.024f, center = Offset(px, py))
                    }

                    // Inner pastel pink fill pass
                    drawCircle(petalFill, radius = r * 0.245f, center = Offset(cx, baseY))
                    angles.forEach { deg ->
                        val rad = deg * PI / 180.0
                        val px = cx + (cos(rad) * petalOrbit).toFloat()
                        val py = baseY + (sin(rad) * petalOrbit).toFloat()
                        drawCircle(petalFill, radius = petalR, center = Offset(px, py))
                    }

                    // Top petal cute crescent highlight & darker pink center arc (signature detail from user's images!)
                    val topHighlightY = baseY - r * 0.225f
                    drawOval(
                        color = Color(0xFFE95C91).copy(alpha = 0.72f),
                        topLeft = Offset(cx - r * 0.095f, topHighlightY - r * 0.025f),
                        size = Size(r * 0.19f, r * 0.075f)
                    )
                    drawOval(
                        color = Color.White.copy(alpha = 0.76f),
                        topLeft = Offset(cx - r * 0.068f, topHighlightY - r * 0.032f),
                        size = Size(r * 0.136f, r * 0.036f)
                    )

                    // Soft blush inner crease lines on upper side petals (like Screenshot 1 & 2)
                    val creaseStroke = Stroke(width = r * 0.014f, cap = StrokeCap.Round)
                    drawArc(
                        color = petalOutline.copy(alpha = 0.65f),
                        startAngle = 195f,
                        sweepAngle = 55f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.22f, baseY - r * 0.19f),
                        size = Size(r * 0.18f, r * 0.18f),
                        style = creaseStroke
                    )
                    drawArc(
                        color = petalOutline.copy(alpha = 0.65f),
                        startAngle = 290f,
                        sweepAngle = 55f,
                        useCenter = false,
                        topLeft = Offset(cx + r * 0.04f, baseY - r * 0.19f),
                        size = Size(r * 0.18f, r * 0.18f),
                        style = creaseStroke
                    )
                    // Lower subtle blush curve
                    drawArc(
                        color = petalShade,
                        startAngle = 15f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.18f, baseY + r * 0.06f),
                        size = Size(r * 0.36f, r * 0.14f),
                        style = Stroke(width = r * 0.012f, cap = StrokeCap.Round)
                    )

                    // --- Rosy Oval Cheeks ---
                    val cheekPulse = 1f + 0.06f * sin(t * 4f * PI).toFloat()
                    drawOval(
                        color = cheekPink.copy(alpha = 0.72f),
                        topLeft = Offset(cx - r * 0.225f, baseY + r * 0.018f),
                        size = Size(r * 0.095f * cheekPulse, r * 0.052f * cheekPulse)
                    )
                    drawOval(
                        color = cheekPink.copy(alpha = 0.72f),
                        topLeft = Offset(cx + r * 0.13f, baseY + r * 0.018f),
                        size = Size(r * 0.095f * cheekPulse, r * 0.052f * cheekPulse)
                    )

                    // --- Cute Expressive Eyes ---
                    val eyeY = baseY - r * 0.025f
                    val eyeSep = r * 0.095f
                    if (mood == MascotMood.CELEBRATE) {
                        // Happy joyful ^ ^ eyes
                        val happyStroke = Stroke(width = r * 0.028f, cap = StrokeCap.Round)
                        drawArc(faceDark, 200f, 140f, false, Offset(cx - eyeSep - r * 0.042f, eyeY - r * 0.03f), Size(r * 0.084f, r * 0.084f), style = happyStroke)
                        drawArc(faceDark, 200f, 140f, false, Offset(cx + eyeSep - r * 0.042f, eyeY - r * 0.03f), Size(r * 0.084f, r * 0.084f), style = happyStroke)
                    } else if (blink) {
                        val blinkStroke = Stroke(width = r * 0.026f, cap = StrokeCap.Round)
                        drawLine(faceDark, Offset(cx - eyeSep - r * 0.038f, eyeY), Offset(cx - eyeSep + r * 0.038f, eyeY), strokeWidth = blinkStroke.width, cap = StrokeCap.Round)
                        drawLine(faceDark, Offset(cx + eyeSep - r * 0.038f, eyeY), Offset(cx + eyeSep + r * 0.038f, eyeY), strokeWidth = blinkStroke.width, cap = StrokeCap.Round)
                    } else {
                        // Left eye
                        drawOval(
                            color = faceDark,
                            topLeft = Offset(cx - eyeSep - r * 0.036f, eyeY - r * 0.046f),
                            size = Size(r * 0.072f, r * 0.088f)
                        )
                        drawCircle(Color.White, radius = r * 0.017f, center = Offset(cx - eyeSep - r * 0.012f, eyeY - r * 0.018f))
                        drawCircle(Color.White.copy(alpha = 0.75f), radius = r * 0.008f, center = Offset(cx - eyeSep + r * 0.012f, eyeY + r * 0.012f))

                        // Right eye (cute wink in WAVE mood!)
                        if (mood == MascotMood.WAVE && t > 0.35f && t < 0.7f) {
                            drawArc(
                                faceDark,
                                200f,
                                140f,
                                false,
                                Offset(cx + eyeSep - r * 0.042f, eyeY - r * 0.03f),
                                Size(r * 0.084f, r * 0.084f),
                                style = Stroke(width = r * 0.026f, cap = StrokeCap.Round)
                            )
                        } else {
                            drawOval(
                                color = faceDark,
                                topLeft = Offset(cx + eyeSep - r * 0.036f, eyeY - r * 0.046f),
                                size = Size(r * 0.072f, r * 0.088f)
                            )
                            drawCircle(Color.White, radius = r * 0.017f, center = Offset(cx + eyeSep - r * 0.012f, eyeY - r * 0.018f))
                            drawCircle(Color.White.copy(alpha = 0.75f), radius = r * 0.008f, center = Offset(cx + eyeSep + r * 0.012f, eyeY + r * 0.012f))
                        }
                    }

                    // --- Optional Round Dark Glasses (exact match to Screenshot 1!) ---
                    if (showGlasses) {
                        val glassR = r * 0.088f
                        val gStroke = Stroke(width = r * 0.024f, cap = StrokeCap.Round)
                        // Subtle bright glass lens tint
                        drawCircle(Color.White.copy(alpha = 0.22f), radius = glassR, center = Offset(cx - eyeSep, eyeY))
                        drawCircle(Color.White.copy(alpha = 0.22f), radius = glassR, center = Offset(cx + eyeSep, eyeY))
                        // Frames
                        drawCircle(faceDark, radius = glassR, center = Offset(cx - eyeSep, eyeY), style = gStroke)
                        drawCircle(faceDark, radius = glassR, center = Offset(cx + eyeSep, eyeY), style = gStroke)
                        // Bridge
                        drawLine(
                            faceDark,
                            Offset(cx - eyeSep + glassR, eyeY),
                            Offset(cx + eyeSep - glassR, eyeY),
                            strokeWidth = r * 0.022f
                        )
                    }

                    // --- Happy Curved Smile ---
                    smilePath.reset()
                    val smileY = baseY + r * 0.068f
                    smilePath.moveTo(cx - r * 0.065f, smileY)
                    smilePath.quadraticTo(
                        cx,
                        smileY + r * (if (mood == MascotMood.CELEBRATE) 0.078f else 0.056f),
                        cx + r * 0.065f,
                        smileY
                    )
                    drawPath(smilePath, faceDark, style = Stroke(width = r * 0.028f, cap = StrokeCap.Round))
                }
            }

            // --- Optional Open Blue Storybook (exact match to Screenshot 1!) ---
            if (showBook) {
                val bookTilt = if (motion.reducedMotion) 0f else sin(t * 2f * PI).toFloat() * 3.5f
                val bx = cx
                val by = baseY + r * 0.295f
                rotate(degrees = bookTilt, pivot = Offset(bx, by)) {
                    // Blue hard cover
                    drawRoundRect(
                        color = Color(0xFF428AD8),
                        topLeft = Offset(bx - r * 0.205f, by - r * 0.105f),
                        size = Size(r * 0.41f, r * 0.22f),
                        cornerRadius = CornerRadius(r * 0.025f, r * 0.025f)
                    )
                    drawRoundRect(
                        color = Color(0xFF2B67AC),
                        topLeft = Offset(bx - r * 0.205f, by - r * 0.105f),
                        size = Size(r * 0.41f, r * 0.22f),
                        cornerRadius = CornerRadius(r * 0.025f, r * 0.025f),
                        style = Stroke(width = r * 0.015f)
                    )
                    // Left cream page
                    bookPath.reset()
                    bookPath.moveTo(bx - r * 0.175f, by - r * 0.088f)
                    bookPath.lineTo(bx - r * 0.008f, by - r * 0.062f)
                    bookPath.lineTo(bx - r * 0.008f, by + r * 0.086f)
                    bookPath.lineTo(bx - r * 0.175f, by + r * 0.064f)
                    bookPath.close()
                    drawPath(bookPath, Color(0xFFFFF8EC))
                    // Right cream page
                    bookPath.reset()
                    bookPath.moveTo(bx + r * 0.175f, by - r * 0.088f)
                    bookPath.lineTo(bx + r * 0.008f, by - r * 0.062f)
                    bookPath.lineTo(bx + r * 0.008f, by + r * 0.086f)
                    bookPath.lineTo(bx + r * 0.175f, by + r * 0.064f)
                    bookPath.close()
                    drawPath(bookPath, Color(0xFFFFFBF2))
                    // Center spine line
                    drawLine(
                        Color(0xFFCBBBA4),
                        Offset(bx, by - r * 0.062f),
                        Offset(bx, by + r * 0.088f),
                        strokeWidth = r * 0.012f
                    )
                }
            }

            // --- Optional Floating Sparkles / Hearts / Thought Dots ---
            if (showSparkles && !motion.reducedMotion) {
                val spAlpha = (0.45f + 0.5f * sin(t * 4f * PI).toFloat()).coerceIn(0.2f, 1f)
                drawMiniSparkle(starPath, Offset(cx - r * 0.34f, baseY - r * 0.25f), r * 0.055f, Color(0xFFFFE58F).copy(alpha = spAlpha))
                val sp2Alpha = (0.45f + 0.5f * cos(t * 4f * PI).toFloat()).coerceIn(0.2f, 1f)
                drawMiniSparkle(starPath, Offset(cx + r * 0.35f, baseY - r * 0.22f), r * 0.048f, Color(0xFFFFB2D2).copy(alpha = sp2Alpha))
                if (mood == MascotMood.THINK) {
                    drawCircle(Color(0xFFFFE58F).copy(alpha = spAlpha), radius = r * 0.025f, center = Offset(cx + r * 0.29f, baseY - r * 0.30f))
                    drawCircle(Color.White.copy(alpha = spAlpha), radius = r * 0.042f, center = Offset(cx + r * 0.36f, baseY - r * 0.38f))
                }
            }
        }
    }
}

private fun DrawScope.drawMiniSparkle(path: Path, center: Offset, radius: Float, color: Color) {
    path.reset()
    for (i in 0 until 4) {
        val a = i * PI / 2.0
        val ox = center.x + (cos(a) * radius).toFloat()
        val oy = center.y + (sin(a) * radius).toFloat()
        val mid = a + PI / 4.0
        val ix = center.x + (cos(mid) * (radius * 0.28f)).toFloat()
        val iy = center.y + (sin(mid) * (radius * 0.28f)).toFloat()
        if (i == 0) path.moveTo(ox, oy) else path.lineTo(ox, oy)
        path.lineTo(ix, iy)
    }
    path.close()
    drawPath(path, color)
}
