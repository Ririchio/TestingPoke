package ru.fefu.pokedex.ui.viewmodel

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import ru.fefu.pokedex.MainDispatcherRule
import ru.fefu.pokedex.data.model.PokemonListResponse
import ru.fefu.pokedex.data.repository.PokemonRepository
import ru.fefu.pokedex.fakes.FakeFavoritePokemonDao
import ru.fefu.pokedex.fakes.FakePokeApi
import ru.fefu.pokedex.fakes.TestPokemonFactory

@OptIn(ExperimentalCoroutinesApi::class)
class PokemonListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun initial_refresh_success_loads_list() = runTest {
        val api = FakePokeApi().apply {
            queuedListResults.addLast(
                Result.success(
                    PokemonListResponse(
                        count = 1,
                        next = null,
                        previous = null,
                        results = listOf(TestPokemonFactory.bulbasaurItem)
                    )
                )
            )
        }

        val repository = PokemonRepository(api, FakeFavoritePokemonDao())
        val viewModel = PokemonListViewModel(repository)

        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.pokemonList.size)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun initial_refresh_error_sets_error_state() = runTest {
        val api = FakePokeApi().apply {
            queuedListResults.addLast(Result.failure(IllegalStateException("Network error")))
        }

        val repository = PokemonRepository(api, FakeFavoritePokemonDao())
        val viewModel = PokemonListViewModel(repository)

        advanceUntilIdle()

        assertEquals("Network error", viewModel.uiState.value.error)
        assertTrue(viewModel.uiState.value.pokemonList.isEmpty())
    }

    @Test
    fun toggle_favorite_twice_returns_to_empty() = runTest {
        val api = FakePokeApi().apply {
            queuedListResults.addLast(
                Result.success(
                    PokemonListResponse(
                        count = 1,
                        next = null,
                        previous = null,
                        results = listOf(TestPokemonFactory.bulbasaurItem)
                    )
                )
            )
        }

        val repository = PokemonRepository(api, FakeFavoritePokemonDao())
        val viewModel = PokemonListViewModel(repository)

        advanceUntilIdle()

        viewModel.toggleFavorite(TestPokemonFactory.bulbasaurItem)
        advanceUntilIdle()
        assertEquals(setOf(1), viewModel.uiState.value.favoriteIds)

        viewModel.toggleFavorite(TestPokemonFactory.bulbasaurItem)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.favoriteIds.isEmpty())
    }
}
