package uz.ttpu.composearchlab.ui.taste

/** An artist the user can like. */
data class Artist(val id: Int, val name: String, val genre: String)

/** Task 10 — the given seed data. */
val seedArtists: List<Artist> = listOf(
    Artist(1, "Yulduz Usmonova", "Pop"),
    Artist(2, "Sardor Rahimxon", "Pop"),
    Artist(3, "Ozodbek Nazarbekov", "Classic"),
    Artist(4, "Shahzoda", "Pop"),
    Artist(5, "Konsta", "Rap"),
    Artist(6, "Dilnoza Kubayeva", "Classic"),
    Artist(7, "UZmir", "Rap"),
    Artist(8, "Jaloliddin Ahmadaliyev", "Classic"),
    Artist(9, "Rayhon", "Pop"),
)

const val REQUIRED_LIKES = 3

/**
 * Task 10 — one source of truth. The visible list, the counter and whether
 * "Continue" is enabled are DERIVED, never stored, so they can't drift.
 */
data class TastePickerState(
    val allArtists: List<Artist> = seedArtists,
    val likedIds: Set<Int> = emptySet(),
    val selectedGenre: String = ALL
) {
    val genres: List<String> = listOf(ALL) + allArtists.map { it.genre }.distinct()

    val visibleArtists: List<Artist> =
        if (selectedGenre == ALL) allArtists
        else allArtists.filter { it.genre == selectedGenre }

    val likedCount: Int = likedIds.size

    val canContinue: Boolean = likedCount >= REQUIRED_LIKES

    companion object {
        const val ALL = "All"
    }
}
