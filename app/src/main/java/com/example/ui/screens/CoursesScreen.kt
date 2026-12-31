package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.GOOGLE_FORM_URL
import com.example.ui.components.AccentCard
import com.example.ui.components.PrimaryCtaButton
import com.example.ui.components.TactileButton
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBorder
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.InkNavy
import com.example.ui.theme.LocalAccentPalette
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedBorder
import com.example.util.openUrl
import com.example.util.openWhatsApp
import com.example.viewmodel.SubmitFeedback

@Composable
fun CoursesScreen(
    submitFeedback: SubmitFeedback,
    onSubmitEnrolment: (
        studentName: String,
        mobile: String,
        classLevel: String,
        parentName: String,
        parentConsent: Boolean,
        note: String
    ) -> Unit,
    onClearFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalAccentPalette.current

    var selectedClassLevel by remember { mutableStateOf("10") }
    var studentName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var parentName by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var parentConsent by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var lastSubmittedSummary by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(submitFeedback) {
        if (submitFeedback is SubmitFeedback.Success) {
            val cleanClass = if (selectedClassLevel == "Skill") "Skill Course" else "Class $selectedClassLevel"
            lastSubmittedSummary =
                "New Enrolment Request\nStudent: ${studentName.trim()}\nClass: $cleanClass\nMobile: ${mobile.trim()}\nParent/Guardian: ${parentName.trim()}\nParent Consent: Yes" +
                    if (note.isNotBlank()) "\nNote: ${note.trim()}" else ""
            studentName = ""
            mobile = ""
            parentName = ""
            note = ""
            parentConsent = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Courses & Enrolment",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = palette.dark,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Join live CBSE batches or practical skill courses with Ranjeet Sir.",
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate)
            )
        }

        // Skill Courses Card
        AccentCard(
            accentColor = GoldAccent,
            backgroundColor = SoftGold
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.WorkspacePremium,
                    contentDescription = null,
                    tint = InkNavy,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Skill Development Courses",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = InkNavy,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Hands-on training in Office Automation, Python basics, SQL, Web basics, and exam-ready practicals.",
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TactileButton(
                    text = "Google Form",
                    active = false,
                    leadingIcon = Icons.Outlined.OpenInNew,
                    onClick = { openUrl(context, GOOGLE_FORM_URL) },
                    testTag = "skill_google_form_button",
                    modifier = Modifier.weight(1f)
                )
                TactileButton(
                    text = "Ask on WhatsApp",
                    active = true,
                    onClick = {
                        openWhatsApp(context, "Hello Ranjeet Sir, I want details about the Skill Courses.")
                    },
                    testTag = "skill_whatsapp_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Live Batch Fee Overview
        AccentCard(accentColor = palette.primary) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.School,
                    contentDescription = null,
                    tint = palette.dark,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Join the full course",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = InkNavy,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Mon–Sat, 6 pm to 7 pm · Class 9–10: ₹500/month · Class 11–12: ₹750/month.",
                style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate)
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Privacy & no-login assurance banner
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.primary.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = palette.dark,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "No login needed. Enrolments require parent consent and can only be viewed by Ranjeet Sir.",
                        style = MaterialTheme.typography.bodySmall.copy(color = InkNavy)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Select Class / Course",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = InkNavy,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("9", "10", "11", "12", "Skill").forEach { level ->
                    TactileButton(
                        text = level,
                        active = selectedClassLevel == level,
                        onClick = { selectedClassLevel = level },
                        testTag = "enrol_class_$level",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = studentName,
                onValueChange = {
                    studentName = it
                    localError = null
                    if (submitFeedback !is SubmitFeedback.Idle) onClearFeedback()
                },
                label = { Text("Student full name *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("enrol_student_name")
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = mobile,
                onValueChange = { input ->
                    if (input.length <= 10 && input.all { it.isDigit() }) {
                        mobile = input
                        localError = null
                    }
                },
                label = { Text("10-digit mobile number *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("enrol_mobile")
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = parentName,
                onValueChange = {
                    parentName = it
                    localError = null
                },
                label = { Text("Parent / Guardian full name *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("enrol_parent_name")
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = note,
                onValueChange = {
                    if (it.length <= 400) note = it
                },
                label = { Text("School / board / message (optional)") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("enrol_note")
            )

            Spacer(modifier = Modifier.height(8.dp))
            // Mandatory Parent Consent Checkbox
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        parentConsent = !parentConsent
                        localError = null
                    },
                shape = RoundedCornerShape(10.dp),
                color = if (parentConsent) CorrectGreen.copy(alpha = 0.08f) else SoftGold,
                border = BorderStroke(
                    1.dp,
                    if (parentConsent) CorrectGreenBorder else GoldAccent.copy(alpha = 0.7f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = parentConsent,
                        onCheckedChange = {
                            parentConsent = it
                            localError = null
                        },
                        colors = CheckboxDefaults.colors(checkedColor = CorrectGreen),
                        modifier = Modifier.testTag("enrol_parent_consent_checkbox")
                    )
                    Text(
                        text = "I confirm parent/guardian permission to submit this enrolment request for Ranjeet Sir to contact us.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = InkNavy,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            // Validation / Submit Feedback
            localError?.let { msg ->
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = WrongRed.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, WrongRedBorder)
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall.copy(color = WrongRed),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            when (submitFeedback) {
                is SubmitFeedback.Error -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = WrongRed.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, WrongRedBorder)
                    ) {
                        Text(
                            text = submitFeedback.message,
                            style = MaterialTheme.typography.bodySmall.copy(color = WrongRed),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                is SubmitFeedback.Success -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CorrectGreen.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, CorrectGreenBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Success",
                                    tint = CorrectGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = submitFeedback.message,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = CorrectGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            lastSubmittedSummary?.let { summary ->
                                TactileButton(
                                    text = "Also send on WhatsApp",
                                    active = false,
                                    leadingIcon = Icons.Outlined.Send,
                                    onClick = { openWhatsApp(context, summary) },
                                    testTag = "enrol_also_whatsapp_button",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
                else -> Unit
            }

            Spacer(modifier = Modifier.height(12.dp))
            val isLoading = submitFeedback is SubmitFeedback.Loading
            if (isLoading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Submitting securely...", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                PrimaryCtaButton(
                    text = "Submit Enrolment Request",
                    onClick = {
                        when {
                            studentName.trim().length < 2 ->
                                localError = "Please enter the student's full name."
                            mobile.trim().length != 10 || !mobile.all { it.isDigit() } ->
                                localError = "Please enter a valid 10-digit mobile number."
                            parentName.trim().length < 2 ->
                                localError = "Please enter the parent or guardian's full name."
                            !parentConsent ->
                                localError = "Please tick the parent/guardian consent checkbox before submitting."
                            else -> {
                                localError = null
                                onSubmitEnrolment(
                                    studentName.trim(),
                                    mobile.trim(),
                                    selectedClassLevel,
                                    parentName.trim(),
                                    parentConsent,
                                    note.trim()
                                )
                            }
                        }
                    },
                    testTag = "enrol_submit_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
