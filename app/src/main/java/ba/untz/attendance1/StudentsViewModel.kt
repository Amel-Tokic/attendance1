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

// PREDVIDI (Lab 8, Dio 1): Airplane mode, potpuno zatvorim aplikaciju i opet otvorim Students.
// Vidim poruku "No internet or the server is not responding." i dugme Try again, a listu NE.
// Razlog: podaci iz API-ja se čuvaju samo u memoriji ViewModela. Kad se aplikacija zatvori,
// ViewModel nestane, a bez interneta nema odakle da se učita ništa novo.

// PREDVIDI (Zadatak 8): Airplane mode + potpuno zatvaranje + ponovo otvaranje Students: lista
// se vidi iz baze, a iznad nje crvena poruka "Offline. Showing saved students.". Slike se vide
// samo ako ih je Coil već imao u kešu; inače umjesto njih crveni krug.

// Dio 5 koristi ovo za sortiranje
enum class SortOrder { NAME, INDEX }

data class StudentsUiState(
    val students: List<StudentDto> = emptyList(),
    val sort: SortOrder = SortOrder.NAME,     // Dio 5
    val lastSync: Long? = null,               // Dio 5
    val refreshing: Boolean = false,
    val error: String? = null
)

private data class RefreshStatus(val refreshing: Boolean = false, val error: String? = null)

class StudentsViewModel(private val repository: StudentsRepository) : ViewModel() {

    private val status = MutableStateFlow(RefreshStatus())

    // Baza je jedini izvor liste; status osvježavanja se spaja sa njom
    val uiState: StateFlow<StudentsUiState> =
        combine(repository.students, status) { students, st ->
            StudentsUiState(
                students = students,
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

    override fun onCleared() {
        Log.d("Lab8", "StudentsViewModel cleared")
    }
}