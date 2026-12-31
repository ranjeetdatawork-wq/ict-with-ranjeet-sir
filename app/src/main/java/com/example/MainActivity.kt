package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.MainTab
import com.example.data.StaticContent
import com.example.data.ThemePreferences
import com.example.firebase.FirebaseRepository
import com.example.firebase.configureAppCheck
import com.example.firebase.isVerifiedAdmin
import com.example.ui.components.BrandTopBar
import com.example.ui.components.QuadNavBar
import com.example.ui.components.QuadNavRail
import com.example.ui.components.StickyCartBar
import com.example.ui.components.ThemePickerGrid
import com.example.ui.screens.AdminPanelDialog
import com.example.ui.screens.CartDialog
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.QuizZoneDialog
import com.example.ui.screens.TechGuruChatDialog
import com.example.ui.theme.IctRanjeetTheme
import com.example.ui.theme.InkNavy
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.WarmCreamBg
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.TechGuruChatViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val appContext = LocalContext.current.applicationContext
            val viewModel: MainViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        MainViewModel(
                            repository = FirebaseRepository.create(appContext),
                            themePreferences = ThemePreferences(appContext)
                        )
                    }
                }
            )
            val chatViewModel: TechGuruChatViewModel = viewModel()
            IctRanjeetApp(viewModel = viewModel, chatViewModel = chatViewModel)
        }
    }
}

