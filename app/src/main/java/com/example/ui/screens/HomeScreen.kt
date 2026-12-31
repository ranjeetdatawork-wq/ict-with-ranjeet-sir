package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.ui.theme.BadgeDarkBg
import com.example.ui.theme.NeonCyan
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumData
import com.example.data.Mcq
import com.example.data.Notice
import com.example.data.StaticContent
import com.example.data.SyllabusUnit
import com.example.data.UiState
import com.example.ui.components.AccentCard
import com.example.ui.components.AccordionCard
import com.example.ui.components.HeroHeader
import com.example.ui.components.MindMapTree
import com.example.ui.components.PrimaryCtaButton
import com.example.ui.components.TactileButton
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBorder
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.InkNavy
import com.example.ui.theme.LineBorder
import com.example.ui.theme.LocalAccentPalette
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedBorder
import com.example.util.formatIndianDate
import com.example.util.openUrl
import com.example.util.openWhatsApp

@Composable
fun HomeScreen(
    noticesState: UiState<List<Notice>>,
    selectedClass: Int,
    selectedStudySection: Int,
    selectedIt802Class: Int,
    selectedIt802Section: Int,
    isAdminVerified: Boolean,
    onSelectClass: (Int) -> Unit,
    onSelectStudySection: (Int) -> Unit,
    onSelectIt802Class: (Int) -> Unit,
    onSelectIt802Section: (Int) -> Unit,
    onOpenQuizZone: () -> Unit,
    onOpenTechGuruChat: () -> Unit,
    onOpenAdmin: () -> Unit,
    onDeleteNotice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalAccentPalette.current
    val expandedInfo = remember { mutableStateMapOf<Int, Boolean>() }
    var noticeToDelete by remember { mutableStateOf<Notice?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HeroHeader()

        // Live Firestore Notice Board (public read, NO login required)
        NoticeBoardSection(
            noticesState = noticesState,
            isAdminVerified = isAdminVerified,
            onDeleteClick = { noticeToDelete = it }
        )

        // Glowing Cyan Quiz Zone CTA
        PrimaryCtaButton(
            text = "Open Quiz Zone (400+ MCQs & Certificate)",
            leadingIcon = Icons.Outlined.Quiz,
            isGlowingCyan = true,
            onClick = onOpenQuizZone,
            testTag = "open_quiz_zone_button",
            modifier = Modifier.fillMaxWidth()
        )

        // TechGuru AI Chatbox Student Assistant Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_open_techguru_chat_card")
                .clickable(onClick = onOpenTechGuruChat),
            shape = RoundedCornerShape(14.dp),
            color = InkNavy,
            border = BorderStroke(1.5.dp, NeonCyan),
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = R.drawable.techguru_logo),
                        contentDescription = "TechGuru chat assistant",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, NeonCyan, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF22C55E))
                            .border(1.5.dp, InkNavy, CircleShape)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ask TechGuru Chatbox",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Instant help with IT 402, IT 802, CS 083, SQL, Python & Java doubts.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = NeonCyan.copy(alpha = 0.92f)
                        )
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = NeonCyan
                ) {
                    Text(
                        text = "Chat",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = BadgeDarkBg,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Class 9–12 Study Section
        StudySectionCard(
            selectedClass = selectedClass,
            selectedSection = selectedStudySection,
            onSelectClass = onSelectClass,
            onSelectSection = onSelectStudySection
        )

        // IT 802 (Class 11 & 12) Section
        It802SectionCard(
            selectedClass = selectedIt802Class,
            selectedSection = selectedIt802Section,
            onSelectClass = onSelectIt802Class,
            onSelectSection = onSelectIt802Section
        )

        // Reviews & Comments Form
        ReviewsSection(
            onSubmitReview = { studentName, classLabel, comment ->
                val msg = "Review for ICT with Ranjeet Sir\nName: $studentName\nClass: $classLabel\nComment: $comment"
                openWhatsApp(context, msg)
            }
        )

        // Information Accordions + Discoverable Admin Sign-In entry
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Information",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = palette.dark,
                    fontWeight = FontWeight.Bold
                )
            )
            StaticContent.infoSections.forEachIndexed { idx, section ->
                AccordionCard(
                    title = section.title,
                    expanded = expandedInfo[idx] == true,
                    onToggle = { expandedInfo[idx] = !(expandedInfo[idx] == true) },
                    testTag = "info_accordion_$idx"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        section.paragraphs.forEach { p ->
                            Text(
                                text = p,
                                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate)
                            )
                        }
                        section.bullets.forEach { b ->
                            Text(
                                text = "• $b",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate)
                            )
                        }
                    }
                }
            }

            // Discoverable Admin Portal card
            AccentCard(
                accentColor = InkNavy,
                backgroundColor = SoftGold
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAdminVerified) "Admin Signed In" else "Teacher / Admin Panel",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = InkNavy,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = if (isAdminVerified) {
                                "Manage live notices and student enrolments."
                            } else {
                                "Only techguruwrs@gmail.com can post notices & view enrolments."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TactileButton(
                        text = if (isAdminVerified) "Open" else "Sign In",
                        active = isAdminVerified,
                        leadingIcon = Icons.Outlined.AdminPanelSettings,
                        onClick = onOpenAdmin,
                        testTag = "info_admin_signin_button"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    // Confirm delete dialog for admin quick delete on home notice board
    noticeToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { noticeToDelete = null },
            title = { Text("Delete Notice?") },
            text = { Text("Remove \"${target.title}\" from the live notice board?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteNotice(target.id)
                        noticeToDelete = null
                    }
                ) {
                    Text("Delete", color = WrongRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { noticeToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun NoticeBoardSection(
    noticesState: UiState<List<Notice>>,
    isAdminVerified: Boolean,
    onDeleteClick: (Notice) -> Unit
) {
    val palette = LocalAccentPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Campaign,
                    contentDescription = null,
                    tint = palette.dark,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Notice board",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = palette.dark,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            if (noticesState is UiState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = palette.primary
                )
            }
        }

        when (noticesState) {
            is UiState.Loading -> {
                DefaultWelcomeNoticeCard()
            }
            is UiState.Error -> {
                DefaultWelcomeNoticeCard()
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = WrongRed.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, WrongRedBorder)
                ) {
                    Text(
                        text = noticesState.message,
                        style = MaterialTheme.typography.bodySmall.copy(color = WrongRed),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            is UiState.Success -> {
                if (noticesState.data.isEmpty()) {
                    DefaultWelcomeNoticeCard()
                } else {
                    noticesState.data.forEach { notice ->
                        LiveNoticeCard(
                            notice = notice,
                            isAdminVerified = isAdminVerified,
                            onDeleteClick = { onDeleteClick(notice) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DefaultWelcomeNoticeCard() {
    AccentCard(
        accentColor = GoldAccent,
        backgroundColor = SoftGold
    ) {
        Text(
            text = "Admissions Open · New Batch 2026–27",
            style = MaterialTheme.typography.titleSmall.copy(
                color = InkNavy,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "CBSE Class 9 & 10 (IT 402) and Class 11 & 12 (CS 083 / IT 802). Daily live classes Monday to Saturday, 6 PM to 7 PM. Explore syllabus, notes, and 400+ practice MCQs right here!",
            style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate)
        )
    }
}

@Composable
private fun LiveNoticeCard(
    notice: Notice,
    isAdminVerified: Boolean,
    onDeleteClick: () -> Unit
) {
    val palette = LocalAccentPalette.current
    AccentCard(
        accentColor = if (notice.pinned) GoldAccent else palette.primary,
        backgroundColor = if (notice.pinned) SoftGold else CardWhite
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (notice.pinned) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = InkNavy
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PushPin,
                                    contentDescription = "Pinned",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "PINNED",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = GoldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                    if (notice.category.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = palette.primary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = notice.category,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = palette.dark,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = formatIndianDate(notice.createdAt),
                        style = MaterialTheme.typography.labelSmall.copy(color = MutedSlate)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = notice.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = InkNavy,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = notice.body,
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate)
                )
            }
            if (isAdminVerified) {
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.testTag("home_delete_notice_${notice.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete notice ${notice.title}",
                        tint = WrongRed
                    )
                }
            }
        }
    }
}

@Composable
private fun StudySectionCard(
    selectedClass: Int,
    selectedSection: Int,
    onSelectClass: (Int) -> Unit,
    onSelectSection: (Int) -> Unit
) {
    val palette = LocalAccentPalette.current
    val curriculum = CurriculumData.classes[selectedClass] ?: CurriculumData.classes.getValue(9)
    val tabs = listOf("Syllabus", "Mind map", "Important Q&A", "Worksheet")

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Study by Class",
            style = MaterialTheme.typography.titleLarge.copy(
                color = palette.dark,
                fontWeight = FontWeight.Bold
            )
        )
        // Class 9-12 selector row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(9, 10, 11, 12).forEach { cls ->
                TactileButton(
                    text = "Class $cls",
                    active = cls == selectedClass,
                    onClick = { onSelectClass(cls) },
                    testTag = "class_tab_$cls",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        // Study sub-tab rows (2x2 clean grid so text never clips on small phones)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.take(2).forEachIndexed { i, label ->
                    TactileButton(
                        text = label,
                        active = selectedSection == i,
                        onClick = { onSelectSection(i) },
                        testTag = "study_tab_$i",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.drop(2).forEachIndexed { i, label ->
                    val actualIndex = i + 2
                    TactileButton(
                        text = label,
                        active = selectedSection == actualIndex,
                        onClick = { onSelectSection(actualIndex) },
                        testTag = "study_tab_$actualIndex",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        AccentCard(accentColor = palette.primary) {
            Text(
                text = "Class ${curriculum.classNumber} · ${curriculum.subject}",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = InkNavy,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = curriculum.paperPattern,
                style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate)
            )
            Spacer(modifier = Modifier.height(12.dp))

            when (selectedSection) {
                0 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        curriculum.units.forEachIndexed { index, unit ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.primary.copy(alpha = 0.06f),
                                border = BorderStroke(1.dp, LineBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Unit ${index + 1}: ${unit.title}",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                color = InkNavy,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = unit.topics,
                                            style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = palette.dark
                                    ) {
                                        Text(
                                            text = "${unit.marks}m",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    MindMapTree(
                        rootTitle = "Class ${curriculum.classNumber} · ${curriculum.subject}",
                        units = curriculum.units
                    )
                }
                2 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        curriculum.importantQa.forEachIndexed { idx, qa ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.primary.copy(alpha = 0.06f),
                                border = BorderStroke(1.dp, LineBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Q${idx + 1}. ${qa.question}",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = InkNavy,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Ans: ${qa.answer}",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate)
                                    )
                                }
                            }
                        }
                    }
                }
                3 -> {
                    WorksheetList(items = curriculum.worksheets, keyPrefix = "c${curriculum.classNumber}")
                }
            }
        }
    }
}

@Composable
private fun WorksheetList(
    items: List<com.example.data.QaItem>,
    keyPrefix: String
) {
    val palette = LocalAccentPalette.current
    val revealed = remember(keyPrefix) { mutableStateMapOf<Int, Boolean>() }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEachIndexed { idx, item ->
            val isShown = revealed[idx] == true
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, LineBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { revealed[idx] = !isShown }
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${idx + 1}. ${item.question}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = InkNavy,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (isShown) {
                        Text(
                            text = "Answer: ${item.answer}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = CorrectGreen,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    } else {
                        Text(
                            text = "Tap to reveal answer",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = palette.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun It802SectionCard(
    selectedClass: Int,
    selectedSection: Int,
    onSelectClass: (Int) -> Unit,
    onSelectSection: (Int) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalAccentPalette.current
    val data = CurriculumData.it802Overview[selectedClass] ?: CurriculumData.it802Overview.getValue(11)
    val links = if (selectedClass == 11) {
        StaticContent.it802SyllabusLinksClass11
    } else {
        StaticContent.it802SyllabusLinksClass12
    }
    val subTabs = listOf("Syllabus", "Mind map", "Notes", "20-Q Quiz")

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Information Technology (802)",
            style = MaterialTheme.typography.titleLarge.copy(
                color = palette.dark,
                fontWeight = FontWeight.Bold
            )
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(11, 12).forEach { cls ->
                TactileButton(
                    text = "Class $cls (IT 802)",
                    active = cls == selectedClass,
                    onClick = { onSelectClass(cls) },
                    testTag = "it802_class_$cls",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                subTabs.take(2).forEachIndexed { idx, label ->
                    TactileButton(
                        text = label,
                        active = selectedSection == idx,
                        onClick = { onSelectSection(idx) },
                        testTag = "it802_tab_$idx",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                subTabs.drop(2).forEachIndexed { idx, label ->
                    val actual = idx + 2
                    TactileButton(
                        text = label,
                        active = selectedSection == actual,
                        onClick = { onSelectSection(actual) },
                        testTag = "it802_tab_$actual",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        AccentCard(accentColor = palette.dark) {
            when (selectedSection) {
                0 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        data.units.forEachIndexed { idx, u ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.primary.copy(alpha = 0.06f),
                                border = BorderStroke(1.dp, LineBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Unit ${idx + 1}: ${u.title}",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                color = InkNavy,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Text(
                                            text = u.topics,
                                            style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = palette.dark
                                    ) {
                                        Text(
                                            text = "${u.marks}m",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        links.forEach { link ->
                            TactileButton(
                                text = link.label,
                                active = false,
                                leadingIcon = Icons.Outlined.OpenInNew,
                                onClick = { openUrl(context, link.url) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                1 -> {
                    MindMapTree(
                        rootTitle = "IT 802 · Class $selectedClass",
                        units = data.units.map { SyllabusUnit(it.title, it.marks, it.topics) }
                    )
                }
                2 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        data.units.forEachIndexed { idx, u ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.primary.copy(alpha = 0.06f),
                                border = BorderStroke(1.dp, LineBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "${idx + 1}. ${u.title}",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = palette.dark,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = u.notes,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = InkNavy)
                                    )
                                }
                            }
                        }
                    }
                }
                3 -> {
                    InlineMiniQuiz(
                        questions = data.quiz,
                        quizKey = "it802_$selectedClass"
                    )
                }
            }
        }
    }
}

@Composable
private fun InlineMiniQuiz(
    questions: List<Mcq>,
    quizKey: String
) {
    val palette = LocalAccentPalette.current
    var qIndex by remember(quizKey) { mutableIntStateOf(0) }
    var score by remember(quizKey) { mutableIntStateOf(0) }
    var selectedOption by remember(quizKey, qIndex) { mutableStateOf<String?>(null) }
    var finished by remember(quizKey) { mutableStateOf(false) }

    val shuffledOptions = remember(quizKey, qIndex) {
        if (qIndex in questions.indices) questions[qIndex].options.shuffled() else emptyList()
    }

    if (finished) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Quiz Complete!",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = InkNavy,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Score: $score / ${questions.size} (${(score * 100) / questions.size}%)",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = palette.dark,
                    fontWeight = FontWeight.Bold
                )
            )
            PrimaryCtaButton(
                text = "Restart 20-Q Quiz",
                onClick = {
                    qIndex = 0
                    score = 0
                    selectedOption = null
                    finished = false
                }
            )
        }
        return
    }

    val current = questions[qIndex]
    val correct = current.options.first()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Question ${qIndex + 1} of ${questions.size}",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = palette.dark,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Score: $score",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = CorrectGreen,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Text(
            text = current.question,
            style = MaterialTheme.typography.titleSmall.copy(
                color = InkNavy,
                fontWeight = FontWeight.Bold
            )
        )
        shuffledOptions.forEach { option ->
            val answered = selectedOption != null
            val isSelected = selectedOption == option
            val isCorrect = option == correct
            val bg = when {
                !answered -> CardWhite
                isCorrect -> CorrectGreen.copy(alpha = 0.14f)
                isSelected -> WrongRed.copy(alpha = 0.14f)
                else -> CardWhite
            }
            val border = when {
                !answered -> LineBorder
                isCorrect -> CorrectGreenBorder
                isSelected -> WrongRedBorder
                else -> LineBorder
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !answered) {
                        selectedOption = option
                        if (isCorrect) score += 1
                    },
                shape = RoundedCornerShape(10.dp),
                color = bg,
                border = BorderStroke(1.5.dp, border)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = InkNavy,
                            fontWeight = if (answered && (isCorrect || isSelected)) FontWeight.Bold else FontWeight.Normal
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    if (answered && isCorrect) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Correct",
                            tint = CorrectGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    } else if (answered && isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = "Wrong",
                            tint = WrongRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
        if (selectedOption != null) {
            PrimaryCtaButton(
                text = if (qIndex == questions.lastIndex) "See Score" else "Next Question",
                onClick = {
                    if (qIndex == questions.lastIndex) {
                        finished = true
                    } else {
                        qIndex += 1
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ReviewsSection(
    onSubmitReview: (String, String, String) -> Unit
) {
    val palette = LocalAccentPalette.current
    var name by remember { mutableStateOf("") }
    var cls by remember { mutableStateOf("10") }
    var comment by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AccentCard(accentColor = GoldAccent) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.RateReview,
                contentDescription = null,
                tint = palette.dark,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Reviews and comments",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = InkNavy,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Share your feedback with Ranjeet Sir on WhatsApp.",
            style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate)
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it; errorMsg = null },
            label = { Text("Your name") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("review_name_input")
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("9", "10", "11", "12").forEach { c ->
                TactileButton(
                    text = c,
                    active = cls == c,
                    onClick = { cls = c },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = comment,
            onValueChange = { comment = it; errorMsg = null },
            label = { Text("Your review or comment") },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("review_comment_input")
        )
        errorMsg?.let {
            Spacer(modifier = Modifier.height(4.dp))
            Text(it, style = MaterialTheme.typography.bodySmall.copy(color = WrongRed))
        }
        Spacer(modifier = Modifier.height(10.dp))
        PrimaryCtaButton(
            text = "Send Review on WhatsApp",
            onClick = {
                if (name.trim().length < 2 || comment.trim().length < 4) {
                    errorMsg = "Please enter your name and comment."
                } else {
                    onSubmitReview(name.trim(), "Class $cls", comment.trim())
                }
            },
            testTag = "review_submit_button",
            modifier = Modifier.fillMaxWidth()
        )
    }
}
