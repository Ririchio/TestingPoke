package ru.fefu.pokedex.ui.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.fefu.pokedex.data.model.PokemonListItem

class PokemonListUiStateTest {

    private val bulbasaur = PokemonListItem(
        name = "bulbasaur",
        url = "https://pokeapi.co/api/v2/pokemon/1/"
    )
    private val pikachu = PokemonListItem(
        name = "pikachu",
        url = "https://pokeapi.co/api/v2/pokemon/25/"
    )

    @Test
    fun blank_query_returns_all() {
        val state = PokemonListUiState(
            pokemonList = listOf(bulbasaur, pikachu),
            searchQuery = ""
        )
        assertEquals(listOf(bulbasaur, pikachu), state.filteredPokemon)
    }

    @Test
    fun query_filters_by_name_ignore_case() {
        val state = PokemonListUiState(
            pokemonList = listOf(bulbasaur, pikachu),
            searchQuery = "PIKA"
        )
        assertEquals(listOf(pikachu), state.filteredPokemon)
    }

    @Test
    fun empty_state_true_when_filtered_empty_without_error() {
        val state = PokemonListUiState(
            isLoading = false,
            pokemonList = listOf(bulbasaur),
            error = null,
            searchQuery = "zzz"
        )
        assertTrue(state.isEmpty)
    }
}