@Composable
private fun IctRanjeetApp(
    viewModel: MainViewModel,
    chatViewModel: TechGuruChatViewModel
) {
    val themeIndex by viewModel.themeIndex.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val noticesState by viewModel.noticesState.collectAsStateWithLifecycle()
    val enrolmentsState by viewModel.enrolmentsState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedClass by viewModel.selectedClass.collectAsStateWithLifecycle()
    val selectedStudySection by viewModel.selectedStudySection.collectAsStateWithLifecycle()
    val selectedIt802Class by viewModel.selectedIt802Class.collectAsStateWithLifecycle()
    val selectedIt802Section by viewModel.selectedIt802Section.collectAsStateWithLifecycle()
    val cartClassNumbers by viewModel.cartClassNumbers.collectAsStateWithLifecycle()
    val showThemePicker by viewModel.showThemePicker.collectAsStateWithLifecycle()
    val showCartDialog by viewModel.showCartDialog.collectAsStateWithLifecycle()
    val showQuizZone by viewModel.showQuizZone.collectAsStateWithLifecycle()
    val showAdminPanel by viewModel.showAdminPanel.collectAsStateWithLifecycle()
    val quizPlayerName by viewModel.quizPlayerName.collectAsStateWithLifecycle()
    val enrolmentSubmitState by viewModel.enrolmentSubmitState.collectAsStateWithLifecycle()
    val adminActionState by viewModel.adminActionState.collectAsStateWithLifecycle()
    val chatUiState by chatViewModel.uiState.collectAsStateWithLifecycle()
    var showTechGuruChat by rememberSaveable { mutableStateOf(false) }

    val isAdminVerified = currentUser.isVerifiedAdmin()
    val cartTotal = StaticContent.storeItems
        .filter { it.classNumber in cartClassNumbers }
        .sumOf { it.price }

    IctRanjeetTheme(paletteIndex = themeIndex) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmCreamBg)
        ) {
            val useRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    QuadNavRail(
                        selectedTab = selectedTab,
                        onSelectTab = viewModel::selectTab
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    BrandTopBar(
                        isAdminVerified = isAdminVerified,
                        showThemePicker = showThemePicker,
                        onToggleThemePicker = viewModel::toggleThemePicker,
                        onOpenAdmin = { viewModel.setAdminPanelVisible(true) }
                    )

                    AnimatedVisibility(
                        visible = showThemePicker,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemePickerGrid(
                                selectedIndex = themeIndex,
                                onSelect = viewModel::setThemeIndex,
                                modifier = Modifier.widthIn(max = 600.dp)
                            )
                        }
                    }

                    if (cartClassNumbers.isNotEmpty()) {
                        StickyCartBar(
                            itemCount = cartClassNumbers.size,
                            totalPrice = cartTotal,
                            onOpenCart = { viewModel.setCartVisible(true) }
                        )
                    }

                    // Scrollable main content area with floating TechGuru Chatbox FAB
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = 600.dp)
                                    .padding(bottom = 68.dp)
                            ) {
                                when (selectedTab) {
                                    MainTab.HOME, MainTab.QUIZ -> HomeScreen(
                                        noticesState = noticesState,
                                        selectedClass = selectedClass,
                                        selectedStudySection = selectedStudySection,
                                        selectedIt802Class = selectedIt802Class,
                                        selectedIt802Section = selectedIt802Section,
                                        isAdminVerified = isAdminVerified,
                                        onSelectClass = viewModel::selectClass,
                                        onSelectStudySection = viewModel::selectStudySection,
                                        onSelectIt802Class = viewModel::selectIt802Class,
                                        onSelectIt802Section = viewModel::selectIt802Section,
                                        onOpenQuizZone = { viewModel.setQuizZoneVisible(true) },
                                        onOpenTechGuruChat = { showTechGuruChat = true },
                                        onOpenAdmin = { viewModel.setAdminPanelVisible(true) },
                                        onDeleteNotice = viewModel::deleteNotice
                                    )
                                    MainTab.NOTES -> NotesScreen(
                                        cartClassNumbers = cartClassNumbers,
                                        onToggleCartItem = viewModel::toggleCartItem,
                                        onOpenCart = { viewModel.setCartVisible(true) }
                                    )
                                    MainTab.COURSES -> CoursesScreen(
                                        submitFeedback = enrolmentSubmitState,
                                        onSubmitEnrolment = viewModel::submitEnrolment,
                                        onClearFeedback = viewModel::clearEnrolmentFeedback
                                    )
                                }
                            }
                        }

                        // Floating TechGuru Chatbox Button
                        TechGuruFloatingChatButton(
                            onClick = { showTechGuruChat = true },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .then(if (useRail) Modifier.navigationBarsPadding() else Modifier)
                                .padding(end = 14.dp, bottom = 14.dp)
                        )
                    }

                    if (!useRail) {
                        QuadNavBar(
                            selectedTab = selectedTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }
                }
            }

            // Full-screen overlays with BackHandler
            if (showQuizZone) {
                QuizZoneDialog(
                    playerName = quizPlayerName,
                    onPlayerNameChange = viewModel::updateQuizPlayerName,
                    onClose = { viewModel.setQuizZoneVisible(false) }
                )
            }
            if (showCartDialog) {
                CartDialog(
                    cartClassNumbers = cartClassNumbers,
                    onRemoveItem = viewModel::toggleCartItem,
                    onClose = { viewModel.setCartVisible(false) }
                )
            }
            if (showAdminPanel) {
                AdminPanelDialog(
                    currentUser = currentUser,
                    noticesState = noticesState,
                    enrolmentsState = enrolmentsState,
                    actionFeedback = adminActionState,
                    onClearFeedback = viewModel::clearAdminFeedback,
                    onPostNotice = viewModel::postNotice,
                    onToggleNoticePin = viewModel::toggleNoticePin,
                    onDeleteNotice = viewModel::deleteNotice,
                    onUpdateEnrolmentStatus = { id, status ->
                        viewModel.updateEnrolmentStatus(id, status)
                    },
                    onDeleteEnrolment = viewModel::deleteEnrolment,
                    onClose = { viewModel.setAdminPanelVisible(false) }
                )
            }
            if (showTechGuruChat) {
                TechGuruChatDialog(
                    uiState = chatUiState,
                    onSelectContext = chatViewModel::selectContext,
                    onSendMessage = chatViewModel::sendMessage,
                    onRetry = chatViewModel::retryLastFailed,
                    onDismissError = chatViewModel::dismissError,
                    onClearChat = chatViewModel::clearChat,
                    onClose = { showTechGuruChat = false }
                )
            }
        }
    }
}

@Composable
private fun TechGuruFloatingChatButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(28.dp), ambientColor = NeonCyan, spotColor = NeonCyan)
            .testTag("fab_techguru_chat")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        color = InkNavy,
        border = BorderStroke(1.5.dp, NeonCyan)
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(id = R.drawable.techguru_logo),
                    contentDescription = "Ask TechGuru Chatbox",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, NeonCyan, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF22C55E))
                        .border(1.dp, InkNavy, CircleShape)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Ask TechGuru",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
