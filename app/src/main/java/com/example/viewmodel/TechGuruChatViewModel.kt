package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "TechGuruChatVM"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_HISTORY_TURNS = 20

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class ChatClassContext(val label: String, val promptHint: String, val starters: List<String>) {
    GENERAL(
        label = "General",
        promptHint = "",
        starters = listOf(
            "Batch timings & monthly fees?",
            "Difference between IT 402, IT 802 & CS 083?",
            "How can I prepare well for board exams?",
            "Which notes pack should I choose?"
        )
    ),
    CLASS_9(
        label = "Class 9",
        promptHint = "The student is in CBSE Class 9 (IT 402).",
        starters = listOf(
            "What is BPO vs BPM in short?",
            "Explain Calc formulas with examples",
            "Important shortcuts for Writer",
            "Give me 3 practice MCQs for Class 9"
        )
    ),
    CLASS_10(
        label = "Class 10",
        promptHint = "The student is in CBSE Class 10 (IT 402).",
        starters = listOf(
            "Primary key vs Foreign key with example",
            "What is Goal Seek and Scenarios in Calc?",
            "How are Styles and Templates different?",
            "Important workplace safety rules for exam"
        )
    ),
    CLASS_11_CS(
        label = "Class 11 CS",
        promptHint = "The student is in CBSE Class 11 (Computer Science 083).",
        starters = listOf(
            "Explain Python lists vs tuples",
            "How do for and while loops work in Python?",
            "Convert decimal 25 to binary step by step",
            "Difference between RAM and ROM"
        )
    ),
    CLASS_12_CS(
        label = "Class 12 CS",
        promptHint = "The student is in CBSE Class 12 (Computer Science 083).",
        starters = listOf(
            "Difference between WHERE and HAVING in SQL",
            "Explain Stack push and pop in Python",
            "CSV vs binary file handling in Python",
            "Star vs Bus network topology"
        )
    ),
    IT_802(
        label = "IT 802",
        promptHint = "The student is studying CBSE IT 802 (Class 11/12).",
        starters = listOf(
            "What is JVM and bytecode in Java?",
            "SQL DDL vs DML commands with examples",
            "What are wrapper classes in Java?",
            "Explain try-catch exception handling"
        )
    )
}

enum class ChatRole { USER, ASSISTANT }

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val role: ChatRole,
    val text: String,
    val isStreaming: Boolean = false
)

sealed interface ChatStatus {
    data object Idle : ChatStatus
    data object Thinking : ChatStatus
    data object Streaming : ChatStatus
    data class Error(val message: String, val failedPrompt: String) : ChatStatus
}

data class TechGuruChatUiState(
    val messages: List<ChatMessage> = listOf(WELCOME_MESSAGE),
    val selectedContext: ChatClassContext = ChatClassContext.GENERAL,
    val status: ChatStatus = ChatStatus.Idle
) {
    val isBusy: Boolean
        get() = status is ChatStatus.Thinking || status is ChatStatus.Streaming
}

private val WELCOME_MESSAGE = ChatMessage(
    id = "welcome_techguru",
    role = ChatRole.ASSISTANT,
    text = "Namaste! I am **TechGuru**, your study assistant for **ICT with Ranjeet Sir**.\n\n" +
        "Ask me any doubt from **Class 9–12 IT 402, IT 802, or CS 083** — concepts, SQL queries, Python/Java code, Calc formulas, exam tips, or batch details."
)

