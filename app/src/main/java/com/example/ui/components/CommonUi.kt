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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ImageUtils
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.RoseVerseSfx
import com.example.ui.theme.RoseVerseTokens
import com.example.ui.theme.SunburstRaysOverlay
import com.example.ui.theme.rememberMascotBob
import com.example.ui.theme.shimmerSweep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Tactile 3D glossy button with spring press bounce, specular top sheen, optional shimmer sweep, haptic & SFX.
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
    shimmer: Boolean = false,
    testTag: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current

    val offsetY by animateDpAsState(
        targetValue = if (pressed && enabled) 4.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "btn_depth"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !motion.reducedMotion) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "btn_scale"
    )

    val actualBg = if (enabled) containerColor else Color(0xFF3E3354)
    val actualShadow = if (enabled) shadowColor else Color(0xFF261E38)
    val actualContent = if (enabled) contentColor else Color(0xFFB7ABC9)
    val topHighlight = Color(
        red = (actualBg.red + 0.16f).coerceAtMost(1f),
        green = (actualBg.green + 0.14f).coerceAtMost(1f),
        blue = (actualBg.blue + 0.18f).coerceAtMost(1f),
        alpha = 1f
    )
    val bottomTone = Color(
        red = (actualBg.red * 0.88f).coerceAtLeast(0f),
        green = (actualBg.green * 0.84f).coerceAtLeast(0f),
        blue = (actualBg.blue * 0.90f).coerceAtLeast(0f),
        alpha = 1f
    )
    val outlineColor = if (enabled) shadowColor.copy(alpha = 0.92f) else Color(0xFF554770)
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
        // 3D raised bottom bevel slab
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 5.dp)
                .clip(shape)
                .background(actualShadow)
                .border(1.5.dp, outlineColor, shape)
        )
        // Raised glossy face with specular gradient & crisp rim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = offsetY)
                .padding(bottom = 5.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(topHighlight, actualBg, bottomTone)))
                .then(
                    if (shimmer && enabled && !motion.reducedMotion) {
                        Modifier.shimmerSweep(durationMs = 2800, color = Color.White.copy(alpha = 0.24f))
                    } else Modifier
                )
                .border(1.75.dp, Color.White.copy(alpha = if (enabled) 0.42f else 0.14f), shape)
        ) {
            // Subtle inner glossy top highlight bar
            if (enabled) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .padding(horizontal = 16.dp, vertical = 2.dp)
                        .align(Alignment.TopCenter)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.26f), Color.Transparent)
                            )
                        )
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 20.dp, vertical = 11.dp),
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
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.2.sp
                    ),
                    color = actualContent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Glowing gradient icon medallion for cards, tiles, settings rows, and role pickers.
 * Replaces flat translucent circles and raw emoji badges with crisp vector polish.
 */
@Composable
fun GlowingIconMedallion(
    icon: ImageVector,
    contentDescription: String?,
    accentColor: Color,
    modifier: Modifier = Modifier,
    containerTop: Color = accentColor.copy(alpha = 0.34f),
    containerBottom: Color = accentColor.copy(alpha = 0.14f),
    iconTint: Color = Color.White,
    borderColor: Color = accentColor.copy(alpha = 0.78f),
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    shape: Shape = RoundedCornerShape(15.dp)
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(containerTop, containerBottom)))
            .border(1.5.dp, borderColor, shape),
        contentAlignment = Alignment.Center
    ) {
        // Inner specular top glow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(size * 0.42f)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.24f), Color.Transparent)
                    )
                )
        )
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Glossy 3D bouncy pill tab with optional vector icon for filters and segmented controls.
 */
@Composable
fun AnimatedPillTab(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    selectedShadow: Color = accentColor.copy(alpha = 0.65f),
    selectedContentColor: Color = Color.White,
    testTag: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current

    val scale by animateFloatAsState(
        targetValue = when {
            pressed && !motion.reducedMotion -> 0.93f
            selected && !motion.reducedMotion -> 1.03f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "pill_scale"
    )

    val topColor = if (selected) {
        Color(
            red = (accentColor.red + 0.14f).coerceAtMost(1f),
            green = (accentColor.green + 0.12f).coerceAtMost(1f),
            blue = (accentColor.blue + 0.14f).coerceAtMost(1f),
            alpha = 1f
        )
    } else Color(0xFF2B1F48)
    val bottomColor = if (selected) accentColor else Color(0xFF201638)
    val borderColor = if (selected) Color.White.copy(alpha = 0.58f) else Color(0xFF5D4B8C).copy(alpha = 0.7f)

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(50))
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                RoseVerseSfx.tabSwitch(haptic, motion.soundEnabled)
                onClick()
            }
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(top = 3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(selectedShadow)
            )
        }
        Row(
            modifier = Modifier
                .padding(bottom = if (selected) 3.dp else 0.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .border(if (selected) 1.75.dp else 1.25.dp, borderColor, RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) selectedContentColor else accentColor.copy(alpha = 0.9f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                ),
                color = if (selected) selectedContentColor else Color(0xFFE7DEFF),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Layered RoseVerse card with subtle vertical gradient sheen, glowing rim, and optional spring press bounce.
 */
@Composable
fun RoseCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = RoseVerseTokens.extra.cardBorder,
    borderWidth: Dp = 1.75.dp,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && pressed && !motion.reducedMotion) 0.975f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "card_scale"
    )

    val topSheen = Color(
        red = (containerColor.red + 0.06f).coerceAtMost(1f),
        green = (containerColor.green + 0.05f).coerceAtMost(1f),
        blue = (containerColor.blue + 0.08f).coerceAtMost(1f),
        alpha = containerColor.alpha
    )

    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null
        ) {
            RoseVerseSfx.cardOpen(haptic, motion.soundEnabled)
            onClick()
        }
    } else Modifier

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .then(clickMod),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(borderWidth, borderColor),
        shadowElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .background(Brush.verticalGradient(listOf(topSheen, containerColor)))
        ) {
            // Subtle glossy top inner edge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .padding(horizontal = 24.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.22f), Color.Transparent)
                        )
                    )
            )
            Box(modifier = Modifier.padding(contentPadding)) {
                content()
            }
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
 * Clean editorial section header with optional right-side pill action.
 */
