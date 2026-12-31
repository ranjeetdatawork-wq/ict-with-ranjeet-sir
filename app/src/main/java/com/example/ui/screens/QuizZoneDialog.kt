package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumData
import com.example.data.Mcq
import com.example.data.QuizChapter
import com.example.data.quizChaptersClass10
import com.example.data.quizChaptersClass9
import com.example.data.quizUnits802Class11
import com.example.data.quizUnits802Class12
import com.example.ui.components.PrimaryCtaButton
import com.example.ui.components.TactileButton
import com.example.ui.theme.CertCream
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBorder
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldTitle
import com.example.ui.theme.InkNavy
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedBorder
import com.example.util.openWhatsApp
import com.example.util.saveCertificateToGallery
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class QuizStage { SETUP, PLAYING, SUMMARY }

private data class QuizCategory(
    val id: String,
    val label: String,
    val classNumber: Int,
    val chapters: List<QuizChapter>
)

private fun buildQuizCategories(): List<QuizCategory> = listOf(
    QuizCategory("c9", "Class 9 (IT 402)", 9, quizChaptersClass9),
    QuizCategory("c10", "Class 10 (IT 402)", 10, quizChaptersClass10),
    QuizCategory(
        "c11",
        "Class 11 (CS 083)",
        11,
        listOf(QuizChapter("CS 083 Mixed Quiz", 0, CurriculumData.classes.getValue(11).quickQuiz))
    ),
    QuizCategory(
        "c12",
        "Class 12 (CS 083)",
        12,
        listOf(QuizChapter("CS 083 Mixed Quiz", 0, CurriculumData.classes.getValue(12).quickQuiz))
    ),
    QuizCategory("it11", "Class 11 (IT 802)", 11, quizUnits802Class11),
    QuizCategory("it12", "Class 12 (IT 802)", 12, quizUnits802Class12)
)

