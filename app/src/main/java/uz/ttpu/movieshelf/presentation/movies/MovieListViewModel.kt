package uz.ttpu.movieshelf.presentation.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.domain.usecase.GetFavoriteMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.GetMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.ToggleFavoriteUseCase
import java.io.IOException

/*
 * Task 15 — flow of control vs direction of dependency:
 * (1) Call order on a heart tap:
 *     MovieItem(UI) -> MovieListViewModel.onFavoriteClick -> ToggleFavoriteUseCase ->
 *     MovieRepositoryImpl.toggleFavorite -> LocalDataSource.setFavorite, then back out.
 * (2) Source-code dependencies all point INWARD (UI -> domain -> nothing; data -> domain).
 *     The one arrow that points opposite to the call is MovieRepositoryImpl -> MovieRepository:
 *     control flows outward into the impl, but the impl DEPENDS on the domain interface.
 * (3) The use case cannot call android.util.Log because the domain module has no Android on
 *     its classpath. The clean way: declare a `Logger` interface in the domain and implement
 *     it in an outer layer — Dependency Inversion again.
 */
sealed interface MovieListUiState {
    data object Loading : MovieListUiState
    data class Success(
        val movies: List<Movie>,
        val isFromCache: Boolean,
        val favoritesOnly: Boolean = false,
    ) : MovieListUiState
    data class Error(val message: String) : MovieListUiState
}

class MovieListViewModel(
    private val getMovies: GetMoviesUseCase,
    private val getFavoriteMovies: GetFavoriteMoviesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<MovieListUiState>(MovieListUiState.Loading)
    val state: StateFlow<MovieListUiState> = _state.asStateFlow()

    private var favoritesOnly = false

    init { load() }

    fun onRefresh() = load()

    fun onFavoritesOnlyChange(enabled: Boolean) {
        favoritesOnly = enabled
        load()
    }

    fun onFavoriteClick(movieId: Int) {
        viewModelScope.launch {
            toggleFavorite(movieId)
            val current = _state.value
            if (current is MovieListUiState.Success) {
                val updated = current.movies.map {
                    if (it.id == movieId) it.copy(isFavorite = !it.isFavorite) else it
                }
                // In the favorites-only view, an un-favorited movie disappears at once.
                val visible = if (favoritesOnly) updated.filter { it.isFavorite } else updated
                _state.value = current.copy(movies = visible)
            }
        }
    }

    private fun load() {
        _state.value = MovieListUiState.Loading
        viewModelScope.launch {
            try {
                val result = if (favoritesOnly) getFavoriteMovies() else getMovies()
                _state.value = MovieListUiState.Success(result.movies, result.isFromCache, favoritesOnly)
            } catch (e: IOException) {
                _state.value = MovieListUiState.Error("Can't load movies. Check your connection and try again.")
            }
        }
    }
}
