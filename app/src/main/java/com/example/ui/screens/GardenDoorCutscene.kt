package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AnimatedRoseMascot
import com.example.ui.components.MascotMood
import com.example.ui.components.Playful3DButton
import com.example.ui.theme.BalooFontFamily
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.RoseVerseSfx
import com.example.ui.theme.shimmerSweep
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class GuideStep(
    val mood: MascotMood,
    val badge: String,
    val title: String,
    val body: String,
    val buttonText: String
)

private val FIRST_ENTRY_STEPS = listOf(
    GuideStep(
        mood = MascotMood.WAVE,
        badge = "OPENING THE GARDEN DOOR",
        title = "Hi there! I'm Bloom!",
        body = "Step through our rose-garden cottage doors into Class 7 – Rose's cozy little universe.",
        buttonText = "Walk Inside"
    ),
    GuideStep(
        mood = MascotMood.BOOKWORM,
        badge = "YOUR SMART GUIDE",
        title = "Learn, Chat & Play!",
        body = "Read class notes, ask Riya for step-by-step explanations, share memories, and enjoy quizzes & polls together.",
        buttonText = "Show Me More"
    ),
    GuideStep(
        mood = MascotMood.CELEBRATE,
        badge = "ALL SET TO SHINE",
        title = "Welcome Home!",
        body = "Every star, birthday wish, and secret whisper waits inside. Let's explore RoseVerse!",
        buttonText = "Enter RoseVerse"
    )
)

/**
 * First-entry animated rose garden cottage door cutscene:
 * Inspired by the user's sage-green double doors, stone pathway, potted pink roses,
 * drifting rose petals, warm golden doorway light, and pure animated pink flower mascot guide.
 */
