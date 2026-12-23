package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ClassRosterEntry
import com.example.data.HashUtils
import com.example.data.LoadState
import com.example.data.MonthlyReport
import com.example.ui.components.RoseEmptyState
import com.example.ui.components.RoseErrorState
import com.example.ui.components.RoseTopBar
import com.example.ui.components.ShimmerCardPlaceholder
import com.example.ui.theme.BalooFontFamily
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.RoseVerseSfx
import com.example.ui.theme.RoseVerseTokens
import com.example.ui.theme.SpringEntrance
import com.example.ui.theme.rememberGentleTilt
import com.example.ui.theme.shimmerSweep

@Composable
fun ReportCardScreen(
    isTeacher: Boolean,
    reportsState: LoadState<List<MonthlyReport>>,
    roster: List<ClassRosterEntry>,
    onBack: () -> Unit,
    onPublishReport: (
        student: ClassRosterEntry, monthLabel: String, weekly: String,
        academic: String, participation: String, creativity: String,
        positive: String, improve: String, message: String, shared: Boolean
    ) -> Unit,
    onDeleteReport: (String) -> Unit,
    onCelebrateReveal: () -> Unit
) {
    BackHandler { onBack() }
    val extra = RoseVerseTokens.extra
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    var showComposer by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (isTeacher) {
                FloatingActionButton(
                    onClick = {
                        RoseVerseSfx.pop(haptic, motion.soundEnabled)
                        showComposer = true
                    },
                    containerColor = Color(0xFFC87E00),
                    contentColor = Color.White
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Create Report Card")
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            RoseTopBar(
                title = "My Report Card",
                subtitle = "Monthly Class 7 – Rose appreciation certificates",
                onBack = onBack
            )

            when (reportsState) {
                is LoadState.Loading -> Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) { ShimmerCardPlaceholder(height = 240.dp) }
                is LoadState.Error -> RoseErrorState(reportsState.message)
                is LoadState.Success -> {
                    val reports = reportsState.data
                    if (reports.isEmpty()) {
                        RoseEmptyState(
                            title = if (isTeacher) "No report cards issued yet" else "Your next certificate is coming!",
                            subtitle = if (isTeacher) {
                                "Tap + to write a warm monthly appreciation report card for any student."
                            } else {
                                "Your teacher writes special private certificates celebrating your progress every month."
                            },
                            illustrationRes = R.drawable.ic_golden_trophy_art,
                            actionLabel = if (isTeacher) "Create Report Card" else null,
                            onAction = if (isTeacher) ({ showComposer = true }) else null
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            items(reports, key = { it.id }) { report ->
                                SpringEntrance(delayMillis = 60) {
                                    ReportCertificateCard(
                                        report = report,
                                        isTeacher = isTeacher,
                                        onReveal = {
                                            RoseVerseSfx.celebrate(haptic, motion.soundEnabled)
                                            onCelebrateReveal()
                                        },
                                        onDelete = { onDeleteReport(report.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showComposer) {
        CreateReportDialog(
            students = roster.filter { it.role == "student" }.ifEmpty { roster },
            onDismiss = { showComposer = false },
            onPublish = { s, m, w, a, p, c, pos, imp, msg, shared ->
                onPublishReport(s, m, w, a, p, c, pos, imp, msg, shared)
                showComposer = false
            }
        )
    }
}

@Composable
private fun ReportCertificateCard(
    report: MonthlyReport,
    isTeacher: Boolean,
    onReveal: () -> Unit,
    onDelete: () -> Unit
) {
    val trophyTilt = rememberGentleTilt(maxDegrees = 5f, durationMs = 2000)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .shimmerSweep(durationMs = 3600, color = Color.White.copy(alpha = 0.22f))
            .clickable(onClick = onReveal)
    ) {
        // ===== ORNATE ROSE-CORNERED GOLDEN FILIGREE PARCHMENT FRAME (Exact Image 1 panel 10!) =====
        Image(
            painter = painterResource(R.drawable.bg_report_frame),
            contentDescription = "Report Card Certificate",
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            com.example.ui.components.AnimatedRoseMascot(
                size = 64.dp,
                mood = com.example.ui.components.MascotMood.CELEBRATE,
                contentDescriptionText = "RoseVerse Seal"
            )
            Text(
                text = "RoseVerse",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 25.sp,
                color = Color(0xFF9C1F56)
            )
            Text(
                text = "Class 7 – Rose",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF6B3A50)
            )
            Text(
                text = "My Report Card",
                fontFamily = PlayfairFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = Color(0xFF4A1B31),
                textAlign = TextAlign.Center
            )

            // Glossy Gold Ribbon Banner matching Image 1 panel 10!
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Transparent,
                shadowElevation = 4.dp,
                border = BorderStroke(1.75.dp, Color(0xFF9A6600).copy(alpha = 0.55f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(Color(0xFFFFB300), Color(0xFFFFD54F), Color(0xFFFFB300))))
            ) {
                Text(
                    text = report.monthLabel,
                    fontFamily = BalooFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF4A2800),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }

            Spacer(Modifier.height(2.dp))
            Text(
                text = "Dear ${report.studentName},",
                fontFamily = PlayfairFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = Color(0xFF3A1D2D),
                modifier = Modifier.fillMaxWidth()
            )
            if (report.teacherMessage.isNotBlank()) {
                Text(
                    text = report.teacherMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF4E3542),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Green Checkmark Highlights List matching Image 1 panel 10!
            val highlights = listOfNotNull(
                report.academicProgress.takeIf { it.isNotBlank() }?.let { "Academics: $it" },
                report.weeklyAchievements.takeIf { it.isNotBlank() }?.let { "Achievements: $it" },
                report.participation.takeIf { it.isNotBlank() }?.let { "Participation: $it" },
                report.creativity.takeIf { it.isNotBlank() }?.let { "Creativity: $it" },
                report.positiveQualities.takeIf { it.isNotBlank() }?.let { "Strengths: $it" }
            )
            if (highlights.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        "Highlights:",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFF6B1E40)
                    )
                    highlights.forEach { item ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF2E9E6E),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                item,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF3B2C34)
                            )
                        }
                    }
                }
            }
            if (report.areasToImprove.isNotBlank()) {
                Text(
                    text = "Next Step: ${report.areasToImprove}",
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = Color(0xFF6E4759),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "With love,",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF6E4759)
                    )
                    Text(
                        text = report.teacherName,
                        fontFamily = PlayfairFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF8C1D50)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.ic_golden_trophy_art),
                        contentDescription = "Certificate Seal",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .graphicsLayer { rotationZ = trophyTilt }
                            .clip(CircleShape)
                    )
                    if (isTeacher) {
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Rounded.DeleteOutline, "Delete", tint = Color(0xFFC62828))
                        }
                    }
                }
            }
            Text(
                text = "Tap card to celebrate with confetti ✨",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF9E6B80)
            )
        }
    }
}

