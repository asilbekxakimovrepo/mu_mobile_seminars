package uz.ttpu.composearchlab.ui.signin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.ttpu.composearchlab.ui.theme.ComposeArchLabTheme

/** Task 7 — stateful route: owns the ViewModel, feeds state down, pushes events up. */
@Composable
fun SignInRoute(
    modifier: Modifier = Modifier,
    viewModel: SignInViewModel = viewModel()
) {
    val uiState by viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }

    // Task 8 + 9 — show the Snackbar once per Error, then consume the event.
    LaunchedEffect(uiState) {
        val state = uiState
        if (state is SignInUiState.Error) {
            snackbarHostState.showSnackbar(state.message)
            viewModel.onErrorShown()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        SignInScreen(
            uiState = uiState,
            onSignIn = viewModel::onSignIn,
            modifier = Modifier.padding(padding)
        )
    }
}

/** Task 7 — pure function of its inputs: every state renders without a server. */
@Composable
fun SignInScreen(
    uiState: SignInUiState,
    onSignIn: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var email by rememberSaveable { mutableStateOf("") }
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (uiState) {
            is SignInUiState.SignedIn -> {
                Text("Signed in as ${uiState.email}", style = MaterialTheme.typography.titleLarge)
            }
            else -> {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    enabled = uiState !is SignInUiState.InProgress,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onSignIn(email) },
                    enabled = uiState !is SignInUiState.InProgress,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Sign in") }
                if (uiState is SignInUiState.InProgress) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

/* ---------- Task 7: one @Preview per state ---------- */
@Preview(showBackground = true, name = "Signed out")
@Composable
private fun PreviewSignedOut() =
    ComposeArchLabTheme { SignInScreen(SignInUiState.SignedOut, {}) }

@Preview(showBackground = true, name = "In progress")
@Composable
private fun PreviewInProgress() =
    ComposeArchLabTheme { SignInScreen(SignInUiState.InProgress, {}) }

@Preview(showBackground = true, name = "Error")
@Composable
private fun PreviewError() =
    ComposeArchLabTheme { SignInScreen(SignInUiState.Error("Sign-in failed"), {}) }

@Preview(showBackground = true, name = "Signed in")
@Composable
private fun PreviewSignedIn() =
    ComposeArchLabTheme { SignInScreen(SignInUiState.SignedIn("demir@ttpu.uz"), {}) }