@Composable
fun GardenDoorCutscene(
    showGuideCards: Boolean = true,
    onFinished: () -> Unit
) {
    val motion = LocalMotionSettings.current
    val haptic = LocalHapticFeedback.current
    val doorOpen = remember { Animatable(0f) }
    val mascotScale = remember { Animatable(0.25f) }
    val lightGlow = remember { Animatable(0f) }
    var stepIdx by remember { mutableIntStateOf(0) }

    val petalLoop = if (motion.reducedMotion) 0.2f else {
        val inf = rememberInfiniteTransition(label = "door_petals")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
            label = "petal_t"
        )
        p
    }
    val petals = remember {
        val rng = Random(707)
        List(16) { Triple(rng.nextFloat(), rng.nextFloat(), 0.7f + rng.nextFloat() * 0.7f) }
    }

    LaunchedEffect(Unit) {
        RoseVerseSfx.doorOpen(motion.soundEnabled)
        delay(220)
        launch {
            doorOpen.animateTo(1f, tween(if (motion.reducedMotion) 180 else 1450, easing = FastOutSlowInEasing))
        }
        launch {
            delay(180)
            lightGlow.animateTo(1f, tween(1200, easing = FastOutSlowInEasing))
        }
        launch {
            delay(520)
            RoseVerseSfx.magicPortal(motion.soundEnabled)
            mascotScale.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMediumLow))
        }
        if (!showGuideCards) {
            delay(2100)
            onFinished()
        }
    }

    val openFrac = doorOpen.value
    val step = FIRST_ENTRY_STEPS[stepIdx]

    Box(modifier = Modifier.fillMaxSize()) {
        // Pure animated Rose Garden Cottage + Opening Double Doors Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Warm twilight-rose sky to garden lawn
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF47254E),
                        Color(0xFF6B355F),
                        Color(0xFF8C4E6F),
                        Color(0xFF4C5F49),
                        Color(0xFF314231)
                    )
                )
            )

            // Cozy cottage facade wall (warm cream-blush plaster)
            val houseLeft = w * 0.08f
            val houseRight = w * 0.92f
            val houseTop = h * 0.07f
            val houseBottom = h * 0.56f
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFF6D9CB), Color(0xFFE7BEA9))),
                topLeft = Offset(houseLeft, houseTop),
                size = Size(houseRight - houseLeft, houseBottom - houseTop),
                cornerRadius = CornerRadius(24f, 24f)
            )

            // Warm sunlit glow spilling through the stone steps
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFFD8A8).copy(alpha = 0.35f * lightGlow.value), Color.Transparent)
                ),
                topLeft = Offset(w * 0.14f, houseBottom),
                size = Size(w * 0.72f, h * 0.25f)
            )

            // Stepping stone garden pathway leading to the viewer
            val pathColor = Color(0xFFD8B8A2)
            for (i in 0 until 5) {
                val frac = i / 4f
                val stepY = houseBottom + h * (0.02f + frac * 0.28f)
                val stepW = w * (0.38f + frac * 0.30f)
                val stepH = h * (0.032f + frac * 0.015f)
                drawRoundRect(
                    color = pathColor.copy(alpha = 0.85f - frac * 0.1f),
                    topLeft = Offset(w * 0.5f - stepW / 2f, stepY),
                    size = Size(stepW, stepH),
                    cornerRadius = CornerRadius(24f, 24f)
                )
            }

            // Wooden Door Frame & Glowing Magical Interior
            val doorW = w * 0.44f
            val doorH = h * 0.34f
            val doorLeft = w * 0.5f - doorW / 2f
            val doorTop = houseBottom - doorH
            val halfW = doorW / 2f

            // Glowing golden universe behind opening double doors!
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFF7D6),
                        Color(0xFFFFC97A),
                        Color(0xFFE97BA8).copy(alpha = 0.9f),
                        Color(0xFF4F2B6B)
                    ),
                    center = Offset(w * 0.5f, doorTop + doorH * 0.45f),
                    radius = doorW * 0.95f
                ),
                topLeft = Offset(doorLeft, doorTop),
                size = Size(doorW, doorH),
                cornerRadius = CornerRadius(20f, 20f)
            )

            // Left & Right Sage-Green Double Cottage Doors (perspective swing open!)
            val swingW = halfW * (1f - openFrac * 0.82f)
            val perspectiveDrop = openFrac * 18f
            val leftDoorPath = Path().apply {
                moveTo(doorLeft, doorTop)
                lineTo(doorLeft + swingW, doorTop + perspectiveDrop)
                lineTo(doorLeft + swingW, doorTop + doorH - perspectiveDrop * 0.5f)
                lineTo(doorLeft, doorTop + doorH)
                close()
            }
            val rightDoorPath = Path().apply {
                moveTo(doorLeft + doorW, doorTop)
                lineTo(doorLeft + doorW - swingW, doorTop + perspectiveDrop)
                lineTo(doorLeft + doorW - swingW, doorTop + doorH - perspectiveDrop * 0.5f)
                lineTo(doorLeft + doorW, doorTop + doorH)
                close()
            }
            val doorSage = Color(0xFF8BAE98)
            val doorSageDark = Color(0xFF5D7E69)
            drawPath(leftDoorPath, doorSage)
            drawPath(leftDoorPath, doorSageDark, style = Stroke(width = 6f))
            drawPath(rightDoorPath, doorSage)
            drawPath(rightDoorPath, doorSageDark, style = Stroke(width = 6f))

            // Brass door handles
            if (swingW > 20f) {
                drawCircle(Color(0xFFFFD166), radius = 8f, center = Offset(doorLeft + swingW - 14f, doorTop + doorH * 0.52f))
                drawCircle(Color(0xFFFFD166), radius = 8f, center = Offset(doorLeft + doorW - swingW + 14f, doorTop + doorH * 0.52f))
            }

            // Outer stone door arch trim
            drawRoundRect(
                color = Color(0xFFCFA794),
                topLeft = Offset(doorLeft - 10f, doorTop - 10f),
                size = Size(doorW + 20f, doorH + 10f),
                cornerRadius = CornerRadius(24f, 24f),
                style = Stroke(width = 16f)
            )

            // Cute terracotta potted pink roses flanking the cottage door (matching Screenshot 2!)
            val potCenters = listOf(doorLeft - w * 0.13f, doorLeft + doorW + w * 0.13f)
            potCenters.forEach { px ->
                val potTop = houseBottom - h * 0.10f
                val potPath = Path().apply {
                    moveTo(px - w * 0.065f, potTop)
                    lineTo(px + w * 0.065f, potTop)
                    lineTo(px + w * 0.045f, houseBottom + 8f)
                    lineTo(px - w * 0.045f, houseBottom + 8f)
                    close()
                }
                drawPath(potPath, Color(0xFFC9785C))
                drawOval(Color(0xFF518A56), Offset(px - w * 0.09f, potTop - h * 0.07f), Size(w * 0.18f, h * 0.10f))
                drawCircle(Color(0xFFFF98BA), radius = w * 0.032f, center = Offset(px - w * 0.035f, potTop - h * 0.04f))
                drawCircle(Color(0xFFFFB2CF), radius = w * 0.036f, center = Offset(px + w * 0.015f, potTop - h * 0.06f))
                drawCircle(Color(0xFFFF7AA8), radius = w * 0.028f, center = Offset(px + w * 0.048f, potTop - h * 0.03f))
            }

            // Drifting soft pink rose petals & golden firefly sparkles
            petals.forEachIndexed { idx, (xf, yf, sz) ->
                val py = ((yf + petalLoop * (0.7f + (idx % 3) * 0.25f)) % 1f) * h
                val px = (xf + sin(petalLoop * 4f * PI + idx).toFloat() * 0.04f) * w
                val col = if (idx % 3 == 0) Color(0xFFFFE58F).copy(alpha = 0.78f) else Color(0xFFFFA5C7).copy(alpha = 0.74f)
                drawOval(col, topLeft = Offset(px, py), size = Size(16f * sz, 10f * sz))
            }
        }

        // Top Skip Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF3E1F46).copy(alpha = 0.78f),
                border = BorderStroke(1.5.dp, Color(0xFFFFD8A8).copy(alpha = 0.65f))
            ) {
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Favorite, null, tint = Color(0xFFFF98BA), modifier = Modifier.size(16.dp))
                    Text("RoseVerse", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                }
            }
            if (showGuideCards) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF3E1F46).copy(alpha = 0.75f),
                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            RoseVerseSfx.tap(haptic, motion.soundEnabled)
                            onFinished()
                        }
                        .testTag("cutscene_skip_btn")
                ) {
                    Text(
                        "Skip",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFFFE5F0),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Pure Animated Flower Mascot emerging right from the opening garden doorway!
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            AnimatedRoseMascot(
                size = 176.dp,
                mood = if (showGuideCards) step.mood else MascotMood.WAVE,
                showBook = showGuideCards && step.mood == MascotMood.BOOKWORM,
                showGlasses = showGuideCards && step.mood == MascotMood.BOOKWORM,
                showGroundShadow = true,
                modifier = Modifier.scale(mascotScale.value)
            )
            Spacer(Modifier.height(10.dp))

            if (showGuideCards) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0xFFFFF6F2),
                    border = BorderStroke(2.5.dp, Color(0xFFFF98BA)),
                    shadowElevation = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .shimmerSweep(durationMs = 2800, color = Color(0xFFFFE2EF).copy(alpha = 0.45f))
                ) {
                    AnimatedContent(
                        targetState = stepIdx,
                        transitionSpec = {
                            (fadeIn(tween(240)) + slideInVertically { 18 }) togetherWith fadeOut(tween(160))
                        },
                        label = "guide_step"
                    ) { idx ->
                        val s = FIRST_ENTRY_STEPS[idx]
                        Column(
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFFFFE4EE),
                                border = BorderStroke(1.dp, Color(0xFFF04E88).copy(alpha = 0.4f))
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, null, tint = Color(0xFFD93F87), modifier = Modifier.size(14.dp))
                                    Text(
                                        s.badge,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                                        color = Color(0xFFA0235B)
                                    )
                                }
                            }
                            Text(
                                s.title,
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = Color(0xFF3E1B3A),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                s.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF5D3C58),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(2.dp))
                            // Step indicator dots
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FIRST_ENTRY_STEPS.indices.forEach { dot ->
                                    Box(
                                        Modifier
                                            .height(8.dp)
                                            .width(if (dot == idx) 24.dp else 8.dp)
                                            .clip(CircleShape)
                                            .background(if (dot == idx) Color(0xFFE05288) else Color(0xFFE6C5D5))
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Playful3DButton(
                                text = s.buttonText,
                                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                                containerColor = Color(0xFFE05288),
                                shadowColor = Color(0xFFAB2C60),
                                onClick = {
                                    if (idx < FIRST_ENTRY_STEPS.lastIndex) {
                                        RoseVerseSfx.pageFlip(motion.soundEnabled)
                                        stepIdx = idx + 1
                                    } else {
                                        RoseVerseSfx.celebrate(haptic, motion.soundEnabled)
                                        onFinished()
                                    }
                                },
                                testTag = "cutscene_next_btn",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else {
                Text(
                    "RoseVerse",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 42.sp,
                    color = Color.White
                )
                Text(
                    "Our Little Universe",
                    fontFamily = BalooFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    color = Color(0xFFFFE4EE)
                )
            }
        }
    }
}
