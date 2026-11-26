package uz.ttpu.movieshelf.domain.repository

import uz.ttpu.movieshelf.domain.model.MoviesResult

/**
 * Task 6 — Dependency Inversion. The use cases (inner) depend on THIS interface,
 * owned by the domain. The data layer (outer) implements it. The arrow now points
 * inward, as the Dependency Rule requires.
 */
interface MovieRepository {
    suspend fun getMovies(): MoviesResult
    suspend fun toggleFavorite(movieId: Int): Boolean
}
