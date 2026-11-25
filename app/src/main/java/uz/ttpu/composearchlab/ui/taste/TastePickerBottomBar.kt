package uz.ttpu.composearchlab.ui.taste

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uz.ttpu.composearchlab.ui.theme.ComposeArchLabTheme

/** Task 14 — a pure function of likedCount and canContinue. */
@Composable
fun TastePickerBottomBar(
    likedCount: Int,
    canContinue: Boolean,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(tonalElevation = 3.dp, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { (likedCount.toFloat() / REQUIRED_LIKES).coerceIn(0f, 1f) },
                    modifier = Modifier.size(40.dp)
                )
                Text("$likedCount", style = MaterialTheme.typography.labelLarge)
            }
            Text(
                text = "$likedCount of $REQUIRED_LIKES picked",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = onContinue, enabled = canContinue) {
                Text("Continue")
            }
        }
    }
}

@Preview(showBackground = true, name = "0 liked")
@Composable
private fun BottomBarZero() = ComposeArchLabTheme {
    TastePickerBottomBar(0, canContinue = false, onContinue = {})
}

@Preview(showBackground = true, name = "2 liked")
@Composable
private fun BottomBarTwo() = ComposeArchLabTheme {
    TastePickerBottomBar(2, canContinue = false, onContinue = {})
}

@Preview(showBackground = true, name = "3 liked")
@Composable
private fun BottomBarThree() = ComposeArchLabTheme {
    TastePickerBottomBar(3, canContinue = true, onContinue = {})
}
