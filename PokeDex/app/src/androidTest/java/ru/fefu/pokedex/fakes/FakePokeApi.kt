package ru.fefu.pokedex.fakes

import java.util.concurrent.ConcurrentHashMap
import ru.fefu.pokedex.data.api.PokeApi
import ru.fefu.pokedex.data.model.PokemonDetail
import ru.fefu.pokedex.data.model.PokemonListResponse

class FakePokeApi : PokeApi {

    @Volatile
    var listFailuresRemaining: Int = 0

    @Volatile
    var detailFailuresRemaining: Int = 0

    @Volatile
    var listCalls: Int = 0

    @Volatile
    var detailCalls: Int = 0

    @Volatile
    var listResult: PokemonListResponse = PokemonListResponse(
        count = 0,
        next = null,
        previous = null,
        results = emptyList()
    )

    private val detailMap = ConcurrentHashMap<String, PokemonDetail>()

    fun putDetail(id: String, detail: PokemonDetail) {
        detailMap[id] = detail
    }

    fun reset() {
        listFailuresRemaining = 0
        detailFailuresRemaining = 0
        listCalls = 0
        detailCalls = 0
        listResult = PokemonListResponse(count = 0, next = null, previous = null, results = emptyList())
        detailMap.clear()
    }

    override suspend fun getPokemonList(limit: Int, offset: Int): PokemonListResponse {
        listCalls++
        if (listFailuresRemaining > 0) {
            listFailuresRemaining--
            throw IllegalStateException("List failed")
        }
        return listResult
    }

    override suspend fun getPokemonDetail(id: String): PokemonDetail {
        detailCalls++
        if (detailFailuresRemaining > 0) {
            detailFailuresRemaining--
            throw IllegalStateException("Detail failed")
        }
        return detailMap[id] ?: error("No detail for id=$id")
    }
}
