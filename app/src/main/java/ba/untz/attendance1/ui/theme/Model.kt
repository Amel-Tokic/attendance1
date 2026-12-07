package ba.untz.attendance1

import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class Student(val id: String, val name: String)

enum class Window(val label: String){
    START("start"),
    MIDDLE("middle"),
    END("end")
}

sealed interface CheckInStatus{
    data object OnTime: CheckInStatus
    data class Late(val minutes: Int): CheckInStatus
    data object Absent: CheckInStatus
}

data class CheckIn(
    val student: Student,
    val window: Window,
    val minutes: Int,
    val status: CheckInStatus
)

fun Student.initials() : String =
    name.split(" ")
        .filter { it.isNotBlank() }
        .map { it.first().uppercaseChar() }
        .joinToString("")

fun CheckInStatus.label() : String = when(this) {
    CheckInStatus.OnTime -> "On time"
    is CheckInStatus.Late-> "$minutes min late"
    CheckInStatus.Absent -> "Absent"
}

fun CheckIn.timeText(): String =
    if (status == CheckInStatus.Absent) "–"
    else "%02d:%02d".format(minutes / 60, minutes % 60)

val sampleCheckIns = listOf(
    // START (8:00)
    CheckIn(Student("IB101", "Amina Bajrektarević"), Window.START, 481, CheckInStatus.OnTime),
    CheckIn(Student("IB102", "Amir Imširović"), Window.START, 492, CheckInStatus.Late(12)),
    CheckIn(Student("IB103", "Faris Ćosić"), Window.START, 480, CheckInStatus.OnTime),
    CheckIn(Student("IB104", "Hedija Šišić"), Window.START, 505, CheckInStatus.Late(25)),
    CheckIn(Student("IB105", "Selma Lugavić"), Window.START, 0, CheckInStatus.Absent),
    CheckIn(Student("IB106", "Elma Đonlić"), Window.START, 483, CheckInStatus.OnTime),
    // MIDDLE (10:00) – NOVO
    CheckIn(Student("IB101", "Amina Bajrektarević"), Window.MIDDLE, 601, CheckInStatus.OnTime),
    CheckIn(Student("IB102", "Amir Imširović"), Window.MIDDLE, 602, CheckInStatus.OnTime),
    CheckIn(Student("IB103", "Faris Ćosić"), Window.MIDDLE, 608, CheckInStatus.Late(8)),
    CheckIn(Student("IB104", "Hedija Šišić"), Window.MIDDLE, 600, CheckInStatus.OnTime),
    CheckIn(Student("IB105", "Selma Lugavić"), Window.MIDDLE, 615, CheckInStatus.Late(15)),
    CheckIn(Student("IB106", "Elma Đonlić"), Window.MIDDLE, 603, CheckInStatus.OnTime),
    // END (11:30) – NOVO
    CheckIn(Student("IB101", "Amina Bajrektarević"), Window.END, 690, CheckInStatus.OnTime),
    CheckIn(Student("IB102", "Amir Imširović"), Window.END, 0, CheckInStatus.Absent),
    CheckIn(Student("IB103", "Faris Ćosić"), Window.END, 691, CheckInStatus.OnTime)
)

// ===== Lab 6 =====

data class Lecture(
    val id: String,
    val number: Int,
    val title: String
)

val sampleLectures = listOf(
    Lecture("RMAS-1", 1, "Introduction to Android"),
    Lecture("RMAS-2", 2, "Kotlin basics"),
    Lecture("RMAS-3", 3, "First Compose UI"),
    Lecture("RMAS-4", 4, "State"),
    Lecture("RMAS-5", 5, "Lists and navigation")
)

data class LectureUiState(
    val lecture: Lecture,
    val openWindow: Window? = null,
    val checkIns: List<CheckIn> = emptyList(),
    val query: String = "",
    val onlyLate: Boolean = false,
) {
    val inWindow: List<CheckIn>
        get() = if (openWindow == null) checkIns
        else checkIns.filter { it.window == openWindow }

    val shown: List<CheckIn>
        get() = inWindow.filter {
            it.student.name.contains(query, ignoreCase = true) &&
                    (!onlyLate || it.status is CheckInStatus.Late)
        }
}

// Zadatak 3
class LectureViewModel(lectureId: String) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LectureUiState(
            lecture = sampleLectures.first { it.id == lectureId },
            checkIns = sampleCheckIns
        )
    )
    val uiState: StateFlow<LectureUiState> = _uiState.asStateFlow()

    init {
        Log.d("Lab6", "ViewModel created: $lectureId")
    }

    fun openWindow(window: Window) {
        _uiState.update { it.copy(openWindow = window) }
    }

    fun setQuery(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun setOnlyLate(onlyLate: Boolean) {
        _uiState.update { it.copy(onlyLate = onlyLate) }
    }

    fun addCheckIn(checkIn: CheckIn) {
        _uiState.update { it.copy(checkIns = it.checkIns + checkIn) }
    }

    override fun onCleared() {
        Log.d("Lab6", "ViewModel cleared: ${_uiState.value.lecture.id}")
    }
}
