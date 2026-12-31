package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Enrolment
import com.example.data.EnrolmentStatus
import com.example.data.MainTab
import com.example.data.Notice
import com.example.data.ThemePreferences
import com.example.data.UiState
import com.example.firebase.FirebaseRepository
import com.example.firebase.authStateFlow
import com.example.firebase.friendlyFirestoreMessage
import com.example.firebase.isVerifiedAdmin
import com.example.firebase.safeFirebaseAuth
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: FirebaseRepository,
    private val themePreferences: ThemePreferences,
    private val auth: FirebaseAuth? = safeFirebaseAuth()
) : ViewModel() {

    // Reactive auth user state
    val currentUser: StateFlow<FirebaseUser?> = (auth?.authStateFlow() ?: flowOf(null))
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = auth?.currentUser
        )

    // Selected accent color palette (persisted via DataStore)
    val themeIndex: StateFlow<Int> = themePreferences.themeIndexFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = 0
        )

    // Public live notices — NO sign-in required
    val noticesState: StateFlow<UiState<List<Notice>>> = repository.observeNotices()
        .map<List<Notice>, UiState<List<Notice>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(UiState.Error(friendlyFirestoreMessage(fsError ?: error, "Unable to load live notices.")))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    // Admin-ONLY enrolments stream — NEVER queries Firestore unless verified techguruwrs@gmail.com
    val enrolmentsState: StateFlow<UiState<List<Enrolment>>> = currentUser
        .flatMapLatest { user ->
            if (user.isVerifiedAdmin()) {
                repository.observeEnrolments()
                    .map<List<Enrolment>, UiState<List<Enrolment>>> { UiState.Success(it) }
                    .catch { error ->
                        val fsError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsError == null && error is CancellationException) throw error
                        emit(
                            UiState.Error(
                                friendlyFirestoreMessage(
                                    fsError ?: error,
                                    "Unable to load enrolments."
                                )
                            )
                        )
                    }
            } else {
                flowOf(UiState.Success(emptyList()))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Success(emptyList())
        )

    // UI navigation & study states
    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _selectedClass = MutableStateFlow(9)
    val selectedClass: StateFlow<Int> = _selectedClass.asStateFlow()

    private val _selectedStudySection = MutableStateFlow(0) // 0=Syllabus, 1=Mind map, 2=Important Q&A, 3=Worksheet
    val selectedStudySection: StateFlow<Int> = _selectedStudySection.asStateFlow()

    private val _selectedIt802Class = MutableStateFlow(11)
    val selectedIt802Class: StateFlow<Int> = _selectedIt802Class.asStateFlow()

    private val _selectedIt802Section = MutableStateFlow(0) // 0=Syllabus, 1=Mind map, 2=Notes, 3=Quiz
    val selectedIt802Section: StateFlow<Int> = _selectedIt802Section.asStateFlow()

    private val _cartClassNumbers = MutableStateFlow<Set<Int>>(emptySet())
    val cartClassNumbers: StateFlow<Set<Int>> = _cartClassNumbers.asStateFlow()

    private val _showThemePicker = MutableStateFlow(false)
    val showThemePicker: StateFlow<Boolean> = _showThemePicker.asStateFlow()

    private val _showCartDialog = MutableStateFlow(false)
    val showCartDialog: StateFlow<Boolean> = _showCartDialog.asStateFlow()

    private val _showQuizZone = MutableStateFlow(false)
    val showQuizZone: StateFlow<Boolean> = _showQuizZone.asStateFlow()

    private val _showAdminPanel = MutableStateFlow(false)
    val showAdminPanel: StateFlow<Boolean> = _showAdminPanel.asStateFlow()

    private val _quizPlayerName = MutableStateFlow("")
    val quizPlayerName: StateFlow<String> = _quizPlayerName.asStateFlow()

    // Form submission status feedback
    private val _enrolmentSubmitState = MutableStateFlow<SubmitFeedback>(SubmitFeedback.Idle)
    val enrolmentSubmitState: StateFlow<SubmitFeedback> = _enrolmentSubmitState.asStateFlow()

    private val _adminActionState = MutableStateFlow<SubmitFeedback>(SubmitFeedback.Idle)
    val adminActionState: StateFlow<SubmitFeedback> = _adminActionState.asStateFlow()

    fun selectTab(tab: MainTab) {
        if (tab == MainTab.QUIZ) {
            _showQuizZone.value = true
        } else {
            _selectedTab.value = tab
        }
    }

    fun selectClass(classNumber: Int) {
        _selectedClass.value = classNumber
    }

    fun selectStudySection(index: Int) {
        _selectedStudySection.value = index
    }

    fun selectIt802Class(classNumber: Int) {
        _selectedIt802Class.value = classNumber
    }

    fun selectIt802Section(index: Int) {
        _selectedIt802Section.value = index
    }

    fun toggleThemePicker() {
        _showThemePicker.value = !_showThemePicker.value
    }

    fun setThemeIndex(index: Int) {
        viewModelScope.launch {
            themePreferences.setThemeIndex(index)
        }
    }

    fun toggleCartItem(classNumber: Int) {
        val current = _cartClassNumbers.value.toMutableSet()
        if (!current.add(classNumber)) current.remove(classNumber)
        _cartClassNumbers.value = current
    }

    fun setCartVisible(visible: Boolean) {
        _showCartDialog.value = visible
    }

    fun setQuizZoneVisible(visible: Boolean) {
        _showQuizZone.value = visible
    }

    fun setAdminPanelVisible(visible: Boolean) {
        _showAdminPanel.value = visible
        if (!visible) _adminActionState.value = SubmitFeedback.Idle
    }

    fun updateQuizPlayerName(name: String) {
        _quizPlayerName.value = name
    }

    fun clearEnrolmentFeedback() {
        _enrolmentSubmitState.value = SubmitFeedback.Idle
    }

    fun clearAdminFeedback() {
        _adminActionState.value = SubmitFeedback.Idle
    }

    fun submitEnrolment(
        studentName: String,
        mobile: String,
        classLevel: String,
        parentName: String,
        parentConsent: Boolean,
        note: String
    ) {
        if (_enrolmentSubmitState.value is SubmitFeedback.Loading) return
        _enrolmentSubmitState.value = SubmitFeedback.Loading
        viewModelScope.launch {
            val result = repository.submitEnrolment(
                studentName = studentName,
                mobile = mobile,
                classLevel = classLevel,
                parentName = parentName,
                parentConsent = parentConsent,
                note = note
            )
            result.fold(
                onSuccess = {
                    _enrolmentSubmitState.value = SubmitFeedback.Success(
                        "Enrolment submitted securely. Ranjeet Sir will contact you soon."
                    )
                },
                onFailure = { error ->
                    val message = if (error is IllegalArgumentException || error is IllegalStateException) {
                        error.message ?: "Please check all enrolment fields."
                    } else {
                        friendlyFirestoreMessage(error, "Could not submit enrolment right now.")
                    }
                    _enrolmentSubmitState.value = SubmitFeedback.Error(message)
                }
            )
        }
    }

    fun postNotice(title: String, body: String, category: String, pinned: Boolean) {
        if (_adminActionState.value is SubmitFeedback.Loading) return
        _adminActionState.value = SubmitFeedback.Loading
        viewModelScope.launch {
            repository.postNotice(title, body, category, pinned).fold(
                onSuccess = {
                    _adminActionState.value = SubmitFeedback.Success("Notice posted live to the notice board.")
                },
                onFailure = { error ->
                    val msg = if (error is IllegalArgumentException || error is IllegalStateException) {
                        error.message ?: "Could not post notice."
                    } else {
                        friendlyFirestoreMessage(error, "Failed to post notice.")
                    }
                    _adminActionState.value = SubmitFeedback.Error(msg)
                }
            )
        }
    }

    fun toggleNoticePin(notice: Notice) {
        viewModelScope.launch {
            repository.toggleNoticePin(notice).onFailure { error ->
                _adminActionState.value = SubmitFeedback.Error(
                    friendlyFirestoreMessage(error, "Failed to update notice.")
                )
            }
        }
    }

    fun deleteNotice(noticeId: String) {
        viewModelScope.launch {
            repository.deleteNotice(noticeId).fold(
                onSuccess = {
                    _adminActionState.value = SubmitFeedback.Success("Notice deleted.")
                },
                onFailure = { error ->
                    _adminActionState.value = SubmitFeedback.Error(
                        friendlyFirestoreMessage(error, "Failed to delete notice.")
                    )
                }
            )
        }
    }

    fun updateEnrolmentStatus(enrolmentId: String, status: EnrolmentStatus, note: String? = null) {
        viewModelScope.launch {
            repository.updateEnrolmentStatus(enrolmentId, status, note).fold(
                onSuccess = {
                    _adminActionState.value = SubmitFeedback.Success("Marked as ${status.label}.")
                },
                onFailure = { error ->
                    _adminActionState.value = SubmitFeedback.Error(
                        friendlyFirestoreMessage(error, "Failed to update enrolment.")
                    )
                }
            )
        }
    }

    fun deleteEnrolment(enrolmentId: String) {
        viewModelScope.launch {
            repository.deleteEnrolment(enrolmentId).fold(
                onSuccess = {
                    _adminActionState.value = SubmitFeedback.Success("Enrolment deleted.")
                },
                onFailure = { error ->
                    _adminActionState.value = SubmitFeedback.Error(
                        friendlyFirestoreMessage(error, "Failed to delete enrolment.")
                    )
                }
            )
        }
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5000L
    }
}

sealed interface SubmitFeedback {
    data object Idle : SubmitFeedback
    data object Loading : SubmitFeedback
    data class Success(val message: String) : SubmitFeedback
    data class Error(val message: String) : SubmitFeedback
}
