package uz.ttpu.movieshelf.data.repository

import uz.ttpu.movieshelf.data.local.MovieLocalDataSource
import uz.ttpu.movieshelf.data.mapper.toDomain
import uz.ttpu.movieshelf.data.remote.MovieRemoteDataSource
import uz.ttpu.movieshelf.domain.model.MoviesResult
import uz.ttpu.movieshelf.domain.repository.MovieRepository
import java.io.IOException

/**
 * Conflict rule: fresh remote data wins; if the network fails, the cache is the fallback.
 * Implements the domain-owned MovieRepository interface (Task 6).
 */
class MovieRepositoryImpl(
    private val remote: MovieRemoteDataSource,
    private val local: MovieLocalDataSource,
) : MovieRepository {

    override suspend fun getMovies(): MoviesResult {
        val favorites = local.getFavoriteIds()   // local is the source of truth for favorites
        return try {
            val dtos = remote.fetchMovies()
            local.saveMovies(dtos)                // fresh data wins → cache it
            MoviesResult(dtos.map { it.toDomain(it.id in favorites) }, isFromCache = false)
        } catch (e: IOException) {                // catch ONLY IOException (never CancellationException)
            val cached = local.getCachedMovies() ?: throw e
            MoviesResult(cached.map { it.toDomain(it.id in favorites) }, isFromCache = true)
        }
    }

    override suspend fun toggleFavorite(movieId: Int): Boolean {
        val nowFavorite = movieId !in local.getFavoriteIds()
        local.setFavorite(movieId, nowFavorite)
        return nowFavorite
    }
}