private val TECHGURU_SYSTEM_INSTRUCTION: Content = content {
    text(
        """
        You are TechGuru, the friendly, knowledgeable AI study assistant inside the "ICT with Ranjeet Sir" Android app.
        Your audience is Indian CBSE students in Classes 9 to 12.

        Subjects covered:
        - Class 9 & 10: Information Technology (402) — IT-ITeS, Writer, Calc, Impress, Base/DBMS, Health & Safety.
        - Class 11 & 12: Computer Science (083) — Computer systems, Boolean logic, Python, File handling, Data structures (Stacks), Networking, SQL/RDBMS.
        - Class 11 & 12: Information Technology (802) — Computer Organisation, Networking, Office Automation, RDBMS/MySQL, Fundamentals of Java, Web Applications, IT helpdesk skills.

        Coaching & app facts you know accurately:
        - Batch timing: Monday to Saturday, 6 PM to 7 PM (any change is informed to students).
        - Monthly fees: ₹500/month for Classes 9 & 10; ₹750/month for Classes 11 & 12.
        - Notes Store packs (with FREE mind maps): Class 9 ₹299, Class 10 ₹399, Class 11 ₹499, Class 12 ₹599 (regular ₹999).
        - WhatsApp contact for Ranjeet Sir: 8707520083.
        - Enrolment: Students do not need to log in, and parent/guardian consent is required on the enrolment form in the Courses tab.
        - Quiz Zone: Students can practice 400+ chapterwise and weighted MCQs and download practice certificates inside the app.
        - Notice Board: Updated live by Ranjeet Sir on the Home tab.

        Style & safety guidelines:
        - Keep answers clear, encouraging, accurate, and easy to revise for CBSE exams.
        - Use short paragraphs, bullet points, **bold** key terms, and clean code/formula blocks when showing SQL, Python, Java, or Calc formulas.
        - If a student asks for practice questions, give 2–4 crisp MCQs or short questions with answers clearly shown below.
        - Stay focused on studies, IT/CS, career/skill tips, and ICT with Ranjeet Sir coaching information. Politely redirect unrelated or inappropriate questions back to studies.
        - Never guarantee exam marks, never claim to be official CBSE/NCERT, and never ask students to share OTPs, passwords, or private sensitive information.
        """.trimIndent()
    )
}

