package ba.untz.attendance1

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LiveUiState(
    val lecture: LiveLecture? = null,
    val isHost: Boolean = false,             // da li ovaj korisnik otvorio prijavu
    val checkIns: List<LiveCheckIn> = emptyList(),
    val busy: Boolean = false,
    val message: String? = null
)

private data class LiveStatus(val busy: Boolean = false, val message: String? = null)

@OptIn(ExperimentalCoroutinesApi::class)
class LiveViewModel(
    private val repository: LiveRepository,
    private val lectureId: String = LIVE_LECTURE_ID
) : ViewModel() {

    private val status = MutableStateFlow(LiveStatus())

    val uiState: StateFlow<LiveUiState> =
        repository.observeLecture(lectureId)
            .catch { e -> status.value = LiveStatus(message = e.message); emit(null) }
            .flatMapLatest { lecture ->
                val isHost = lecture != null && lecture.ownerUid == repository.currentUid
                // listu prijava sluša SAMO profesor
                val checkIns: Flow<List<LiveCheckIn>> = if (isHost) {
                    repository.observeCheckIns(lectureId)
                        .catch { e -> status.value = LiveStatus(message = e.message); emit(emptyList()) }
                } else {
                    flowOf(emptyList())
                }
                combine(checkIns, status) { list, st ->
                    LiveUiState(lecture, isHost, list, st.busy, st.message)
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LiveUiState())

    // Svaka akcija pokreće korutinu, postavi busy, pozove repozitorij i postavi poruku
    private fun action(block: suspend () -> String?) {
        viewModelScope.launch {
            status.value = LiveStatus(busy = true)
            status.value = try {
                LiveStatus(message = block())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Lab9", "Action failed", e)
                LiveStatus(message = e.message ?: "Something went wrong.")
            }
        }
    }

    fun open(code: String) = action {
        repository.openLecture(lectureId, code)
        "Check-in is open."
    }

    fun close() = action {
        repository.closeLecture(lectureId)
        "Check-in is closed."
    }

    fun checkIn(code: String) = action {
        repository.checkIn(lectureId, code) ?: "You are checked in!"
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AttendanceApplication
                LiveViewModel(app.container.liveRepository)
            }
        }
    }
}