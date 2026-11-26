package uz.ttpu.movieshelf

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.domain.model.MoviesResult
import uz.ttpu.movieshelf.domain.repository.MovieRepository
import uz.ttpu.movieshelf.domain.usecase.GetMoviesUseCase

// A stub fed in place of the real repository (Dependency Inversion makes this possible).
class FakeMovieRepository(private val result: MoviesResult) : MovieRepository {
    override suspend fun getMovies() = result
    override suspend fun toggleFavorite(movieId: Int) = true
}

class GetMoviesUseCaseTest {

    @Test
    fun movies_are_sorted_by_rating_desc_then_title() = runBlocking<Unit> {
        val input = MoviesResult(
            listOf(
                Movie(1, "B", 2020, 8.0),
                Movie(2, "A", 2021, 8.0),
                Movie(3, "C", 2019, 9.1),
            ),
            isFromCache = false,
        )
        val result = GetMoviesUseCase(FakeMovieRepository(input))()
        assertEquals(listOf("C", "A", "B"), result.movies.map { it.title })
    }

    @Test
    fun is_from_cache_flag_is_passed_through() = runBlocking<Unit> {
        val input = MoviesResult(listOf(Movie(1, "X", 2020, 5.0)), isFromCache = true)
        val result = GetMoviesUseCase(FakeMovieRepository(input))()
        assertTrue(result.isFromCache)
    }
}
