package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AuthHelper
import com.example.data.LocalAccountStore
import com.example.data.sanitizeUserError
import com.example.ui.components.AnimatedRoseMascot
import com.example.ui.components.GlowingIconMedallion
import com.example.ui.components.MascotMood
import com.example.ui.components.Playful3DButton
import com.example.ui.components.RoseCard
import com.example.ui.theme.BalooFontFamily
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.CosmicIntroVfxLayer
import com.example.ui.theme.CosmicVideoBackdrop
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.RoseVerseSfx
import com.example.ui.theme.RoseVerseTokens
import com.example.ui.theme.ShootingStarOverlay
import com.example.ui.theme.SpringEntrance
import com.example.ui.theme.SunburstRaysOverlay
import com.example.ui.theme.rememberBreathingScale
import com.example.ui.theme.rememberGentleTilt
import com.example.ui.theme.rememberMascotBob
import com.example.ui.theme.shimmerSweep
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashUniverseScreen(onFinished: () -> Unit) {
    GardenDoorCutscene(
        showGuideCards = true,
        onFinished = onFinished
    )
}

/**
 * Auth Experience powered by LocalAccountStore (Jetpack DataStore Preferences).
 * Supports:
 * - Welcome Picker with side-by-side glossy 3D Student/Teacher cards + quick Email/Password login
 * - Dedicated Student Login & Signup forms (Full Name, Email, DOB, Password, Confirm Password)
 * - Dedicated Teacher Login & Signup forms (Secret Teacher Code Box, Teacher Name, Email, Password, Confirm Password)
 * - Fully local, offline-ready account persistence + local Forgot Password reset dialog
 */
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    val accountStore = remember(context) { LocalAccountStore.getInstance(context) }
    val hasAnyTeacher by accountStore.hasAnyTeacherFlow.collectAsStateWithLifecycle(initialValue = false)

    var selectedMode by remember { mutableStateOf<String?>(null) } // null, "student", "teacher"
    var isSignupTab by remember { mutableStateOf(false) }

    // Form fields
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var teacherCode by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var consentAccepted by remember { mutableStateOf(true) }

    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var showCode by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var infoMsg by remember { mutableStateOf<String?>(null) }
    var showForgotDialog by remember { mutableStateOf(false) }

    val extra = RoseVerseTokens.extra
    val bobY = rememberMascotBob(amplitudeDp = 5f, durationMs = 2000)
    val tiltDeg = rememberGentleTilt(maxDegrees = 4f, durationMs = 2400)

    val pillColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = if (selectedMode == "teacher") extra.lavender else MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = extra.cardBorder,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
    )

    Box(modifier = Modifier.fillMaxSize()) {
        CosmicVideoBackdrop()
        // Dreamy pastel schoolhouse sky header backdrop blended into the live cosmic video sky
        Box(modifier = Modifier.fillMaxWidth().height(if (selectedMode == null) 310.dp else 210.dp)) {
            Image(
                painter = painterResource(R.drawable.bg_twilight_sky),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(0.55f)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color(0xFF150E2A).copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        )
                    )
            )
            ShootingStarOverlay()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .widthIn(max = 500.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectedMode != null) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        border = BorderStroke(1.5.dp, extra.cardBorder)
                    ) {
                        IconButton(onClick = {
                            RoseVerseSfx.tap(haptic, motion.soundEnabled)
                            selectedMode = null
                            errorMsg = null
                            infoMsg = null
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        border = BorderStroke(1.5.dp, extra.rosePetal.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = extra.gold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Class 7 – Rose", style = MaterialTheme.typography.labelMedium, color = Color(0xFFFFE5F0))
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = selectedMode,
                transitionSpec = {
                    (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 3 } + fadeOut())
                },
                label = "auth_mode_switch"
            ) { mode ->
                when (mode) {
                    null -> {
                        // ===== WELCOME PICKER + DIRECT LOGIN FORM (EXACT IMAGE 1 PANEL 2!) =====
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                SunburstRaysOverlay(
                                    modifier = Modifier.size(128.dp).alpha(0.32f),
                                    rayColor = Color(0xFFC4ADFF),
                                    rayCount = 10
                                )
                                AnimatedRoseMascot(
                                    size = 112.dp,
                                    mood = MascotMood.WAVE,
                                    showGroundShadow = true,
                                    contentDescriptionText = "RoseVerse Flower Mascot"
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "RoseVerse",
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 38.sp,
                                    lineHeight = 40.sp,
                                    color = Color(0xFFFFCBE0)
                                )
                                Text(
                                    text = "Our Little Universe",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Two side-by-side glossy 3D role cards
                            SpringEntrance(delayMillis = 60) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    RolePickerCard3D(
                                        title = "Continue\nas Student",
                                        icon = Icons.Rounded.School,
                                        bgTop = Color(0xFF5E2546),
                                        bgBottom = Color(0xFF421A32),
                                        shadowColor = Color(0xFF2B0E20),
                                        accentColor = Color(0xFFFFB2D2),
                                        textColor = Color.White,
                                        testTag = "continue_student_card",
                                        onClick = {
                                            RoseVerseSfx.pop(haptic, motion.soundEnabled)
                                            selectedMode = "student"
                                            isSignupTab = true
                                            errorMsg = null
                                            infoMsg = null
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    RolePickerCard3D(
                                        title = "Continue\nas Teacher",
                                        icon = Icons.Rounded.Groups,
                                        bgTop = Color(0xFF3E2D6E),
                                        bgBottom = Color(0xFF2C1F52),
                                        shadowColor = Color(0xFF1E143B),
                                        accentColor = Color(0xFFDFD1FF),
                                        textColor = Color.White,
                                        testTag = "continue_teacher_card",
                                        onClick = {
                                            RoseVerseSfx.pop(haptic, motion.soundEnabled)
                                            selectedMode = "teacher"
                                            isSignupTab = false
                                            errorMsg = null
                                            infoMsg = null
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            // Divider "— or —"
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HorizontalDivider(Modifier.weight(1f), color = extra.cardBorder)
                                Text(
                                    "  or  ",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                HorizontalDivider(Modifier.weight(1f), color = extra.cardBorder)
                            }

                            // Direct Login Card matching Image 1 panel 2!
                            SpringEntrance(delayMillis = 120) {
                                RoseCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    borderColor = extra.rosePetal.copy(alpha = 0.5f)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            "Login to your account",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        OutlinedTextField(
                                            value = email,
                                            onValueChange = { email = it; errorMsg = null },
                                            placeholder = { Text("Email Address") },
                                            leadingIcon = { Icon(Icons.Rounded.Email, null, tint = MaterialTheme.colorScheme.primary) },
                                            singleLine = true,
                                            shape = RoundedCornerShape(50),
                                            colors = pillColors,
                                            modifier = Modifier.fillMaxWidth().testTag("quick_login_email")
                                        )
                                        OutlinedTextField(
                                            value = password,
                                            onValueChange = { password = it; errorMsg = null },
                                            placeholder = { Text("Password") },
                                            leadingIcon = { Icon(Icons.Rounded.Lock, null, tint = MaterialTheme.colorScheme.primary) },
                                            trailingIcon = {
                                                IconButton(onClick = { showPassword = !showPassword }) {
                                                    Icon(if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, "Toggle password")
                                                }
                                            },
                                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(50),
                                            colors = pillColors,
                                            modifier = Modifier.fillMaxWidth().testTag("quick_login_password")
                                        )

                                        if (errorMsg != null) {
                                            Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                                        }
                                        if (infoMsg != null) {
                                            Text(infoMsg!!, style = MaterialTheme.typography.bodySmall, color = extra.mint, textAlign = TextAlign.Center)
                                        }

                                        Playful3DButton(
                                            text = if (isLoading) "Logging in..." else "Login",
                                            icon = Icons.AutoMirrored.Rounded.Login,
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            shadowColor = extra.roseDeep,
                                            enabled = !isLoading,
                                            shimmer = true,
                                            testTag = "quick_login_btn",
                                            onClick = {
                                                isLoading = true
                                                errorMsg = null
                                                scope.launch {
                                                    val res = AuthHelper.signInWithEmail(context, email, password)
                                                    isLoading = false
                                                    res.onSuccess {
                                                        RoseVerseSfx.celebrate(haptic, motion.soundEnabled)
                                                        onAuthSuccess()
                                                    }.onFailure {
                                                        errorMsg = sanitizeUserError(it)
                                                        RoseVerseSfx.softError(haptic, motion.soundEnabled)
                                                    }
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                "Forgot Password?",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = extra.lavender,
                                                modifier = Modifier.clickable { showForgotDialog = true }.padding(6.dp)
                                            )
                                            Text(
                                                "New Account?",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.clickable {
                                                    selectedMode = "student"
                                                    isSignupTab = true
                                                    errorMsg = null
                                                }.padding(6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                        }
                    }

                    else -> {
                        val isTeacher = mode == "teacher"
                        val accent = if (isTeacher) extra.lavender else MaterialTheme.colorScheme.primary
                        val accentDark = if (isTeacher) extra.lavenderDeep else extra.roseDeep

                        // ===== DEDICATED STUDENT OR TEACHER LOGIN/SIGNUP (EXACT IMAGE 1 PANELS 3 & 4!) =====
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = when {
                                    isTeacher && isSignupTab -> "Teacher Signup"
                                    isTeacher -> "Teacher Login"
                                    isSignupTab -> "Student Signup"
                                    else -> "Student Login"
                                },
                                fontFamily = BalooFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 30.sp,
                                color = accent
                            )

                            Box(contentAlignment = Alignment.Center) {
                                SunburstRaysOverlay(
                                    modifier = Modifier.size(144.dp).alpha(0.32f),
                                    rayColor = if (isTeacher) Color(0xFFCBB6FF) else Color(0xFFFFA5C7),
                                    rayCount = 12
                                )
                                AnimatedRoseMascot(
                                    size = 128.dp,
                                    mood = if (isTeacher) MascotMood.BOOKWORM else MascotMood.HAPPY,
                                    showGlasses = isTeacher,
                                    showBook = isTeacher,
                                    showGroundShadow = true,
                                    contentDescriptionText = if (isTeacher) "Teacher Rose Mascot" else "Rose Flower Mascot"
                                )
                            }

                            Text(
                                text = if (isTeacher) "Only for our amazing teachers!" else "Let's enter Class 7 – Rose!",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            // Glossy 3D Login / Sign Up Switcher Pill
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFF24183D))
                                    .border(1.5.dp, Color(0xFF5D4B8C).copy(alpha = 0.7f), RoundedCornerShape(50))
                                    .padding(4.dp)
                            ) {
                                listOf(
                                    Triple(false, "Login", Icons.AutoMirrored.Rounded.Login),
                                    Triple(true, "Sign Up", Icons.Rounded.PersonAdd)
                                ).forEach { (signup, label, tabIcon) ->
                                    val active = isSignupTab == signup
                                    val tabScale by animateFloatAsState(
                                        targetValue = if (active && !motion.reducedMotion) 1f else 0.96f,
                                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                        label = "auth_tab_scale"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .graphicsLayer { scaleX = tabScale; scaleY = tabScale }
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                if (active) Brush.verticalGradient(listOf(accent.copy(alpha = 0.95f), accentDark))
                                                else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                            )
                                            .then(
                                                if (active) Modifier.border(1.25.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                                                else Modifier
                                            )
                                            .clickable {
                                                RoseVerseSfx.tabSwitch(haptic, motion.soundEnabled)
                                                isSignupTab = signup
                                                errorMsg = null
                                            }
                                            .padding(vertical = 11.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = tabIcon,
                                                contentDescription = null,
                                                tint = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(17.dp)
                                            )
                                            Text(
                                                label,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold
                                                ),
                                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            RoseCard(
                                modifier = Modifier.fillMaxWidth(),
                                borderColor = accent.copy(alpha = 0.45f)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    // SECRET TEACHER CODE BOX on Teacher Login & Signup!
                                    if (isTeacher) {
                                        OutlinedTextField(
                                            value = teacherCode,
                                            onValueChange = { teacherCode = it; errorMsg = null },
                                            label = {
                                                Text(
                                                    if (isSignupTab && !hasAnyTeacher) "Create Secret Teacher Code"
                                                    else "Secret Teacher Code"
                                                )
                                            },
                                            placeholder = {
                                                Text(
                                                    if (isSignupTab && !hasAnyTeacher) "Set a code (4+ chars)"
                                                    else "Enter teacher access code"
                                                )
                                            },
                                            leadingIcon = { Icon(Icons.Rounded.Shield, null, tint = extra.lavender) },
                                            trailingIcon = {
                                                IconButton(onClick = { showCode = !showCode }) {
                                                    Icon(if (showCode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, "Toggle code")
                                                }
                                            },
                                            visualTransformation = if (showCode) VisualTransformation.None else PasswordVisualTransformation(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(50),
                                            colors = pillColors,
                                            modifier = Modifier.fillMaxWidth().testTag("teacher_secret_code_input")
                                        )
                                        if (isSignupTab && !hasAnyTeacher) {
                                            Text(
                                                "First teacher on this device? Choose your Secret Teacher Code above to protect faculty signup.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = extra.lavender,
                                                modifier = Modifier.padding(horizontal = 8.dp)
                                            )
                                        }
                                    }

                                    if (isSignupTab) {
                                        OutlinedTextField(
                                            value = fullName,
                                            onValueChange = { fullName = it; errorMsg = null },
                                            label = { Text(if (isTeacher) "Teacher Name" else "Full Name") },
                                            leadingIcon = { Icon(Icons.Rounded.Person, null, tint = accent) },
                                            singleLine = true,
                                            shape = RoundedCornerShape(50),
                                            colors = pillColors,
                                            modifier = Modifier.fillMaxWidth().testTag("auth_fullname_input")
                                        )
                                    }

                                    OutlinedTextField(
                                        value = email,
                                        onValueChange = { email = it; errorMsg = null },
                                        label = { Text("Email Address") },
                                        leadingIcon = { Icon(Icons.Rounded.Email, null, tint = accent) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(50),
                                        colors = pillColors,
                                        modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
                                    )

                                    if (isSignupTab) {
                                        OutlinedTextField(
                                            value = dob,
                                            onValueChange = { dob = it; errorMsg = null },
                                            label = { Text(if (isTeacher) "Date of Birth (Teacher Birthday Card!)" else "Date of Birth") },
                                            placeholder = { Text("DD/MM/YYYY") },
                                            leadingIcon = { Icon(Icons.Rounded.CalendarMonth, null, tint = accent) },
                                            singleLine = true,
                                            shape = RoundedCornerShape(50),
                                            colors = pillColors,
                                            modifier = Modifier.fillMaxWidth().testTag("auth_dob_input")
                                        )
                                    }

                                    OutlinedTextField(
                                        value = password,
                                        onValueChange = { password = it; errorMsg = null },
                                        label = { Text(if (isSignupTab) "Create Password" else "Password") },
                                        leadingIcon = { Icon(Icons.Rounded.Lock, null, tint = accent) },
                                        trailingIcon = {
                                            IconButton(onClick = { showPassword = !showPassword }) {
                                                Icon(if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, "Toggle password")
                                            }
                                        },
                                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(50),
                                        colors = pillColors,
                                        modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
                                    )

                                    if (isSignupTab) {
                                        OutlinedTextField(
                                            value = confirmPassword,
                                            onValueChange = { confirmPassword = it; errorMsg = null },
                                            label = { Text("Confirm Password") },
                                            leadingIcon = { Icon(Icons.Rounded.Lock, null, tint = accent) },
                                            trailingIcon = {
                                                IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                                                    Icon(if (showConfirmPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, "Toggle confirm password")
                                                }
                                            },
                                            visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(50),
                                            colors = pillColors,
                                            modifier = Modifier.fillMaxWidth().testTag("auth_confirm_password_input")
                                        )
                                    }

                                    if (isSignupTab && !isTeacher) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth().clickable { consentAccepted = !consentAccepted }
                                        ) {
                                            Checkbox(
                                                checked = consentAccepted,
                                                onCheckedChange = { consentAccepted = it },
                                                colors = CheckboxDefaults.colors(checkedColor = accent)
                                            )
                                            Text(
                                                "I agree to keep Class 7 – Rose kind, safe, and respectful.",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }

                                    if (errorMsg != null) {
                                        Text(
                                            errorMsg!!,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    if (infoMsg != null) {
                                        Text(
                                            infoMsg!!,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = extra.mint,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    if (isLoading) {
                                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                            CircularProgressIndicator(Modifier.size(28.dp), color = accent, strokeWidth = 3.dp)
                                        }
                                    }

                                    Playful3DButton(
                                        text = when {
                                            isLoading -> "Please wait..."
                                            isTeacher && isSignupTab -> "Register as Teacher"
                                            isTeacher -> "Login as Teacher"
                                            isSignupTab -> "Create Account"
                                            else -> "Login"
                                        },
                                        icon = if (isTeacher) Icons.Rounded.Key else Icons.Rounded.Favorite,
                                        containerColor = accent,
                                        shadowColor = accentDark,
                                        enabled = !isLoading,
                                        testTag = "auth_submit_btn",
                                        onClick = {
                                            errorMsg = null
                                            if (isSignupTab) {
                                                if (fullName.trim().length < 2) {
                                                    errorMsg = "Please enter your name (at least 2 letters)."
                                                    return@Playful3DButton
                                                }
                                                if (password.length < 6) {
                                                    errorMsg = "Password must be at least 6 characters."
                                                    return@Playful3DButton
                                                }
                                                if (password != confirmPassword) {
                                                    errorMsg = "Passwords do not match."
                                                    return@Playful3DButton
                                                }
                                                if (!isTeacher && !consentAccepted) {
                                                    errorMsg = "Please accept the kindness pledge to join."
                                                    return@Playful3DButton
                                                }
                                                if (isTeacher && teacherCode.trim().length < 4) {
                                                    errorMsg = if (!hasAnyTeacher) {
                                                        "Create a Secret Teacher Code (at least 4 characters)."
                                                    } else {
                                                        "Please enter your Secret Teacher Code."
                                                    }
                                                    return@Playful3DButton
                                                }
                                                isLoading = true
                                                scope.launch {
                                                    val res = AuthHelper.signUpWithEmail(
                                                        context = context,
                                                        fullName = fullName,
                                                        email = email,
                                                        password = password,
                                                        role = if (isTeacher) "teacher" else "student",
                                                        dob = dob.trim(),
                                                        secretCode = teacherCode,
                                                        consentAccepted = consentAccepted
                                                    )
                                                    isLoading = false
                                                    res.onSuccess {
                                                        RoseVerseSfx.celebrate(haptic, motion.soundEnabled)
                                                        onAuthSuccess()
                                                    }.onFailure {
                                                        errorMsg = sanitizeUserError(it)
                                                        RoseVerseSfx.softError(haptic, motion.soundEnabled)
                                                    }
                                                }
                                            } else {
                                                isLoading = true
                                                scope.launch {
                                                    val res = AuthHelper.signInWithEmail(
                                                        context = context,
                                                        email = email,
                                                        password = password,
                                                        expectedRole = if (isTeacher) "teacher" else "student",
                                                        teacherCode = teacherCode
                                                    )
                                                    isLoading = false
                                                    res.onSuccess {
                                                        RoseVerseSfx.celebrate(haptic, motion.soundEnabled)
                                                        onAuthSuccess()
                                                    }.onFailure {
                                                        errorMsg = sanitizeUserError(it)
                                                        RoseVerseSfx.softError(haptic, motion.soundEnabled)
                                                    }
                                                }
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    if (!isSignupTab) {
                                        Text(
                                            "Forgot Password?",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = accent,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { showForgotDialog = true }
                                                .padding(4.dp)
                                        )
                                    }
                                }
                            }

                            if (isTeacher) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Lock, null, tint = extra.lavender, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        if (!hasAnyTeacher) "First teacher creates the Secret Code on this device"
                                        else "Secret Code Required (stored hashed on this device)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }

    if (showForgotDialog) {
        var resetEmail by remember { mutableStateOf(email) }
        var verifyValue by remember { mutableStateOf("") }
        var newPass by remember { mutableStateOf("") }
        var showNewPass by remember { mutableStateOf(false) }
        var dialogError by remember { mutableStateOf<String?>(null) }
        var sending by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            title = { Text("Reset Password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (selectedMode == "teacher")
                            "Enter your email, Secret Teacher Code, and a new password."
                        else
                            "Enter your email, Date of Birth (or Secret Code for teachers), and a new password.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = resetEmail,
                        onValueChange = { resetEmail = it; dialogError = null },
                        label = { Text("Email Address") },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = verifyValue,
                        onValueChange = { verifyValue = it; dialogError = null },
                        label = {
                            Text(
                                if (selectedMode == "teacher") "Secret Teacher Code"
                                else "Date of Birth / Secret Code"
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it; dialogError = null },
                        label = { Text("New Password (min 6 chars)") },
                        trailingIcon = {
                            IconButton(onClick = { showNewPass = !showNewPass }) {
                                Icon(
                                    if (showNewPass) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    "Toggle new password"
                                )
                            }
                        },
                        visualTransformation = if (showNewPass) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (dialogError != null) {
                        Text(dialogError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        sending = true
                        dialogError = null
                        scope.launch {
                            val res = AuthHelper.resetPassword(context, resetEmail, verifyValue, newPass)
                            sending = false
                            res.onSuccess {
                                showForgotDialog = false
                                infoMsg = "Password updated for $resetEmail. You can log in now!"
                                errorMsg = null
                                RoseVerseSfx.sparkle(motion.soundEnabled)
                            }.onFailure {
                                dialogError = sanitizeUserError(it)
                                RoseVerseSfx.softError(haptic, motion.soundEnabled)
                            }
                        }
                    },
                    enabled = !sending && resetEmail.contains("@") && newPass.length >= 6
                ) { Text("Update Password") }
            },
            dismissButton = { TextButton({ showForgotDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun RolePickerCard3D(
    title: String,
    icon: ImageVector,
    bgTop: Color,
    bgBottom: Color,
    shadowColor: Color,
    accentColor: Color,
    textColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val motion = LocalMotionSettings.current
    val pressOffset by animateDpAsState(
        targetValue = if (pressed) 4.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "role_depth"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && !motion.reducedMotion) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "role_scale"
    )

    Box(
        modifier = modifier
            .height(152.dp)
            .graphicsLayer { scaleX = pressScale; scaleY = pressScale }
            .testTag(testTag)
            .clip(RoundedCornerShape(28.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // 3D base slab
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 6.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(shadowColor)
        )
        // Raised glossy card face
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = pressOffset)
                .padding(bottom = 6.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
                .border(1.75.dp, accentColor.copy(alpha = 0.72f), RoundedCornerShape(28.dp))
                .shimmerSweep(durationMs = 3400, color = Color.White.copy(alpha = 0.16f))
        ) {
            // Subtle specular highlight rim along top
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.16f), Color.Transparent)
                        )
                    )
            )
            Column(
                modifier = Modifier.fillMaxSize().padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                GlowingIconMedallion(
                    icon = icon,
                    contentDescription = title,
                    accentColor = accentColor,
                    containerTop = accentColor.copy(alpha = 0.36f),
                    containerBottom = shadowColor.copy(alpha = 0.55f),
                    iconTint = Color.White,
                    borderColor = Color.White.copy(alpha = 0.55f),
                    size = 58.dp,
                    iconSize = 30.dp,
                    shape = CircleShape
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = title,
                    fontFamily = BalooFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    lineHeight = 18.sp,
                    color = textColor,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Fallback profile setup if an Auth user exists without a Firestore profile document yet.
 */
@Composable
fun CompleteProfileScreen(
    initialRole: String,
    initialTeacherCode: String,
    defaultDisplayName: String,
    isOwnerAdmin: Boolean,
    isSubmitting: Boolean,
    onRegisterStudent: (fullName: String, dob: String, favSubject: String, hobbies: String, consent: Boolean) -> Unit,
    onRegisterTeacher: (teacherName: String, secretCode: String, dob: String) -> Unit,
    onSignOut: () -> Unit
) {
    var role by remember { mutableStateOf(initialRole) }
    var fullName by remember { mutableStateOf(defaultDisplayName) }
    var dob by remember { mutableStateOf("") }
    var favSubject by remember { mutableStateOf("") }
    var hobbies by remember { mutableStateOf("") }
    var consent by remember { mutableStateOf(true) }
    var secretCode by remember { mutableStateOf(initialTeacherCode) }
    var showCode by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val extra = RoseVerseTokens.extra
    val bobY = rememberMascotBob(amplitudeDp = 5f, durationMs = 2000)

    Box(modifier = Modifier.fillMaxSize()) {
        CosmicVideoBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .widthIn(max = 500.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (role == "teacher") "Complete Teacher Profile" else "Complete Student Profile",
                fontFamily = BalooFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                color = if (role == "teacher") extra.lavender else MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            AnimatedRoseMascot(
                size = 120.dp,
                mood = if (role == "teacher") MascotMood.BOOKWORM else MascotMood.HAPPY,
                showGlasses = role == "teacher",
                showBook = role == "teacher",
                showGroundShadow = true,
                contentDescriptionText = "RoseVerse Mascot"
            )
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.surfaceVariant).padding(4.dp)
            ) {
                listOf("student" to "Student", "teacher" to "Teacher").forEach { (r, label) ->
                    val active = role == r
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(if (active) (if (r == "teacher") extra.lavender else MaterialTheme.colorScheme.primary) else Color.Transparent)
                            .clickable { role = r; localError = null }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, style = MaterialTheme.typography.labelLarge, color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            RoseCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(fullName, { fullName = it }, label = { Text("Name") }, leadingIcon = { Icon(Icons.Rounded.Person, null) }, singleLine = true, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = dob,
                        onValueChange = { dob = it },
                        label = { Text(if (role == "teacher") "Date of Birth (Teacher Birthday Card!)" else "Date of Birth (Optional)") },
                        placeholder = { Text("DD/MM/YYYY") },
                        leadingIcon = { Icon(Icons.Rounded.CalendarMonth, null) },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (role == "student") {
                        OutlinedTextField(favSubject, { favSubject = it }, label = { Text("Favourite Subject (Optional)") }, leadingIcon = { Icon(Icons.Rounded.School, null) }, singleLine = true, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(hobbies, { hobbies = it }, label = { Text("Hobbies (Optional)") }, leadingIcon = { Icon(Icons.Rounded.Favorite, null) }, singleLine = true, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth())
                    } else if (!isOwnerAdmin) {
                        OutlinedTextField(
                            value = secretCode,
                            onValueChange = { secretCode = it },
                            label = { Text("Secret Teacher Code") },
                            leadingIcon = { Icon(Icons.Rounded.Shield, null, tint = extra.lavender) },
                            trailingIcon = {
                                IconButton(onClick = { showCode = !showCode }) {
                                    Icon(if (showCode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, null)
                                }
                            },
                            visualTransformation = if (showCode) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (localError != null) {
                        Text(localError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    Playful3DButton(
                        text = if (isSubmitting) "Saving..." else "Enter RoseVerse",
                        containerColor = if (role == "teacher") extra.lavender else MaterialTheme.colorScheme.primary,
                        shadowColor = if (role == "teacher") extra.lavenderDeep else extra.roseDeep,
                        enabled = !isSubmitting,
                        onClick = {
                            if (fullName.trim().length < 2) {
                                localError = "Please enter your name."
                                return@Playful3DButton
                            }
                            if (role == "student") onRegisterStudent(fullName, dob.trim(), favSubject, hobbies, consent)
                            else onRegisterTeacher(fullName, secretCode, dob.trim())
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Text("Back to Login", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable(onClick = onSignOut).padding(8.dp))
        }
    }
}
