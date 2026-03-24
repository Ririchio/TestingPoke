package ru.fefu.pokedex.data.repository

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import ru.fefu.pokedex.MainDispatcherRule
import ru.fefu.pokedex.fakes.FakeFavoritePokemonDao
import ru.fefu.pokedex.fakes.FakePokeApi

@OptIn(ExperimentalCoroutinesApi::class)
class PokemonRepositoryFlowTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun favoriteIds_emits_full_sequence_empty_add_remove() = runTest {
        val repository = PokemonRepository(
            api = FakePokeApi(),
            favoriteDao = FakeFavoritePokemonDao()
        )

        val emissions = mutableListOf<Set<Int>>()

        val job = launch {
            repository.observeFavoriteIds().collect { emissions.add(it) }
        }

        advanceUntilIdle()
        repository.addFavorite(1, "bulbasaur", "url")
        advanceUntilIdle()
        repository.removeFavorite(1)
        advanceUntilIdle()

        job.cancel()

        assertEquals(
            listOf(emptySet<Int>(), setOf(1), emptySet<Int>()),
            emissions
        )
    }

    @Test
    fun favoriteIds_does_not_emit_duplicate_when_same_id_reinserted() = runTest {
        val repository = PokemonRepository(
            api = FakePokeApi(),
            favoriteDao = FakeFavoritePokemonDao()
        )

        val emissions = mutableListOf<Set<Int>>()

        val job = launch {
            repository.observeFavoriteIds().collect { emissions.add(it) }
        }

        advanceUntilIdle()
        repository.addFavorite(1, "bulbasaur", "url_1")
        advanceUntilIdle()
        repository.addFavorite(1, "bulbasaur", "url_2")
        advanceUntilIdle()

        job.cancel()

        assertEquals(
            listOf(emptySet<Int>(), setOf(1)),
            emissions
        )
    }
}