@Composable
private fun CreateReportDialog(
    students: List<ClassRosterEntry>,
    onDismiss: () -> Unit,
    onPublish: (
        ClassRosterEntry, String, String, String, String, String, String, String, String, Boolean
    ) -> Unit
) {
    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var monthLabel by remember { mutableStateOf(HashUtils.currentMonthLabel()) }
    var weekly by remember { mutableStateOf("") }
    var academic by remember { mutableStateOf("") }
    var participation by remember { mutableStateOf("") }
    var creativity by remember { mutableStateOf("") }
    var positive by remember { mutableStateOf("") }
    var improve by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var shared by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Monthly Report Card") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (students.isEmpty()) {
                    Text("No students have joined Class 7 – Rose yet.", style = MaterialTheme.typography.bodySmall)
                } else {
                    Text("Select Student:", style = MaterialTheme.typography.labelMedium)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        students.forEach { st ->
                            FilterChip(
                                selected = selectedStudent?.userId == st.userId,
                                onClick = { selectedStudent = st },
                                label = { Text(st.displayName) }
                            )
                        }
                    }
                }
                OutlinedTextField(monthLabel, { monthLabel = it }, label = { Text("Month") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(message, { message = it }, label = { Text("Teacher Appreciation Note") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(academic, { academic = it }, label = { Text("Academic Progress") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(weekly, { weekly = it }, label = { Text("Weekly Achievements") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(participation, { participation = it }, label = { Text("Participation") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(creativity, { creativity = it }, label = { Text("Creativity") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(positive, { positive = it }, label = { Text("Positive Qualities") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(improve, { improve = it }, label = { Text("Areas to Improve") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Share with student now", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = shared, onCheckedChange = { shared = it })
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val st = selectedStudent ?: return@TextButton
                    onPublish(st, monthLabel, weekly, academic, participation, creativity, positive, improve, message, shared)
                },
                enabled = selectedStudent != null && monthLabel.isNotBlank()
            ) { Text("Publish") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}
