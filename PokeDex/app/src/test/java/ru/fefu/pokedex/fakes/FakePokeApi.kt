package ru.fefu.pokedex.fakes

import ru.fefu.pokedex.data.api.PokeApi
import ru.fefu.pokedex.data.model.PokemonDetail
import ru.fefu.pokedex.data.model.PokemonListResponse

class FakePokeApi : PokeApi {

    val queuedListResults = ArrayDeque<Result<PokemonListResponse>>()
    val queuedDetailResults = ArrayDeque<Result<PokemonDetail>>()

    var listCalls: Int = 0
        private set

    var detailCalls: Int = 0
        private set

    var lastDetailId: String? = null
        private set

    override suspend fun getPokemonList(limit: Int, offset: Int): PokemonListResponse {
        listCalls++
        val result = if (queuedListResults.isNotEmpty()) {
            queuedListResults.removeFirst()
        } else {
            Result.success(PokemonListResponse(count = 0, next = null, previous = null, results = emptyList()))
        }
        return result.getOrThrow()
    }

    override suspend fun getPokemonDetail(id: String): PokemonDetail {
        detailCalls++
        lastDetailId = id
        val result = if (queuedDetailResults.isNotEmpty()) {
            queuedDetailResults.removeFirst()
        } else {
            Result.failure(IllegalStateException("No queued detail result"))
        }
        return result.getOrThrow()
    }
}