@Composable
fun RoseSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onAction: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            Surface(
                shape = RoundedCornerShape(50),
                color = accentColor.copy(alpha = 0.16f),
                border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.48f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable {
                        RoseVerseSfx.tap(haptic, motion.soundEnabled)
                        onAction()
                    }
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

/**
 * Sleek, animated, zero-overlap "Ask RIA" AI companion pill for top headers & studios.
 */
@Composable
fun AskRiaHeaderChip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val extra = RoseVerseTokens.extra
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, extra.lavender.copy(alpha = 0.85f)),
        shadowElevation = 6.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("ask_ria_fab")
            .clip(RoundedCornerShape(50))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF533399), Color(0xFF331F63))
                )
            )
            .then(
                if (!motion.reducedMotion) Modifier.shimmerSweep(durationMs = 3000, color = Color.White.copy(alpha = 0.22f))
                else Modifier
            )
            .clickable {
                RoseVerseSfx.sparkle(motion.soundEnabled)
                RoseVerseSfx.tap(haptic, false)
                onClick()
            }
    ) {
        Row(
            modifier = Modifier.padding(
                start = 4.dp,
                end = if (compact) 10.dp else 12.dp,
                top = 4.dp,
                bottom = 4.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.img_ria_avatar),
                contentDescription = "Ask RIA AI Assistant",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (compact) "RIA" else "Ask RIA",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = extra.gold,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

/**
 * Framed glowing stage empty state with animated Bloom mascot halo and vivid 3D CTA button.
 */
@Composable
fun RoseEmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    @DrawableRes illustrationRes: Int = R.drawable.img_star_empty,
    actionLabel: String? = null,
    actionIcon: ImageVector? = Icons.Rounded.AutoAwesome,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    shadowColor: Color = RoseVerseTokens.extra.roseDeep,
    onAction: (() -> Unit)? = null
) {
    val extra = RoseVerseTokens.extra
    val bobY = rememberMascotBob(amplitudeDp = 4f, durationMs = 2400)
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent,
        border = BorderStroke(1.75.dp, accentColor.copy(alpha = 0.55f)),
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF33204F).copy(alpha = 0.94f),
                            Color(0xFF211438).copy(alpha = 0.96f)
                        )
                    )
                )
                .shimmerSweep(durationMs = 3600, color = Color.White.copy(alpha = 0.08f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    SunburstRaysOverlay(
                        modifier = Modifier.size(144.dp).alpha(0.28f),
                        rayColor = accentColor,
                        rayCount = 12
                    )
                    Box(
                        modifier = Modifier
                            .size(106.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(accentColor.copy(alpha = 0.28f), Color.Transparent)
                                )
                            )
                            .border(1.5.dp, accentColor.copy(alpha = 0.38f), CircleShape)
                    )
                    AnimatedRoseMascot(
                        size = 114.dp,
                        mood = MascotMood.GUIDE,
                        showBook = false,
                        showGlasses = false,
                        showGroundShadow = true,
                        contentDescriptionText = title,
                        modifier = Modifier.offset(y = bobY.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFDCD1F5),
                    textAlign = TextAlign.Center
                )
                if (actionLabel != null && onAction != null) {
                    Spacer(Modifier.height(6.dp))
                    Playful3DButton(
                        text = actionLabel,
                        icon = actionIcon,
                        onClick = onAction,
                        containerColor = if (accentColor == extra.lavender) Color(0xFF7B57E0) else accentColor,
                        shadowColor = if (shadowColor == extra.lavenderDeep) Color(0xFF4B2FA0) else shadowColor,
                        contentColor = Color.White,
                        shimmer = true,
                        modifier = Modifier.width(228.dp)
                    )
                }
            }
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
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF2B1D48).copy(alpha = 0.88f),
                border = BorderStroke(1.5.dp, RoseVerseTokens.extra.lavender.copy(alpha = 0.45f)),
                shadowElevation = 4.dp,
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
                        tint = Color.White
                    )
                }
            }
        } else {
            Spacer(Modifier.width(2.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD6C7F5),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            actions()
        }
    }
}

@Composable
fun RoleBadgeChip(role: String, modifier: Modifier = Modifier) {
    val isTeacher = role == "teacher"
    val extra = RoseVerseTokens.extra
    val bgTop = if (isTeacher) Color(0xFF5C4212) else Color(0xFF452E78)
    val bgBottom = if (isTeacher) Color(0xFF3E2B08) else Color(0xFF2D1E52)
    val fg = if (isTeacher) Color(0xFFFFE58F) else Color(0xFFEDE4FF)
    val border = if (isTeacher) extra.gold else extra.lavender
    val label = if (isTeacher) "Teacher" else "Class 7 – Rose"
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, border.copy(alpha = 0.85f))
    ) {
        Row(
            modifier = Modifier
                .background(Brush.horizontalGradient(listOf(bgTop, bgBottom)))
                .padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = if (isTeacher) Icons.Rounded.AutoAwesome else Icons.Rounded.School,
                contentDescription = null,
                tint = border,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = fg
            )
        }
    }
}
