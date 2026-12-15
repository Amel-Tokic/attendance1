package ba.untz.attendance1

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// PREDVIDI: poslije potpunog zatvaranja aplikacije NE moram se opet prijaviti. Firebase SDK
// sprema prijavljenog korisnika (token) na uređaju, pa auth.currentUser odmah vrati korisnika,
// sve dok se ne odjavim (Sign out).

data class AuthUiState(
    val email: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState(email = repository.currentEmail))
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signIn(email: String, password: String) =
        authenticate { repository.signIn(email.trim(), password) }

    fun register(email: String, password: String) =
        authenticate { repository.register(email.trim(), password) }

    fun signOut() {
        repository.signOut()
        _uiState.value = AuthUiState()
    }

    private fun authenticate(block: suspend () -> Unit) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                block()
                _uiState.value = AuthUiState(email = repository.currentEmail)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Lab9", "Auth failed", e)
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Authentication failed.") }
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AttendanceApplication
                AuthViewModel(app.container.authRepository)
            }
        }
    }
}