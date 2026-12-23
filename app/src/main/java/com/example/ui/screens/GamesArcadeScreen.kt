package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuizQuestionItem
import com.example.ui.components.Playful3DButton
import com.example.ui.components.RoseCard
import com.example.ui.components.RoseTopBar
import com.example.ui.theme.BackdropStyle
import com.example.ui.theme.BubblegumFontFamily
import com.example.ui.theme.CosmicVideoBackdrop
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.RoseVerseSfx
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val BUILTIN_QUIZ_BANK = listOf(
    QuizQuestionItem(
        "Science",
        "Which gas do plants absorb during photosynthesis to make food?",
        listOf("Oxygen", "Carbon Dioxide", "Nitrogen", "Helium"),
        1,
        "Step 1: Plants take in sunlight through chlorophyll.\nStep 2: They absorb Carbon Dioxide (CO₂) from the air through tiny leaf pores called stomata.\nStep 3: Using water and light, they turn it into glucose food and release fresh Oxygen!"
    ),
    QuizQuestionItem(
        "Mathematics",
        "If 3x + 5 = 20, what is the value of x?",
        listOf("3", "5", "7", "15"),
        1,
        "Step 1: Subtract 5 from both sides → 3x = 20 − 5 = 15.\nStep 2: Divide both sides by 3 → x = 15 ÷ 3 = 5.\nCheck: 3(5) + 5 = 15 + 5 = 20. Exact match!"
    ),
    QuizQuestionItem(
        "Space & GK",
        "Which planet in our solar system is known as the Red Planet?",
        listOf("Venus", "Jupiter", "Mars", "Mercury"),
        2,
        "Mars looks reddish in the sky because its surface dust is full of iron oxide (rust)! It is the 4th planet from the Sun and home to Olympus Mons, the tallest volcano in the solar system."
    ),
    QuizQuestionItem(
        "English",
        "Which word is a synonym (similar meaning) of 'Courageous'?",
        listOf("Timid", "Brave", "Sleepy", "Silent"),
        1,
        "Courageous means showing strength even when something feels scary — just like being 'Brave'! ('Timid' is actually the opposite/antonym.)"
    ),
    QuizQuestionItem(
        "Mathematics",
        "What is the sum of the three interior angles inside ANY triangle?",
        listOf("90°", "180°", "270°", "360°"),
        1,
        "Step 1: Draw any triangle and tear off its 3 corners.\nStep 2: Line the 3 corners up side-by-side — they ALWAYS form a straight line, which measures exactly 180°!"
    )
)

private val SCRAMBLE_WORDS = listOf(
    Triple("GRAVITY", "Science", "The invisible pull that keeps us on Earth"),
    Triple("GALAXY", "Space", "A giant family of billions of stars"),
    Triple("TRIANGLE", "Maths", "A 3-sided shape whose angles add to 180°"),
    Triple("ATOM", "Science", "Tiny building block of all matter"),
    Triple("COMET", "Space", "An icy traveler with a glowing tail")
)

private data class MemoryTile(val id: Int, val icon: ImageVector, val label: String, val color: Color)

