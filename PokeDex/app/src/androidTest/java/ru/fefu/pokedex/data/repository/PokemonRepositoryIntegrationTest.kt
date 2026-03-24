package ru.fefu.pokedex.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ru.fefu.pokedex.data.local.PokedexDatabase
import ru.fefu.pokedex.fakes.FakePokeApi
import ru.fefu.pokedex.fakes.TestPokemonFactory

@RunWith(AndroidJUnit4::class)
class PokemonRepositoryIntegrationTest {

    private lateinit var db: PokedexDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(
            context,
            PokedexDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun addFavorite_then_observeFavorites_reads_saved_from_room() = runBlocking {
        val api = FakePokeApi().apply {
            listResult = ru.fefu.pokedex.data.model.PokemonListResponse(
                count = 1,
                next = null,
                previous = null,
                results = listOf(TestPokemonFactory.bulbasaurItem)
            )
            putDetail("1", TestPokemonFactory.bulbasaurDetail())
        }

        val repository = PokemonRepository(
            api = api,
            favoriteDao = db.favoritePokemonDao()
        )

        repository.addFavorite(1, "bulbasaur", "url")

        val favorites = repository.observeFavorites().first()
        assertEquals(1, favorites.size)
        assertEquals(1, favorites.first().pokemonId)
    }
}
