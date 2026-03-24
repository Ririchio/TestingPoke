package ru.fefu.pokedex.fakes

import ru.fefu.pokedex.data.model.OfficialArtwork
import ru.fefu.pokedex.data.model.OtherSprites
import ru.fefu.pokedex.data.model.PokemonDetail
import ru.fefu.pokedex.data.model.PokemonListItem
import ru.fefu.pokedex.data.model.PokemonType
import ru.fefu.pokedex.data.model.Sprites
import ru.fefu.pokedex.data.model.Stat
import ru.fefu.pokedex.data.model.StatInfo
import ru.fefu.pokedex.data.model.TypeInfo

object TestPokemonFactory {

    val bulbasaurItem = PokemonListItem(
        name = "bulbasaur",
        url = "https://pokeapi.co/api/v2/pokemon/1/"
    )

    fun bulbasaurDetail(): PokemonDetail {
        return PokemonDetail(
            id = 1,
            name = "bulbasaur",
            height = 7,
            weight = 69,
            stats = listOf(
                Stat(
                    baseStat = 45,
                    effort = 0,
                    stat = StatInfo(name = "hp", url = "")
                )
            ),
            types = listOf(
                PokemonType(
                    slot = 1,
                    type = TypeInfo(name = "grass", url = "")
                )
            ),
            sprites = Sprites(
                frontDefault = null,
                other = OtherSprites(
                    officialArtwork = OfficialArtwork(
                        frontDefault = "https://img/1.png",
                        frontShiny = null
                    )
                )
            )
        )
    }
}