class TechGuruChatViewModel : ViewModel() {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = TECHGURU_SYSTEM_INSTRUCTION,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
                maxOutputTokens = 2048
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW minimizes latency safely.
        createModel(modelName = PRIMARY_MODEL_NAME, level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = FALLBACK_MODEL_NAME, level = ThinkingLevel.MINIMAL)
    }

    private val history: MutableList<Content> = mutableListOf()

    private val _uiState = MutableStateFlow(TechGuruChatUiState())
    val uiState: StateFlow<TechGuruChatUiState> = _uiState.asStateFlow()

    fun selectContext(context: ChatClassContext) {
        _uiState.update { it.copy(selectedContext = context) }
    }

    fun clearChat() {
        if (_uiState.value.isBusy) return
        history.clear()
        _uiState.value = TechGuruChatUiState(selectedContext = _uiState.value.selectedContext)
    }

    fun dismissError() {
        _uiState.update { state ->
            if (state.status is ChatStatus.Error) state.copy(status = ChatStatus.Idle) else state
        }
    }

    fun sendMessage(rawPrompt: String) {
        val cleanPrompt = rawPrompt.trim()
        if (cleanPrompt.isEmpty() || _uiState.value.isBusy) return

        val selectedCtx = _uiState.value.selectedContext
        val modelPrompt = if (selectedCtx.promptHint.isNotBlank()) {
            "[Context: ${selectedCtx.promptHint}]\n$cleanPrompt"
        } else {
            cleanPrompt
        }

        val userBubble = ChatMessage(role = ChatRole.USER, text = cleanPrompt)
        val assistantId = UUID.randomUUID().toString()

        _uiState.update { state ->
            state.copy(
                messages = state.messages + userBubble,
                status = ChatStatus.Thinking
            )
        }

        streamReply(
            assistantId = assistantId,
            rawDisplayPrompt = cleanPrompt,
            promptForModel = modelPrompt,
            shouldAppendUserToHistory = true
        )
    }

    fun retryLastFailed() {
        val err = _uiState.value.status as? ChatStatus.Error ?: return
        val selectedCtx = _uiState.value.selectedContext
        val modelPrompt = if (selectedCtx.promptHint.isNotBlank()) {
            "[Context: ${selectedCtx.promptHint}]\n${err.failedPrompt}"
        } else {
            err.failedPrompt
        }
        val assistantId = UUID.randomUUID().toString()
        _uiState.update { it.copy(status = ChatStatus.Thinking) }

        streamReply(
            assistantId = assistantId,
            rawDisplayPrompt = err.failedPrompt,
            promptForModel = modelPrompt,
            shouldAppendUserToHistory = true
        )
    }

    private fun streamReply(
        assistantId: String,
        rawDisplayPrompt: String,
        promptForModel: String,
        shouldAppendUserToHistory: Boolean
    ) {
        viewModelScope.launch {
            try {
                val replyText = runWithFallback { model ->
                    // Remove any partial streaming bubble from a failed primary attempt before retrying fallback.
                    removeMessageById(assistantId)
                    _uiState.update { it.copy(status = ChatStatus.Thinking) }

                    val chat = model.startChat(history = history.toList())
                    val accumulated = StringBuilder()
                    var insertedBubble = false

                    chat.sendMessageStream(promptForModel).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            val partial = accumulated.toString()
                            if (!insertedBubble) {
                                insertedBubble = true
                                _uiState.update { state ->
                                    state.copy(
                                        messages = state.messages + ChatMessage(
                                            id = assistantId,
                                            role = ChatRole.ASSISTANT,
                                            text = partial,
                                            isStreaming = true
                                        ),
                                        status = ChatStatus.Streaming
                                    )
                                }
                            } else {
                                updateMessageText(assistantId, partial, isStreaming = true)
                            }
                        }
                    }
                    accumulated.toString()
                }

                if (replyText.isNotBlank()) {
                    updateMessageText(assistantId, replyText, isStreaming = false)
                    if (shouldAppendUserToHistory) {
                        history.add(content("user") { text(promptForModel) })
                        history.add(content("model") { text(replyText) })
                        while (history.size > MAX_HISTORY_TURNS * 2) {
                            history.removeAt(0)
                        }
                    }
                    _uiState.update { it.copy(status = ChatStatus.Idle) }
                    if (BuildConfig.DEBUG) {
                        Log.d(TAG, "TechGuru reply received (${replyText.length} chars)")
                    }
                } else {
                    removeMessageById(assistantId)
                    _uiState.update {
                        it.copy(
                            status = ChatStatus.Error(
                                message = "TechGuru returned an empty reply. Please try again.",
                                failedPrompt = rawDisplayPrompt
                            )
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "TechGuru chat timed out after fallback attempt", e)
                removeMessageById(assistantId)
                _uiState.update {
                    it.copy(
                        status = ChatStatus.Error(
                            message = "Response timed out. Please check your connection and try again.",
                            failedPrompt = rawDisplayPrompt
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "TechGuru chat request failed", e)
                removeMessageById(assistantId)
                _uiState.update {
                    it.copy(
                        status = ChatStatus.Error(
                            message = friendlyAiErrorMessage(e),
                            failedPrompt = rawDisplayPrompt
                        )
                    )
                }
            }
        }
    }

    private fun updateMessageText(id: String, text: String, isStreaming: Boolean) {
        _uiState.update { state ->
            val exists = state.messages.any { it.id == id }
            val updatedList = if (exists) {
                state.messages.map { msg ->
                    if (msg.id == id) msg.copy(text = text, isStreaming = isStreaming) else msg
                }
            } else {
                state.messages + ChatMessage(id = id, role = ChatRole.ASSISTANT, text = text, isStreaming = isStreaming)
            }
            state.copy(messages = updatedList)
        }
    }

    private fun removeMessageById(id: String) {
        _uiState.update { state ->
            if (state.messages.any { it.id == id }) {
                state.copy(messages = state.messages.filterNot { it.id == id })
            } else {
                state
            }
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private fun friendlyAiErrorMessage(e: Exception): String {
        val raw = e.localizedMessage?.trim().orEmpty()
        val lower = raw.lowercase()
        return when {
            "default firebaseapp is not initialized" in lower ->
                "TechGuru AI requires Firebase (google-services.json). Please add GOOGLE_SERVICES_JSON in GitHub Secrets and rebuild."
            "app check" in lower || "403" in lower ->
                "App Check verification failed ($raw). Please restart the app or try again in a moment."
            "quota" in lower || "429" in lower || "resource exhausted" in lower ->
                "TechGuru is busy right now due to high demand. Please retry in a few seconds."
            raw.isNotBlank() -> raw
            else -> "Could not reach TechGuru right now. Please check your internet and retry."
        }
    }
}
