package uz.ttpu.movieshelf.data.remote

// A DTO mirrors the server's JSON; it never leaves the data layer.
data class MovieDto(
    val id: Int,
    val title: String,
    val releaseYear: Int,
    val score: Double,
)

interface MovieRemoteDataSource {
    suspend fun fetchMovies(): List<MovieDto>
}
