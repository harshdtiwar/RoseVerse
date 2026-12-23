package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ImageUtils
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.RoseVerseSfx
import com.example.ui.theme.RoseVerseTokens
import com.example.ui.theme.rememberMascotBob
import com.example.ui.theme.shimmerSweep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Playful Duolingo-inspired tactile 3D button with raised bottom edge, press bounce, haptic & optional SFX.
 */
@Composable
fun Playful3DButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    shadowColor: Color = RoseVerseTokens.extra.roseDeep,
    contentColor: Color = Color.White,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current

    val offsetY by animateDpAsState(
        targetValue = if (pressed && enabled) 3.5.dp else 0.dp,
        animationSpec = tween(durationMillis = 100),
        label = "btn_depth"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !motion.reducedMotion) 0.97f else 1f,
        animationSpec = tween(durationMillis = 110),
        label = "btn_scale"
    )

    val actualBg = if (enabled) containerColor else MaterialTheme.colorScheme.surfaceVariant
    val actualShadow = if (enabled) shadowColor else MaterialTheme.colorScheme.outline
    val actualContent = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = if (enabled) shadowColor.copy(alpha = 0.85f) else MaterialTheme.colorScheme.outline
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .heightIn(min = 52.dp)
            .scale(scale)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled
            ) {
                RoseVerseSfx.pop(haptic, motion.soundEnabled)
                onClick()
            }
    ) {
        // 3D base shadow slab with crisp outer outline
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 4.dp)
                .clip(shape)
                .background(actualShadow)
                .border(1.75.dp, outlineColor, shape)
        )
        // Raised glossy top face with crisp contrast outline
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = offsetY)
                .padding(bottom = 4.dp)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(
                                red = (actualBg.red + 0.08f).coerceAtMost(1f),
                                green = (actualBg.green + 0.08f).coerceAtMost(1f),
                                blue = (actualBg.blue + 0.08f).coerceAtMost(1f),
                                alpha = 1f
                            ),
                            actualBg
                        )
                    )
                )
                .border(2.dp, Color.White.copy(alpha = if (RoseVerseTokens.extra.isDark) 0.28f else 0.72f), shape)
                .border(1.dp, outlineColor.copy(alpha = 0.45f), shape)
                .heightIn(min = 50.dp)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = actualContent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = actualContent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Rounded RoseVerse card with soft M3 surface elevation and delicate border.
 */
@Composable
fun RoseCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = RoseVerseTokens.extra.cardBorder,
    borderWidth: Dp = 2.dp,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    val clickMod = if (onClick != null) {
        Modifier.clickable {
            RoseVerseSfx.cardOpen(haptic, motion.soundEnabled)
            onClick()
        }
    } else Modifier
    Surface(
        modifier = modifier.clip(shape).then(clickMod),
        shape = shape,
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor),
        tonalElevation = 1.dp,
        shadowElevation = 2.dp
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

/**
 * Safe avatar renderer for real uploaded profile photos (Base64 data URI or URL),
 * falling back cleanly to a pastel monogram initial. Never invents random faces.
 */