@Composable
fun GamesArcadeScreen(
    onGenerateAiQuiz: suspend (String) -> Result<QuizQuestionItem>,
    onCelebrate: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current

    var selectedGame by remember { mutableIntStateOf(0) } // 0=Quiz, 1=Scramble, 2=Memory
    var totalXp by remember { mutableIntStateOf(0) }

    Box(modifier = Modifier.fillMaxSize()) {
        CosmicVideoBackdrop(style = BackdropStyle.ARCADE)

        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            RoseTopBar(
                title = "Games & Quiz Arcade",
                subtitle = "Play, learn step-by-step & earn XP!",
                onBack = onBack,
                actions = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF5C3E08),
                        border = BorderStroke(1.5.dp, Color(0xFFFFD166))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Star, null, tint = Color(0xFFFFD166), modifier = Modifier.size(16.dp))
                            Text("$totalXp XP", style = MaterialTheme.typography.labelMedium, color = Color(0xFFFFF3CC))
                        }
                    }
                }
            )

            // Game Picker Pills
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple(0, "Quiz Blitz", Color(0xFFFF5FA2)),
                    Triple(1, "Puzzle", Color(0xFF4CC9F0)),
                    Triple(2, "Memory", Color(0xFF34D399))
                ).forEach { (idx, label, color) ->
                    val active = selectedGame == idx
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) color else Color(0xFF201840),
                        border = BorderStroke(2.dp, if (active) Color.White else color.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                selectedGame = idx
                                RoseVerseSfx.bubblePopHeavy(haptic, motion.soundEnabled)
                            }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (active) Color(0xFF140D26) else Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    when (selectedGame) {
                        0 -> QuizBlitzGameCard(
                            onGenerateAiQuiz = onGenerateAiQuiz,
                            onEarnXp = { pts ->
                                totalXp += pts
                                if (pts >= 20) onCelebrate()
                            }
                        )
                        1 -> WordScramblePuzzleCard(
                            onEarnXp = { pts ->
                                totalXp += pts
                                onCelebrate()
                            }
                        )
                        else -> CosmicMemoryMatchCard(
                            onEarnXp = { pts ->
                                totalXp += pts
                                onCelebrate()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizBlitzGameCard(
    onGenerateAiQuiz: suspend (String) -> Result<QuizQuestionItem>,
    onEarnXp: (Int) -> Unit
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current

    var qIdx by remember { mutableIntStateOf(0) }
    var customAiQuestion by remember { mutableStateOf<QuizQuestionItem?>(null) }
    var selectedOpt by remember { mutableStateOf<Int?>(null) }
    var streak by remember { mutableIntStateOf(0) }
    var loadingAi by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }

    val currentQ = customAiQuestion ?: BUILTIN_QUIZ_BANK[qIdx % BUILTIN_QUIZ_BANK.size]
    val answered = selectedOpt != null

    RoseCard(containerColor = Color(0xFF21163F), borderColor = Color(0xFFFF82B2)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(50), color = Color(0xFF561D3E), border = BorderStroke(1.dp, Color(0xFFFF82B2))) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Rounded.Quiz, null, tint = Color(0xFFFFB2D2), modifier = Modifier.size(16.dp))
                        Text(currentQ.subject, style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
                Text("Streak: $streak", fontFamily = BubblegumFontFamily, fontSize = 18.sp, color = Color(0xFFFFE58F))
            }

            Text(currentQ.question, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp, color = Color.White)

            currentQ.options.forEachIndexed { idx, opt ->
                val isSelected = selectedOpt == idx
                val isCorrect = idx == currentQ.correctIndex
                val bg = when {
                    !answered -> Color(0xFF2F2354)
                    isCorrect -> Color(0xFF1A5E46)
                    isSelected -> Color(0xFF6B1E38)
                    else -> Color(0xFF251B42)
                }
                val border = when {
                    !answered -> Color(0xFF8B76C7)
                    isCorrect -> Color(0xFF80FFDB)
                    isSelected -> Color(0xFFFF82A8)
                    else -> Color(0xFF4F407A)
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = bg,
                    border = BorderStroke(2.dp, border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(enabled = !answered) {
                            selectedOpt = idx
                            if (idx == currentQ.correctIndex) {
                                streak += 1
                                RoseVerseSfx.quizCorrect(haptic, motion.soundEnabled)
                                onEarnXp(20 + streak * 5)
                            } else {
                                streak = 0
                                RoseVerseSfx.quizWrong(haptic, motion.soundEnabled)
                            }
                        }
                ) {
                    Text(
                        text = "${('A' + idx)}.  $opt",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    )
                }
            }

            // Careful Step-by-Step Explanation Card!
            AnimatedVisibility(visible = answered) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF1A304A),
                    border = BorderStroke(2.dp, Color(0xFF72D6FF))
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            if (selectedOpt == currentQ.correctIndex) "Awesome! Here's why it's right:" else "Nice try! Let's learn step by step:",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFFFFE58F)
                        )
                        Text(currentQ.explanation, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }

            if (aiError != null) {
                Text(aiError!!, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFF9EB8))
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Playful3DButton(
                    text = "Next Question",
                    icon = Icons.Rounded.Refresh,
                    containerColor = Color(0xFF1F8F68),
                    shadowColor = Color(0xFF105940),
                    onClick = {
                        customAiQuestion = null
                        selectedOpt = null
                        aiError = null
                        qIdx += 1
                    },
                    modifier = Modifier.weight(1f)
                )
                Playful3DButton(
                    text = if (loadingAi) "Creating..." else "AI Quiz",
                    icon = Icons.Rounded.AutoAwesome,
                    containerColor = Color(0xFF7B57E0),
                    shadowColor = Color(0xFF4B2FA3),
                    enabled = !loadingAi,
                    onClick = {
                        loadingAi = true
                        aiError = null
                        scope.launch {
                            val topics = listOf("Science", "Mathematics", "Space & Astronomy", "English Grammar", "World Geography")
                            onGenerateAiQuiz(topics.random())
                                .onSuccess { generated ->
                                    customAiQuestion = generated
                                    selectedOpt = null
                                    RoseVerseSfx.aiExplain(motion.soundEnabled)
                                }
                                .onFailure {
                                    aiError = "Something went wrong"
                                    RoseVerseSfx.softError(haptic, motion.soundEnabled)
                                }
                            loadingAi = false
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            if (loadingAi) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFFC4ADFF), modifier = Modifier.size(26.dp), strokeWidth = 3.dp)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordScramblePuzzleCard(onEarnXp: (Int) -> Unit) {
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current

    var wordIdx by remember { mutableIntStateOf(0) }
    val (targetWord, subject, hint) = SCRAMBLE_WORDS[wordIdx % SCRAMBLE_WORDS.size]
    val scrambledIndices = remember(wordIdx) {
        targetWord.indices.toList().shuffled()
    }
    var picked by remember(wordIdx) { mutableStateOf<List<Int>>(emptyList()) }
    var solved by remember(wordIdx) { mutableStateOf(false) }

    val guess = picked.map { targetWord[it] }.joinToString("")

    RoseCard(containerColor = Color(0xFF172844), borderColor = Color(0xFF72D6FF)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Extension, null, tint = Color(0xFF8CE0FF))
                    Text("Word Scramble Puzzle", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
                Text(subject, style = MaterialTheme.typography.labelMedium, color = Color(0xFFFFE58F))
            }

            Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFF1E385E), border = BorderStroke(1.dp, Color(0xFF72D6FF).copy(alpha = 0.6f)), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Lightbulb, null, tint = Color(0xFFFFD166))
                    Text("Hint: $hint", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }

            // Answer slots
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (solved) Color(0xFF1A5E46) else Color(0xFF101D33),
                border = BorderStroke(2.dp, if (solved) Color(0xFF80FFDB) else Color(0xFF60B2E5)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = guess.ifEmpty { "Tap letter tiles below!" },
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    letterSpacing = 4.sp,
                    color = if (solved) Color(0xFFB5FFE4) else Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 18.dp, horizontal = 12.dp)
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                scrambledIndices.forEach { charIndex ->
                    val used = charIndex in picked
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (used) Color(0xFF283A56) else Color(0xFF3E6EF5),
                        border = BorderStroke(2.dp, if (used) Color(0xFF475C7D) else Color(0xFFBCE4FF)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !used && !solved) {
                                val next = picked + charIndex
                                picked = next
                                val nextWord = next.map { targetWord[it] }.joinToString("")
                                if (nextWord == targetWord) {
                                    solved = true
                                    RoseVerseSfx.gameWin(haptic, motion.soundEnabled)
                                    onEarnXp(30)
                                } else {
                                    RoseVerseSfx.gameFlip(motion.soundEnabled)
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                targetWord[charIndex].toString(),
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = if (used) Color(0xFF7B90B0) else Color.White
                            )
                        }
                    }
                }
            }

            if (solved) {
                Text("Brilliant! You solved $targetWord! +30 XP", fontFamily = BubblegumFontFamily, fontSize = 20.sp, color = Color(0xFF8EFFD2), textAlign = TextAlign.Center)
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Playful3DButton(
                    text = "Reset",
                    containerColor = Color(0xFF4C4170),
                    shadowColor = Color(0xFF2C2347),
                    onClick = { picked = emptyList(); solved = false },
                    modifier = Modifier.weight(1f)
                )
                Playful3DButton(
                    text = "Next Word",
                    containerColor = Color(0xFFD93F87),
                    shadowColor = Color(0xFF8C1C54),
                    onClick = { wordIdx += 1 },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CosmicMemoryMatchCard(onEarnXp: (Int) -> Unit) {
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current

    var roundSeed by remember { mutableIntStateOf(1) }
    val deck = remember(roundSeed) {
        val base = listOf(
            MemoryTile(1, Icons.Rounded.Star, "Star", Color(0xFFFFD166)),
            MemoryTile(2, Icons.Rounded.RocketLaunch, "Rocket", Color(0xFF72D6FF)),
            MemoryTile(3, Icons.Rounded.School, "School", Color(0xFFFF82B2)),
            MemoryTile(4, Icons.Rounded.WbSunny, "Sun", Color(0xFFFFAA6B)),
            MemoryTile(5, Icons.Rounded.AutoAwesome, "Magic", Color(0xFFC4ADFF)),
            MemoryTile(6, Icons.Rounded.SportsEsports, "Game", Color(0xFF80FFDB))
        )
        (base + base).shuffled()
    }
    var flipped by remember(roundSeed) { mutableStateOf<List<Int>>(emptyList()) }
    var matchedIds by remember(roundSeed) { mutableStateOf<Set<Int>>(emptySet()) }
    var moves by remember(roundSeed) { mutableIntStateOf(0) }

    LaunchedEffect(flipped) {
        if (flipped.size == 2) {
            delay(550L)
            val (a, b) = flipped
            if (deck[a].id == deck[b].id) {
                matchedIds = matchedIds + deck[a].id
                RoseVerseSfx.gameMatch(motion.soundEnabled)
                if (matchedIds.size == 6) {
                    RoseVerseSfx.gameWin(haptic, motion.soundEnabled)
                    onEarnXp(40)
                }
            } else {
                RoseVerseSfx.quizWrong(haptic, motion.soundEnabled)
            }
            flipped = emptyList()
        }
    }

    RoseCard(containerColor = Color(0xFF16342F), borderColor = Color(0xFF80FFDB)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Cosmic Memory Match", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text("Moves: $moves", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFFE58F))
            }
            for (row in 0 until 3) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (col in 0 until 4) {
                        val idx = row * 4 + col
                        val tile = deck[idx]
                        val isOpen = idx in flipped || tile.id in matchedIds
                        val flipScale by animateFloatAsState(
                            targetValue = if (isOpen) 1f else 0.94f,
                            animationSpec = spring(dampingRatio = 0.55f),
                            label = "mem_$idx"
                        )
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isOpen) tile.color.copy(alpha = 0.25f) else Color(0xFF234D46),
                            border = BorderStroke(2.dp, if (isOpen) tile.color else Color(0xFF56C2A7)),
                            modifier = Modifier
                                .weight(1f)
                                .height(72.dp)
                                .graphicsLayer { scaleX = flipScale; scaleY = flipScale }
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(enabled = !isOpen && flipped.size < 2) {
                                    RoseVerseSfx.gameFlip(motion.soundEnabled)
                                    flipped = flipped + idx
                                    if (flipped.size == 2) moves += 1
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isOpen) {
                                    Icon(tile.icon, contentDescription = tile.label, tint = tile.color, modifier = Modifier.size(32.dp))
                                } else {
                                    Text("?", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Color(0xFFB5FFE4))
                                }
                            }
                        }
                    }
                }
            }
            if (matchedIds.size == 6) {
                Text("All pairs matched in $moves moves! +40 XP", fontFamily = BubblegumFontFamily, fontSize = 20.sp, color = Color(0xFFFFE58F), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
            Playful3DButton(
                text = "New Game",
                icon = Icons.Rounded.Refresh,
                containerColor = Color(0xFF1F8F68),
                shadowColor = Color(0xFF105940),
                onClick = { roundSeed += 1 },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
