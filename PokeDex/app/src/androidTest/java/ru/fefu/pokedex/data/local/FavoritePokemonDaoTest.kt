package ru.fefu.pokedex.data.local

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

@RunWith(AndroidJUnit4::class)
class FavoritePokemonDaoTest {

    private lateinit var db: PokedexDatabase
    private lateinit var dao: FavoritePokemonDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(
            context,
            PokedexDatabase::class.java
        ).allowMainThreadQueries().build()

        dao = db.favoritePokemonDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun insert_two_items_returns_sorted_by_addedAt_desc() = runBlocking {
        val oldItem = FavoritePokemonEntity(
            pokemonId = 1,
            name = "bulbasaur",
            imageUrl = "url1",
            addedAt = 100
        )
        val newItem = FavoritePokemonEntity(
            pokemonId = 25,
            name = "pikachu",
            imageUrl = "url25",
            addedAt = 200
        )

        dao.insert(oldItem)
        dao.insert(newItem)

        val result = dao.observeFavorites().first()

        assertEquals(listOf(newItem, oldItem), result)
    }
}
