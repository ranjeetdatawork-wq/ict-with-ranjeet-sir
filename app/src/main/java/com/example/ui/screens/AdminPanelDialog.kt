package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.ADMIN_EMAIL
import com.example.data.Enrolment
import com.example.data.EnrolmentStatus
import com.example.data.GOOGLE_FORMS_RESPONSES_URL
import com.example.data.GOOGLE_FORM_URL
import com.example.data.Notice
import com.example.data.UiState
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.isVerifiedAdmin
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.performSignOut
import com.example.ui.components.AccentCard
import com.example.ui.components.PrimaryCtaButton
import com.example.ui.components.TactileButton
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBorder
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.InkNavy
import com.example.ui.theme.LineBorder
import com.example.ui.theme.LocalAccentPalette
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmCreamBg
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedBorder
import com.example.util.formatDateTime
import com.example.util.openUrl
import com.example.util.openWhatsApp
import com.example.viewmodel.SubmitFeedback
import com.google.firebase.auth.FirebaseUser

@Composable
fun AdminPanelDialog(
    currentUser: FirebaseUser?,
    noticesState: UiState<List<Notice>>,
    enrolmentsState: UiState<List<Enrolment>>,
    actionFeedback: SubmitFeedback,
    onClearFeedback: () -> Unit,
    onPostNotice: (title: String, body: String, category: String, pinned: Boolean) -> Unit,
    onToggleNoticePin: (Notice) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onUpdateEnrolmentStatus: (String, EnrolmentStatus) -> Unit,
    onDeleteEnrolment: (String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var authError by remember { mutableStateOf<String?>(null) }
    var authBusy by remember { mutableStateOf(false) }
    var activeTab by remember { mutableIntStateOf(0) } // 0=Notices, 1=Enrolments, 2=Links
    var noticeToDelete by remember { mutableStateOf<Notice?>(null) }
    var enrolmentToDelete by remember { mutableStateOf<Enrolment?>(null) }

    // Attempt silent Credential Manager auto sign-in once when admin dialog opens
    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope
            )
        }
    }

    val isAdminVerified = currentUser.isVerifiedAdmin()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCreamBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = InkNavy,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.AdminPanelSettings,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Admin Panel",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = when {
                            isAdminVerified -> "Verified: ${currentUser?.email}"
                            currentUser != null -> "Unauthorized: ${currentUser.email}"
                            else -> "Google Sign-In required"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (isAdminVerified) GoldBright else Color.White.copy(alpha = 0.75f)
                        ),
                        maxLines = 1
                    )
                }
                if (currentUser != null) {
                    IconButton(
                        onClick = {
                            performSignOut(credentialManager, scope) {
                                authError = null
                            }
                        },
                        modifier = Modifier.testTag("admin_signout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Sign out",
                            tint = Color.White
                        )
                    }
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("admin_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Admin Panel",
                        tint = Color.White
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when {
                // Case 1: Not signed in
                currentUser == null -> {
                    AdminSignInView(
                        authBusy = authBusy,
                        authError = authError,
                        onSignInClick = {
                            authBusy = true
                            authError = null
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onAuthSuccess = { authBusy = false },
                                onAuthError = { err ->
                                    authBusy = false
                                    authError = err
                                },
                                onAuthCancelled = { authBusy = false }
                            )
                        }
                    )
                }

                // Case 2: Signed in, NOT verified techguruwrs@gmail.com
                !isAdminVerified -> {
                    AccentCard(accentColor = WrongRed, backgroundColor = CardWhite) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Block,
                                contentDescription = "Access denied",
                                tint = WrongRed,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "Access Denied",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = WrongRed,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "Signed in as ${currentUser.email ?: "unknown"} (verified: ${currentUser.isEmailVerified}).\n\nOnly verified $ADMIN_EMAIL can post or delete notices and view student enrolments.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate),
                                textAlign = TextAlign.Center
                            )
                            PrimaryCtaButton(
                                text = "Sign Out / Switch Account",
                                onClick = {
                                    performSignOut(credentialManager, scope) {
                                        authError = null
                                    }
                                },
                                testTag = "admin_switch_account_button",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Case 3: Verified Admin Dashboard
                else -> {
                    val notices = (noticesState as? UiState.Success)?.data ?: emptyList()
                    val enrolments = (enrolmentsState as? UiState.Success)?.data ?: emptyList()

                    // Stats summary
                    AdminStatsGrid(noticesCount = notices.size, enrolments = enrolments)

                    // Action feedback banner
                    when (actionFeedback) {
                        is SubmitFeedback.Success -> {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = CorrectGreen.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, CorrectGreenBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = CorrectGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            actionFeedback.message,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = CorrectGreen,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                    TextButton(onClick = onClearFeedback) { Text("OK") }
                                }
                            }
                        }
                        is SubmitFeedback.Error -> {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = WrongRed.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, WrongRedBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        actionFeedback.message,
                                        style = MaterialTheme.typography.bodySmall.copy(color = WrongRed),
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = onClearFeedback) { Text("Dismiss") }
                                }
                            }
                        }
                        else -> Unit
                    }

                    // Segmented tab switcher
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TactileButton(
                            text = "Notices (${notices.size})",
                            active = activeTab == 0,
                            onClick = { activeTab = 0 },
                            testTag = "admin_tab_notices",
                            modifier = Modifier.weight(1f)
                        )
                        TactileButton(
                            text = "Enrolments (${enrolments.size})",
                            active = activeTab == 1,
                            onClick = { activeTab = 1 },
                            testTag = "admin_tab_enrolments",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    when (activeTab) {
                        0 -> {
                            PostNoticeForm(
                                isLoading = actionFeedback is SubmitFeedback.Loading,
                                onPostNotice = onPostNotice
                            )
                            Text(
                                text = "Live Notices",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = InkNavy,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            if (notices.isEmpty()) {
                                AccentCard {
                                    Text(
                                        "No notices posted yet. Use the form above to publish one live.",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate)
                                    )
                                }
                            } else {
                                notices.forEach { n ->
                                    AdminNoticeRow(
                                        notice = n,
                                        onTogglePin = { onToggleNoticePin(n) },
                                        onDelete = { noticeToDelete = n }
                                    )
                                }
                            }
                        }
                        1 -> {
                            AdminEnrolmentsSection(
                                enrolmentsState = enrolmentsState,
                                onUpdateStatus = onUpdateEnrolmentStatus,
                                onDelete = { enrolmentToDelete = it },
                                onWhatsApp = { e ->
                                    val msg = "Hello ${e.studentName}, this is Ranjeet Sir (ICT with Ranjeet Sir) regarding your Class ${e.classLevel} enrolment request."
                                    openWhatsApp(context, msg, e.mobile)
                                }
                            )
                        }
                    }

                    // Quick Links section always accessible at bottom
                    AccentCard(accentColor = GoldAccent, backgroundColor = SoftGold) {
                        Text(
                            text = "Quick Links",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = InkNavy,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TactileButton(
                                text = "Google Form",
                                active = false,
                                leadingIcon = Icons.Outlined.OpenInNew,
                                onClick = { openUrl(context, GOOGLE_FORM_URL) },
                                modifier = Modifier.weight(1f)
                            )
                            TactileButton(
                                text = "Responses",
                                active = false,
                                leadingIcon = Icons.Outlined.OpenInNew,
                                onClick = { openUrl(context, GOOGLE_FORMS_RESPONSES_URL) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }

    noticeToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { noticeToDelete = null },
            title = { Text("Delete Notice?") },
            text = { Text("Permanently remove \"${target.title}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteNotice(target.id)
                    noticeToDelete = null
                }) {
                    Text("Delete", color = WrongRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { noticeToDelete = null }) { Text("Cancel") }
            }
        )
    }

    enrolmentToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { enrolmentToDelete = null },
            title = { Text("Delete Enrolment?") },
            text = { Text("Permanently remove enrolment for ${target.studentName}?") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteEnrolment(target.id)
                    enrolmentToDelete = null
                }) {
                    Text("Delete", color = WrongRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { enrolmentToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AdminSignInView(
    authBusy: Boolean,
    authError: String?,
    onSignInClick: () -> Unit
) {
    AccentCard(accentColor = InkNavy, backgroundColor = CardWhite) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = InkNavy,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = "Admin Sign-In",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = InkNavy,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Students do NOT need to log in to read notices or submit an enrolment form.\n\nOnly verified $ADMIN_EMAIL can sign in here to post/delete notices and view enrolments.",
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate),
                textAlign = TextAlign.Center
            )
            authError?.let {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = WrongRed.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, WrongRedBorder)
                ) {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall.copy(color = WrongRed),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            if (authBusy) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp))
            } else {
                PrimaryCtaButton(
                    text = "Sign in with Google",
                    isGlowingCyan = true,
                    onClick = onSignInClick,
                    testTag = "admin_google_signin_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun AdminStatsGrid(
    noticesCount: Int,
    enrolments: List<Enrolment>
) {
    val palette = LocalAccentPalette.current
    val counts = listOf("9", "10", "11", "12", "Skill").associateWith { cls ->
        enrolments.count { it.classLevel == cls }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatTile("Live Notices", noticesCount.toString(), InkNavy, Modifier.weight(1f))
            StatTile("Enrolments", enrolments.size.toString(), palette.dark, Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            counts.forEach { (cls, count) ->
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, LineBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = count.toString(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = palette.dark,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = if (cls == "Skill") "Skill" else "C$cls",
                            style = MaterialTheme.typography.labelSmall.copy(color = MutedSlate)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = GoldBright,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(color = Color.White.copy(alpha = 0.85f))
            )
        }
    }
}

@Composable
private fun PostNoticeForm(
    isLoading: Boolean,
    onPostNotice: (String, String, String, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var pinned by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AccentCard(accentColor = GoldAccent) {
        Text(
            text = "Post New Notice",
            style = MaterialTheme.typography.titleMedium.copy(
                color = InkNavy,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = title,
            onValueChange = { if (it.length <= 120) title = it; errorMsg = null },
            label = { Text("Notice title *") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_notice_title_input")
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = body,
            onValueChange = { if (it.length <= 1000) body = it; errorMsg = null },
            label = { Text("Notice details *") },
            minLines = 3,
            maxLines = 6,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_notice_body_input")
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = category,
            onValueChange = { if (it.length <= 40) category = it },
            label = { Text("Category (optional, e.g. Exam, Batch, Holiday)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { pinned = !pinned },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = pinned,
                onCheckedChange = { pinned = it },
                modifier = Modifier.testTag("admin_notice_pin_checkbox")
            )
            Text(
                text = "Pin this notice to the top of the notice board",
                style = MaterialTheme.typography.bodySmall.copy(color = InkNavy)
            )
        }
        errorMsg?.let {
            Text(it, style = MaterialTheme.typography.bodySmall.copy(color = WrongRed))
        }
        Spacer(modifier = Modifier.height(8.dp))
        PrimaryCtaButton(
            text = if (isLoading) "Publishing..." else "Publish Live Notice",
            enabled = !isLoading,
            onClick = {
                when {
                    title.trim().length < 2 -> errorMsg = "Enter a notice title."
                    body.trim().length < 2 -> errorMsg = "Enter notice details."
                    else -> {
                        onPostNotice(title.trim(), body.trim(), category.trim(), pinned)
                        title = ""
                        body = ""
                        category = ""
                        pinned = false
                    }
                }
            },
            testTag = "admin_publish_notice_button",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AdminNoticeRow(
    notice: Notice,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit
) {
    AccentCard(
        accentColor = if (notice.pinned) GoldAccent else LocalAccentPalette.current.primary,
        backgroundColor = if (notice.pinned) SoftGold else CardWhite
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = notice.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = InkNavy,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = notice.body,
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${if (notice.pinned) "PINNED · " else ""}${formatDateTime(notice.createdAt)}",
                    style = MaterialTheme.typography.labelSmall.copy(color = MutedSlate)
                )
            }
            IconButton(onClick = onTogglePin) {
                Icon(
                    imageVector = if (notice.pinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                    contentDescription = if (notice.pinned) "Unpin notice" else "Pin notice",
                    tint = if (notice.pinned) InkNavy else MutedSlate
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete notice",
                    tint = WrongRed
                )
            }
        }
    }
}

@Composable
private fun AdminEnrolmentsSection(
    enrolmentsState: UiState<List<Enrolment>>,
    onUpdateStatus: (String, EnrolmentStatus) -> Unit,
    onDelete: (Enrolment) -> Unit,
    onWhatsApp: (Enrolment) -> Unit
) {
    var statusFilter by remember { mutableStateOf<EnrolmentStatus?>(null) }

    when (enrolmentsState) {
        is UiState.Loading -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Center
            ) { CircularProgressIndicator() }
        }
        is UiState.Error -> {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = WrongRed.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, WrongRedBorder)
            ) {
                Text(
                    enrolmentsState.message,
                    style = MaterialTheme.typography.bodySmall.copy(color = WrongRed),
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
        is UiState.Success -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TactileButton(
                    text = "All",
                    active = statusFilter == null,
                    onClick = { statusFilter = null },
                    modifier = Modifier.weight(1f)
                )
                EnrolmentStatus.entries.forEach { st ->
                    TactileButton(
                        text = st.label,
                        active = statusFilter == st,
                        onClick = { statusFilter = st },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            val filtered = enrolmentsState.data.filter {
                statusFilter == null || it.statusEnum == statusFilter
            }
            if (filtered.isEmpty()) {
                AccentCard {
                    Text(
                        "No enrolments match this filter yet.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate)
                    )
                }
            } else {
                filtered.forEach { e ->
                    AccentCard(
                        accentColor = when (e.statusEnum) {
                            EnrolmentStatus.ENROLLED -> CorrectGreen
                            EnrolmentStatus.CONTACTED -> GoldAccent
                            EnrolmentStatus.NEW -> LocalAccentPalette.current.primary
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${e.studentName} · ${if (e.classLevel == "Skill") "Skill" else "Class ${e.classLevel}"}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = InkNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "Mobile: ${e.mobile}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = InkNavy,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = "Parent: ${e.parentName} · Consent: ${if (e.parentConsent) "Yes" else "No"}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (e.parentConsent) CorrectGreen else WrongRed
                                    )
                                )
                                if (e.note.isNotBlank()) {
                                    Text(
                                        text = "Note: ${e.note}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate)
                                    )
                                }
                                Text(
                                    text = formatDateTime(e.createdAt),
                                    style = MaterialTheme.typography.labelSmall.copy(color = MutedSlate)
                                )
                            }
                            IconButton(onClick = { onDelete(e) }) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Delete enrolment",
                                    tint = WrongRed
                                )
                            }
                        }
                        HorizontalDivider(
                            color = LineBorder,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            EnrolmentStatus.entries.forEach { st ->
                                TactileButton(
                                    text = st.label,
                                    active = e.statusEnum == st,
                                    onClick = { onUpdateStatus(e.id, st) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        TactileButton(
                            text = "Message Student on WhatsApp",
                            active = false,
                            leadingIcon = Icons.Outlined.Send,
                            onClick = { onWhatsApp(e) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
