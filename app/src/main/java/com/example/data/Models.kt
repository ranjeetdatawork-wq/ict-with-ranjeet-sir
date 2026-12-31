package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val ADMIN_EMAIL = "techguruwrs@gmail.com"
const val WHATSAPP_NUMBER = "918707520083"
const val GOOGLE_FORM_URL =
    "https://docs.google.com/forms/d/e/1FAIpQLSeYIJW0OFqFEcfId811-r9a5oWuuU_MY_SgZ-1w6nXrlvuUQw/viewform"
const val GOOGLE_FORMS_RESPONSES_URL = "https://docs.google.com/forms"

data class SyllabusUnit(
    val title: String,
    val marks: Int,
    val topics: String
)

data class QaItem(
    val question: String,
    val answer: String
)

data class Mcq(
    val question: String,
    val options: List<String> // Index 0 is always the correct answer
)

data class ClassCurriculum(
    val classNumber: Int,
    val subject: String,
    val paperPattern: String,
    val units: List<SyllabusUnit>,
    val importantQa: List<QaItem>,
    val worksheets: List<QaItem>,
    val quickQuiz: List<Mcq>
)

data class It802Unit(
    val title: String,
    val marks: Int,
    val topics: String,
    val notes: String
)

data class It802ClassData(
    val classNumber: Int,
    val units: List<It802Unit>,
    val quiz: List<Mcq>
)

data class QuizChapter(
    val title: String,
    val weight: Int,
    val questions: List<Mcq>
)

data class StoreItem(
    val classNumber: Int,
    val title: String,
    val regularPrice: Int = 999,
    val price: Int
) {
    val discountPercent: Int
        get() = ((regularPrice - price) * 100) / regularPrice
}

data class CbseLink(
    val label: String,
    val url: String
)

data class CbseClassLinks(
    val title: String,
    val links: List<CbseLink>,
    val note: String? = null
)

data class InfoSection(
    val title: String,
    val paragraphs: List<String> = emptyList(),
    val bullets: List<String> = emptyList()
)

@Keep
@IgnoreExtraProperties
data class Notice(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "",
    val authorEmail: String = "",
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class EnrolmentStatus(val value: String, val label: String) {
    NEW("new", "New"),
    CONTACTED("contacted", "Contacted"),
    ENROLLED("enrolled", "Enrolled");

    companion object {
        fun fromRaw(raw: String?): EnrolmentStatus =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: NEW
    }
}

@Keep
@IgnoreExtraProperties
data class Enrolment(
    @DocumentId val id: String = "",
    val studentName: String = "",
    val mobile: String = "",
    val classLevel: String = "9",
    val parentName: String = "",
    val parentConsent: Boolean = false,
    val note: String = "",
    val status: String = EnrolmentStatus.NEW.value,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val statusEnum: EnrolmentStatus
        get() = EnrolmentStatus.fromRaw(status)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class MainTab(val label: String) {
    HOME("Home"),
    QUIZ("Quiz"),
    NOTES("Notes"),
    COURSES("Courses")
}