@Composable
fun SafeAvatarImage(
    name: String,
    photoData: String?,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    borderColor: Color? = null,
    borderWidth: Dp = 2.dp
) {
    val extra = RoseVerseTokens.extra
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "R"
    val pastelPalette = listOf(
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer,
        extra.lavenderContainer to MaterialTheme.colorScheme.onSecondaryContainer,
        extra.mintContainer to extra.mint,
        extra.skyContainer to extra.sky,
        extra.peachContainer to extra.peach
    )
    val paletteIdx = kotlin.math.abs(name.hashCode()) % pastelPalette.size
    val (bg, fg) = pastelPalette[paletteIdx]

    val decodedBitmap by produceState<android.graphics.Bitmap?>(initialValue = null, key1 = photoData) {
        value = if (!photoData.isNullOrBlank() && photoData.startsWith("data:image")) {
            withContext(Dispatchers.Default) { ImageUtils.decodeDataUri(photoData) }
        } else null
    }

    val ringMod = if (borderColor != null) {
        Modifier.border(borderWidth, borderColor, CircleShape).padding(borderWidth)
    } else Modifier

    Box(
        modifier = modifier.size(size).then(ringMod).clip(CircleShape).background(bg),
        contentAlignment = Alignment.Center
    ) {
        when {
            decodedBitmap != null -> {
                Image(
                    bitmap = decodedBitmap!!.asImageBitmap(),
                    contentDescription = "$name profile photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            !photoData.isNullOrBlank() && photoData.startsWith("http") -> {
                AsyncImage(
                    model = photoData,
                    contentDescription = "$name profile photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = fg
                )
            }
        }
    }
}

/**
 * Safe photo renderer for class memories, submissions, and spotlight attachments.
 */
@Composable
fun SafeMediaImage(
    mediaData: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val decodedBitmap by produceState<android.graphics.Bitmap?>(initialValue = null, key1 = mediaData) {
        value = if (!mediaData.isNullOrBlank() && mediaData.startsWith("data:image")) {
            withContext(Dispatchers.Default) { ImageUtils.decodeDataUri(mediaData) }
        } else null
    }

    Box(
        modifier = modifier.clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        when {
            decodedBitmap != null -> Image(
                bitmap = decodedBitmap!!.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            !mediaData.isNullOrBlank() && mediaData.startsWith("http") -> AsyncImage(
                model = mediaData,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            else -> Image(
                painter = painterResource(R.drawable.img_star_empty),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Styled text highlighting @Mentions and clickable #Hashtags in RoseVerse accent colors.
 */
@Suppress("DEPRECATION")
@Composable
fun MentionHashtagText(
    text: String,
    modifier: Modifier = Modifier,
    baseColor: Color = MaterialTheme.colorScheme.onSurface,
    onHashtagClick: (String) -> Unit = {}
) {
    val mentionColor = RoseVerseTokens.extra.lavender
    val tagColor = MaterialTheme.colorScheme.primary
    val annotated = remember(text, baseColor, mentionColor, tagColor) {
        buildAnnotatedString {
            append(text)
            addStyle(SpanStyle(color = baseColor), 0, text.length)
            Regex("#([A-Za-z0-9_]{2,32})").findAll(text).forEach { m ->
                addStyle(SpanStyle(color = tagColor, fontWeight = FontWeight.Bold), m.range.first, m.range.last + 1)
                addStringAnnotation("HASHTAG", m.groupValues[1].lowercase(), m.range.first, m.range.last + 1)
            }
            Regex("@([A-Za-z0-9_]+(?:\\s+[A-Za-z0-9_]+)?)").findAll(text).forEach { m ->
                addStyle(SpanStyle(color = mentionColor, fontWeight = FontWeight.Bold), m.range.first, m.range.last + 1)
            }
        }
    }
    ClickableText(
        text = annotated,
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier,
        onClick = { offset ->
            annotated.getStringAnnotations("HASHTAG", offset, offset).firstOrNull()?.let { ann ->
                onHashtagClick(ann.item)
            }
        }
    )
}

/**
 * Illustrated empty state using our generated 2D cartoon artwork.
 */
@Composable
fun RoseEmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    @DrawableRes illustrationRes: Int = R.drawable.img_star_empty,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val bobY = rememberMascotBob(amplitudeDp = 5f, durationMs = 2600)
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AnimatedRoseMascot(
            size = 128.dp,
            mood = MascotMood.GUIDE,
            showBook = false,
            showGlasses = false,
            showGroundShadow = true,
            contentDescriptionText = title
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(4.dp))
            Playful3DButton(
                text = actionLabel,
                onClick = onAction,
                containerColor = RoseVerseTokens.extra.lavender,
                shadowColor = RoseVerseTokens.extra.lavenderDeep,
                modifier = Modifier.width(220.dp)
            )
        }
    }
}

@Composable
fun RoseErrorState(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    RoseCard(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        containerColor = MaterialTheme.colorScheme.errorContainer,
        borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = "Error",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = TextAlign.Center
            )
            if (onRetry != null) {
                Playful3DButton(
                    text = "Try Again",
                    onClick = onRetry,
                    icon = Icons.Rounded.Refresh,
                    containerColor = MaterialTheme.colorScheme.error,
                    shadowColor = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                    modifier = Modifier.width(160.dp)
                )
            }
        }
    }
}

@Composable
fun ShimmerCardPlaceholder(modifier: Modifier = Modifier, height: Dp = 110.dp) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(tween(900), repeatMode = androidx.compose.animation.core.RepeatMode.Reverse),
        label = "shimmer_alpha"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .alpha(alpha)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            )
    )
}

@Composable
fun RoseTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    subtitle: String? = null,
    actions: @Composable () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.75.dp, RoseVerseTokens.extra.cardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.padding(end = 10.dp)
            ) {
                IconButton(
                    onClick = {
                        RoseVerseSfx.popupClose(motion.soundEnabled)
                        RoseVerseSfx.tap(haptic, false)
                        onBack()
                    },
                    modifier = Modifier.testTag("back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        } else {
            Spacer(Modifier.width(4.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        actions()
    }
}

@Composable
fun RoleBadgeChip(role: String, modifier: Modifier = Modifier) {
    val isTeacher = role == "teacher"
    val extra = RoseVerseTokens.extra
    val bg = if (isTeacher) extra.goldContainer else extra.lavenderContainer
    val fg = if (isTeacher) Color(0xFFFFE58F) else Color(0xFFEDE4FF)
    val border = if (isTeacher) extra.gold else extra.lavender
    val label = if (isTeacher) "Teacher" else "Class 7 – Rose"
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.75.dp, border.copy(alpha = 0.85f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}
