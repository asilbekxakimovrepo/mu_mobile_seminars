package uz.ttpu.composearchlab.ui.signin

/** Task 5 — four situations, impossible combinations made unrepresentable. */
sealed interface SignInUiState {
    data object SignedOut : SignInUiState
    data object InProgress : SignInUiState
    data class Error(val message: String) : SignInUiState
    data class SignedIn(val email: String) : SignInUiState
}
