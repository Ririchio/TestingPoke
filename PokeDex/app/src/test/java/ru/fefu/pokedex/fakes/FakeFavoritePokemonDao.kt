package ru.fefu.pokedex.fakes

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import ru.fefu.pokedex.data.local.FavoritePokemonDao
import ru.fefu.pokedex.data.local.FavoritePokemonEntity

class FakeFavoritePokemonDao : FavoritePokemonDao {

    private val itemsFlow = MutableStateFlow<List<FavoritePokemonEntity>>(emptyList())

    override suspend fun insert(entity: FavoritePokemonEntity) {
        val withoutSame = itemsFlow.value.filterNot { it.pokemonId == entity.pokemonId }
        val updated = (withoutSame + entity).sortedByDescending { it.addedAt }
        itemsFlow.value = updated
    }

    override suspend fun deleteById(id: Int) {
        itemsFlow.value = itemsFlow.value.filterNot { it.pokemonId == id }
    }

    override fun observeFavoriteIds(): Flow<List<Int>> {
        return itemsFlow.map { list -> list.map { it.pokemonId } }
    }

    override fun observeFavorites(): Flow<List<FavoritePokemonEntity>> {
        return itemsFlow
    }
}
