package uz.ttpu.movieshelf.data.local

import android.content.Context
import uz.ttpu.movieshelf.data.remote.MovieDto

/**
 * Task 11 — a persistent local source. Only the DATA layer changed to add it;
 * domain and presentation were not touched (the interface is the contract).
 */
class SharedPrefsMovieLocalDataSource(context: Context) : MovieLocalDataSource {

    private val prefs = context.getSharedPreferences("movieshelf", Context.MODE_PRIVATE)
    private var cached: List<MovieDto>? = null

    override suspend fun getCachedMovies(): List<MovieDto>? = cached
    override suspend fun saveMovies(movies: List<MovieDto>) { cached = movies }

    override suspend fun getFavoriteIds(): Set<Int> =
        prefs.getStringSet("favorites", emptySet())!!.map { it.toInt() }.toSet()

    override suspend fun setFavorite(id: Int, favorite: Boolean) {
        // The set from getStringSet must not be modified — copy it first.
        val current = prefs.getStringSet("favorites", emptySet())!!.toMutableSet()
        if (favorite) current.add(id.toString()) else current.remove(id.toString())
        prefs.edit().putStringSet("favorites", current).apply()
    }
}
