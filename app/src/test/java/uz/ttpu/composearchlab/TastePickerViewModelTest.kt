package uz.ttpu.composearchlab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.ttpu.composearchlab.ui.taste.TastePickerState
import uz.ttpu.composearchlab.ui.taste.TastePickerViewModel

class TastePickerViewModelTest {

    // Given test — starts empty, nothing liked, cannot continue.
    @Test
    fun initialState_isEmpty_andCannotContinue() {
        val vm = TastePickerViewModel()
        val state = vm.state.value
        assertEquals(0, state.likedCount)
        assertFalse(state.canContinue)
        assertEquals(TastePickerState.ALL, state.selectedGenre)
    }

    // Task 15 — liking an artist raises the counter by one.
    @Test
    fun likingAnArtist_incrementsCount() {
        val vm = TastePickerViewModel()
        vm.onToggleLike(1)
        assertEquals(1, vm.state.value.likedCount)
        assertTrue(1 in vm.state.value.likedIds)
    }

    // Task 15 — toggling the same artist twice removes the like.
    @Test
    fun togglingTwice_removesLike() {
        val vm = TastePickerViewModel()
        vm.onToggleLike(1)
        vm.onToggleLike(1)
        assertEquals(0, vm.state.value.likedCount)
        assertFalse(1 in vm.state.value.likedIds)
    }

    // Task 15 — selecting a genre filters the visible list; three likes enables Continue.
    @Test
    fun selectingGenre_filtersVisibleArtists() {
        val vm = TastePickerViewModel()
        vm.onSelectGenre("Rap")
        val visible = vm.state.value.visibleArtists
        assertTrue(visible.all { it.genre == "Rap" })
        assertTrue(visible.isNotEmpty())
    }

    @Test
    fun threeLikes_enablesContinue() {
        val vm = TastePickerViewModel()
        vm.onToggleLike(1)
        vm.onToggleLike(2)
        vm.onToggleLike(3)
        assertTrue(vm.state.value.canContinue)
    }
}
