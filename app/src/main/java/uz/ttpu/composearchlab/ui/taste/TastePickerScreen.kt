package uz.ttpu.composearchlab.ui.taste

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.ttpu.composearchlab.ui.theme.ComposeArchLabTheme

/** Task 13 — stateful route: collect the StateFlow only while the screen is STARTED. */
@Composable
fun TastePickerRoute(
    modifier: Modifier = Modifier,
    viewModel: TastePickerViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    TastePickerScreen(
        state = state,
        onSelectGenre = viewModel::onSelectGenre,
        onToggleLike = viewModel::onToggleLike,
        onContinue = { /* navigate onward in a real app */ },
        modifier = modifier
    )
}

/** Stateless screen: a pure function of TastePickerState. */
@Composable
fun TastePickerScreen(
    state: TastePickerState,
    onSelectGenre: (String) -> Unit,
    onToggleLike: (Int) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        GenreChips(
            genres = state.genres,
            selected = state.selectedGenre,
            onSelect = onSelectGenre,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        )
        ArtistGrid(
            artists = state.visibleArtists,
            likedIds = state.likedIds,
            onToggle = onToggleLike,
            modifier = Modifier.weight(1f)
        )
        TastePickerBottomBar(
            likedCount = state.likedCount,
            canContinue = state.canContinue,
            onContinue = onContinue
        )
    }
}

/** Task 13 — the "event" row: a tap goes up, selectedGenre changes, new state flows back. */
@Composable
fun GenreChips(
    genres: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        genres.forEach { genre ->
            FilterChip(
                selected = genre == selected,
                onClick = { onSelect(genre) },
                label = { Text(genre) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TastePickerScreenPreview() = ComposeArchLabTheme {
    TastePickerScreen(
        state = TastePickerState(likedIds = setOf(1, 5)),
        onSelectGenre = {}, onToggleLike = {}, onContinue = {}
    )
}
