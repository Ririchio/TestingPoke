package ru.fefu.pokedex.ui.viewmodel

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import ru.fefu.pokedex.MainDispatcherRule
import ru.fefu.pokedex.data.repository.PokemonRepository
import ru.fefu.pokedex.fakes.FakeFavoritePokemonDao
import ru.fefu.pokedex.fakes.FakePokeApi
import ru.fefu.pokedex.fakes.TestPokemonFactory

@OptIn(ExperimentalCoroutinesApi::class)
class PokemonDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun load_success_sets_pokemon() = runTest {
        val api = FakePokeApi().apply {
            queuedDetailResults.addLast(Result.success(TestPokemonFactory.bulbasaurDetail()))
        }

        val repository = PokemonRepository(api, FakeFavoritePokemonDao())
        val viewModel = PokemonDetailViewModel(repository)

        viewModel.load("1")
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.pokemon)
        assertEquals(1, viewModel.uiState.value.pokemon?.id)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun load_error_sets_error_state() = runTest {
        val api = FakePokeApi().apply {
            queuedDetailResults.addLast(Result.failure(IllegalStateException("Detail failed")))
        }

        val repository = PokemonRepository(api, FakeFavoritePokemonDao())
        val viewModel = PokemonDetailViewModel(repository)

        viewModel.load("1")
        advanceUntilIdle()

        assertEquals("Detail failed", viewModel.uiState.value.error)
        assertNull(viewModel.uiState.value.pokemon)
    }

    @Test
    fun toggleFavorite_updates_favorite_flag_via_flow() = runTest {
        val api = FakePokeApi().apply {
            queuedDetailResults.addLast(Result.success(TestPokemonFactory.bulbasaurDetail()))
        }

        val dao = FakeFavoritePokemonDao()
        val repository = PokemonRepository(api, dao)
        val viewModel = PokemonDetailViewModel(repository)

        viewModel.load("1")
        advanceUntilIdle()

        viewModel.toggleFavorite()
        advanceUntilIdle()

        assertEquals(true, viewModel.uiState.value.isFavorite)
    }
}