@Composable
fun QuizZoneDialog(
    playerName: String,
    onPlayerNameChange: (String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val context = LocalContext.current
    val categories = remember { buildQuizCategories() }
    var stage by remember { mutableStateOf(QuizStage.SETUP) }
    var selectedCategoryId by remember { mutableStateOf("c9") }
    var activeQuizTitle by remember { mutableStateOf("") }
    var activeClassNumber by remember { mutableIntStateOf(9) }
    var activeQuestions by remember { mutableStateOf<List<Mcq>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }
    val missedQuestions = remember { mutableStateListOf<Mcq>() }

    val category = categories.firstOrNull { it.id == selectedCategoryId } ?: categories.first()

    fun startQuiz(title: String, classNum: Int, questions: List<Mcq>) {
        if (playerName.trim().length < 2) {
            nameError = "Please enter your name first so it prints on your certificate."
            return
        }
        nameError = null
        activeQuizTitle = title
        activeClassNumber = classNum
        activeQuestions = questions.shuffled()
        currentIndex = 0
        score = 0
        selectedOption = null
        missedQuestions.clear()
        stage = QuizStage.PLAYING
    }

    fun startFullWeightedTest(cat: QuizCategory) {
        val weighted = mutableListOf<Mcq>()
        cat.chapters.forEach { ch ->
            if (ch.weight > 0) {
                weighted.addAll(ch.questions.shuffled().take(ch.weight))
            }
        }
        val pool = if (weighted.isNotEmpty()) {
            weighted
        } else {
            cat.chapters.flatMap { it.questions }.shuffled().take(20)
        }
        startQuiz("${cat.label} · Full Test", cat.classNumber, pool)
    }

    val bgBrush = Brush.verticalGradient(
        listOf(Color(0xFF0A1628), Color(0xFF14213D), Color(0xFF1E3A5F))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Quiz Zone",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = if (stage == QuizStage.SETUP) "400+ CBSE MCQs · Live Certificate" else activeQuizTitle,
                        style = MaterialTheme.typography.bodySmall.copy(color = NeonCyan)
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("quiz_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Quiz Zone",
                        tint = Color.White
                    )
                }
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (stage) {
                    QuizStage.SETUP -> {
                        OutlinedTextField(
                            value = playerName,
                            onValueChange = {
                                onPlayerNameChange(it)
                                nameError = null
                            },
                            label = { Text("Your name (for certificate)") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.45f),
                                focusedLabelColor = NeonCyan,
                                unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
                                cursorColor = GoldBright
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_name_input")
                        )
                        nameError?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFFCA5A5)))
                        }

                        Text(
                            text = "Select Subject & Class",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = GoldBright,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        // 2-column grid of subject selectors
                        categories.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { cat ->
                                    TactileButton(
                                        text = cat.label,
                                        active = cat.id == selectedCategoryId,
                                        onClick = { selectedCategoryId = cat.id },
                                        testTag = "quiz_cat_${cat.id}",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        val hasWeights = category.chapters.any { it.weight > 0 }
                        PrimaryCtaButton(
                            text = if (hasWeights) {
                                "Start Full Weighted Test"
                            } else {
                                "Start Mixed Test (20 Questions)"
                            },
                            isGlowingCyan = true,
                            onClick = { startFullWeightedTest(category) },
                            testTag = "quiz_start_full_button",
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Or Practice by Chapter / Unit",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        category.chapters.forEachIndexed { idx, ch ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_chapter_$idx")
                                    .clickable { startQuiz(ch.title, category.classNumber, ch.questions) },
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.09f),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = ch.title,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Text(
                                            text = "${ch.questions.size} MCQs" +
                                                if (ch.weight > 0) " · Weight: ${ch.weight} in full test" else "",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = Color.White.copy(alpha = 0.72f)
                                            )
                                        )
                                    }
                                    Text(
                                        text = "Play →",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = GoldBright,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }

                    QuizStage.PLAYING -> {
                        val total = activeQuestions.size
                        val q = activeQuestions[currentIndex]
                        val correct = q.options.first()
                        val shuffledOptions = remember(currentIndex, activeQuestions) { q.options.shuffled() }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Question ${currentIndex + 1} / $total",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = NeonCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "Score: $score",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (currentIndex + 1).toFloat() / total.coerceAtLeast(1) },
                            color = NeonCyan,
                            trackColor = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            shadowElevation = 4.dp
                        ) {
                            Text(
                                text = q.question,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = InkNavy,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp)
                            )
                        }

                        shuffledOptions.forEach { option ->
                            val answered = selectedOption != null
                            val isSelected = selectedOption == option
                            val isCorrect = option == correct
                            val bgColor = when {
                                !answered -> Color.White.copy(alpha = 0.96f)
                                isCorrect -> Color(0xFFDCFCE7)
                                isSelected -> Color(0xFFFEE2E2)
                                else -> Color.White.copy(alpha = 0.65f)
                            }
                            val borderColor = when {
                                !answered -> NeonCyan.copy(alpha = 0.4f)
                                isCorrect -> CorrectGreen
                                isSelected -> WrongRed
                                else -> Color.Transparent
                            }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !answered) {
                                        selectedOption = option
                                        if (isCorrect) {
                                            score += 1
                                        } else {
                                            missedQuestions.add(q)
                                        }
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = bgColor,
                                border = BorderStroke(2.dp, borderColor)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = InkNavy,
                                            fontWeight = if (answered && (isCorrect || isSelected)) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (answered && isCorrect) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Correct",
                                            tint = CorrectGreen
                                        )
                                    } else if (answered && isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.ErrorOutline,
                                            contentDescription = "Wrong",
                                            tint = WrongRed
                                        )
                                    }
                                }
                            }
                        }

                        if (selectedOption != null) {
                            PrimaryCtaButton(
                                text = if (currentIndex == activeQuestions.lastIndex) "View Certificate & Results" else "Next Question →",
                                isGlowingCyan = true,
                                onClick = {
                                    if (currentIndex == activeQuestions.lastIndex) {
                                        stage = QuizStage.SUMMARY
                                    } else {
                                        currentIndex += 1
                                        selectedOption = null
                                    }
                                },
                                testTag = "quiz_next_button",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    QuizStage.SUMMARY -> {
                        val total = activeQuestions.size.coerceAtLeast(1)
                        val percent = (score * 100) / total
                        val guidance = when {
                            percent >= 90 -> "Outstanding! You have strong mastery of this topic."
                            percent >= 70 -> "Great job! Review the missed questions to reach 90%+."
                            percent >= 50 -> "Good effort! Revise the key concepts below and try again."
                            else -> "Keep practicing! Read the short notes and attempt once more."
                        }
                        val today = remember {
                            SimpleDateFormat("d MMMM yyyy", Locale("en", "IN")).format(Date())
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$score / $total ($percent%)",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        color = GoldBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = guidance,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Live Double-Gold-Border Certificate Preview
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CertCream)
                                .border(4.dp, GoldBorder)
                                .padding(6.dp)
                                .border(1.dp, GoldBorder)
                                .padding(horizontal = 16.dp, vertical = 20.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "ICT with Ranjeet Sir",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = InkNavy,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = if (percent >= 90) "Certificate of Achievement" else "Certificate of Participation",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        color = GoldTitle,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "This certifies that",
                                    style = MaterialTheme.typography.bodySmall.copy(color = InkNavy)
                                )
                                Text(
                                    text = playerName.trim(),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        color = InkNavy,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    textAlign = TextAlign.Center
                                )
                                HorizontalDivider(
                                    color = GoldBorder,
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 2.dp)
                                )
                                Text(
                                    text = "completed the Class $activeClassNumber quiz",
                                    style = MaterialTheme.typography.bodySmall.copy(color = InkNavy)
                                )
                                Text(
                                    text = activeQuizTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = InkNavy,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Score: $score out of $total ($percent%) · $today",
                                    style = MaterialTheme.typography.bodySmall.copy(color = InkNavy)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Ranjeet Sir",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = InkNavy,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "Practice quiz certificate. Not issued by CBSE.",
                                    style = MaterialTheme.typography.labelSmall.copy(color = MutedSlate)
                                )
                            }
                        }

                        // Certificate actions
                        PrimaryCtaButton(
                            text = "Download Certificate (Gallery PNG)",
                            leadingIcon = Icons.Rounded.Download,
                            onClick = {
                                val saved = saveCertificateToGallery(
                                    context = context,
                                    studentName = playerName.trim(),
                                    classNumber = activeClassNumber,
                                    quizTitle = activeQuizTitle,
                                    score = score,
                                    total = total,
                                    percent = percent
                                )
                                Toast.makeText(
                                    context,
                                    if (saved) "Certificate saved to Pictures/ICTwithRanjeetSir" else "Could not save certificate.",
                                    Toast.LENGTH_LONG
                                ).show()
                            },
                            testTag = "quiz_download_cert_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                        TactileButton(
                            text = "Send result to Ranjeet Sir (WhatsApp)",
                            active = true,
                            leadingIcon = Icons.Rounded.Send,
                            onClick = {
                                val msg = "Quiz Result - ICT with Ranjeet Sir\nName: ${playerName.trim()}\nClass: $activeClassNumber\nQuiz: $activeQuizTitle\nScore: $score/$total ($percent%)"
                                openWhatsApp(context, msg)
                            },
                            testTag = "quiz_share_whatsapp_button",
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TactileButton(
                                text = "Try Again",
                                active = false,
                                leadingIcon = Icons.Rounded.Refresh,
                                onClick = { startQuiz(activeQuizTitle, activeClassNumber, activeQuestions) },
                                modifier = Modifier.weight(1f)
                            )
                            TactileButton(
                                text = "Another Quiz",
                                active = false,
                                onClick = { stage = QuizStage.SETUP },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (missedQuestions.isNotEmpty()) {
                            Text(
                                text = "Revise These (${missedQuestions.size})",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            missedQuestions.forEach { m ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White.copy(alpha = 0.96f),
                                    border = BorderStroke(1.dp, WrongRedBorder)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = m.question,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = InkNavy,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Correct: ${m.options.first()}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = CorrectGreen,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
