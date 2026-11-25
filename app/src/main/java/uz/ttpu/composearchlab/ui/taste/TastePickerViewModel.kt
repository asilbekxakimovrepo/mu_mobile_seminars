package uz.ttpu.composearchlab.ui.taste

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class TastePickerViewModel : ViewModel() {

    private val _state = MutableStateFlow(TastePickerState())
    val state: StateFlow<TastePickerState> = _state.asStateFlow()

    /** Event up: a tap on an artist card toggles its like. */
    fun onToggleLike(id: Int) {
        _state.update { current ->
            val liked = if (id in current.likedIds) current.likedIds - id
                        else current.likedIds + id
            current.copy(likedIds = liked)
        }
    }

    /** Event up: a tap on a genre chip changes the filter; new state flows down. */
    fun onSelectGenre(genre: String) {
        _state.update { it.copy(selectedGenre = genre) }
    }
}
