package uz.ttpu.composearchlab.ui.signin

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SignInViewModel : ViewModel() {

    private val _uiState = mutableStateOf<SignInUiState>(SignInUiState.SignedOut)
    val uiState: State<SignInUiState> = _uiState

    /** Task 6 — the only place state changes. UI just reports the tap. */
    fun onSignIn(email: String) {
        viewModelScope.launch {
            _uiState.value = SignInUiState.InProgress
            delay(1500)                       // pretend network call
            _uiState.value = if (email.contains("@") && email.isNotBlank()) {
                SignInUiState.SignedIn(email)
            } else {
                SignInUiState.Error("Sign-in failed: enter a valid email")
            }
        }
    }

    /**
     * Task 9 — "the Snackbar was shown" is itself an event. Once the UI reports it,
     * reset the state so the error message appears exactly once (and never again
     * after a rotation).
     */
    fun onErrorShown() {
        if (_uiState.value is SignInUiState.Error) {
            _uiState.value = SignInUiState.SignedOut
        }
    }
}
