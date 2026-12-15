package ba.untz.attendance1

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

data class StudentsUiState(
    val students: List<StudentDto> = emptyList(),
    val sort: SortOrder = SortOrder.NAME,
    val lastSync: Long? = null,
    val refreshing: Boolean = false,
    val error: String? = null
)

private data class RefreshStatus(val refreshing: Boolean = false, val error: String? = null)

class StudentsViewModel(
    private val repository: StudentsRepository,
    private val settings: SettingsRepository
) : ViewModel() {

    private val status = MutableStateFlow(RefreshStatus())

    // Tri izvora: lista iz baze, postavke iz DataStore-a i status osvježavanja
    val uiState: StateFlow<StudentsUiState> =
        combine(repository.students, settings.settings, status) { students, s, st ->
            val sorted = when (s.sort) {
                SortOrder.NAME -> students.sortedBy { it.name }
                SortOrder.INDEX -> students.sortedBy { it.index }
            }
            StudentsUiState(
                students = sorted,
                sort = s.sort,
                lastSync = s.lastSync,
                refreshing = st.refreshing,
                error = st.error
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StudentsUiState())

    init {
        Log.d("Lab8", "StudentsViewModel created")
        refresh()
    }

    fun refresh() {
        status.value = RefreshStatus(refreshing = true)
        viewModelScope.launch {
            try {
                repository.refresh()
                settings.setLastSync(System.currentTimeMillis())
                status.value = RefreshStatus()
            } catch (e: IOException) {
                Log.e("Lab8", "Network error (IOException)", e)
                status.value = RefreshStatus(error = "Offline. Showing saved students.")
            } catch (e: HttpException) {
                Log.e("Lab8", "HTTP error ${e.code()}", e)
                status.value = RefreshStatus(error = "Server error (${e.code()}). Showing saved students.")
            } catch (e: SerializationException) {
                Log.e("Lab8", "Bad JSON (SerializationException)", e)
                status.value = RefreshStatus(error = "Unexpected data from the server. Showing saved students.")
            }
        }
    }

    fun setSort(sort: SortOrder) {
        viewModelScope.launch { settings.setSort(sort) }
    }

    override fun onCleared() {
        Log.d("Lab8", "StudentsViewModel cleared")
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AttendanceApplication
                StudentsViewModel(app.container.studentsRepository, app.container.settingsRepository)
            }
        }
    }
}