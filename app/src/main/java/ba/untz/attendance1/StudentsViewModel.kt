package ba.untz.attendance1

// PREDVIDI (Lab 8, Dio 1): Airplane mode, potpuno zatvorim aplikaciju i opet otvorim Students.
// Vidim poruku "No internet or the server is not responding." i dugme Try again, a listu NE.
// Razlog: podaci iz API-ja se čuvaju samo u memoriji ViewModela. Kad se aplikacija zatvori,
// ViewModel nestane, a bez interneta nema odakle da se učita ništa novo.

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

sealed interface StudentsUiState {
    data object Loading : StudentsUiState
    data class Success(val students: List<StudentDto>) : StudentsUiState
    data class Error(val message: String) : StudentsUiState
}

// PREDVIDI: kad bismo hvatali samo IOException, a JSON na GitHubu je pokvaren, stigao bi
// SerializationException koji niko ne hvata. Izuzetak bi izašao iz viewModelScope.launch
// i aplikacija bi PALA (crash), umjesto da prikaže poruku.
class StudentsViewModel(
    private val api: StudentsApi = Network.api
) : ViewModel() {

    private val _uiState = MutableStateFlow<StudentsUiState>(StudentsUiState.Loading)
    val uiState: StateFlow<StudentsUiState> = _uiState.asStateFlow()

    init {
        Log.d("Lab7", "StudentsViewModel created")
        load()
    }

    fun load() {
        _uiState.value = StudentsUiState.Loading
        viewModelScope.launch {
            try {
                val students = api.getStudents()
                _uiState.value = StudentsUiState.Success(students)
                Log.d("Lab7", "Loaded ${students.size} students")
            } catch (e: IOException) {
                Log.e("Lab7", "Network error (IOException)", e)
                _uiState.value = StudentsUiState.Error("No internet or the server is not responding.")
            } catch (e: HttpException) {
                Log.e("Lab7", "HTTP error ${e.code()}", e)
                _uiState.value = StudentsUiState.Error("The server returned an error (${e.code()}). The file may not exist.")
            } catch (e: SerializationException) {
                Log.e("Lab7", "Bad JSON (SerializationException)", e)
                _uiState.value = StudentsUiState.Error("The server sent data in an unexpected format.")
            }
        }
    }

    override fun onCleared() {
        Log.d("Lab7", "StudentsViewModel cleared")
    }
}