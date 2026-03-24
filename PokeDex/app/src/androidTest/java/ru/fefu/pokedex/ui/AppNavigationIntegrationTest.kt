package ru.fefu.pokedex.ui


import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.rule.ActivityTestRule
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import javax.inject.Inject
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import ru.fefu.pokedex.MainActivity
import ru.fefu.pokedex.data.local.PokedexDatabase
import ru.fefu.pokedex.data.model.OfficialArtwork
import ru.fefu.pokedex.data.model.OtherSprites
import ru.fefu.pokedex.data.model.PokemonDetail
import ru.fefu.pokedex.data.model.PokemonListItem
import ru.fefu.pokedex.data.model.PokemonListResponse
import ru.fefu.pokedex.data.model.PokemonType
import ru.fefu.pokedex.data.model.Sprites
import ru.fefu.pokedex.data.model.Stat
import ru.fefu.pokedex.data.model.StatInfo
import ru.fefu.pokedex.data.model.TypeInfo
import ru.fefu.pokedex.fakes.FakePokeApiHolder

@HiltAndroidTest
class AppNavigationIntegrationTest {

    private val hiltRule = HiltAndroidRule(this)

    @Suppress("DEPRECATED")
    private val activityRule = ActivityTestRule(MainActivity::class.java, true, false)

    @Suppress("DEPRECATED")
    private val composeRule: AndroidComposeTestRule<ActivityTestRule<MainActivity>, MainActivity> =
        AndroidComposeTestRule(activityRule) { it.activity }

    @Inject
    lateinit var db: PokedexDatabase

    private val setupRule = object : TestWatcher() {
        override fun starting(description: Description) {
            hiltRule.inject()

            db.clearAllTables()

            FakePokeApiHolder.api.reset()
            FakePokeApiHolder.api.listResult = PokemonListResponse(
                count = 1,
                next = null,
                previous = null,
                results = listOf(
                    PokemonListItem(
                        name = "bulbasaur",
                        url = "https://pokeapi.co/api/v2/pokemon/1/"
                    )
                )
            )
            FakePokeApiHolder.api.putDetail("1", bulbasaurDetail())

            activityRule.launchActivity(null)
        }

        override fun finished(description: Description) {
            activityRule.finishActivity()
        }
    }

    @get:Rule
    val rules: RuleChain = RuleChain
        .outerRule(hiltRule)
        .around(composeRule)
        .around(setupRule)

    @Test
    fun list_click_opens_detail_for_correct_id() {
        composeRule.waitUntil(
            conditionDescription = "List item 'Bulbasaur' appears",
            timeoutMillis = 10_000
        ) {
            composeRule.onAllNodesWithText("Bulbasaur").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Bulbasaur").performClick()

        composeRule.waitUntil(
            conditionDescription = "Detail header '#001' appears",
            timeoutMillis = 10_000
        ) {
            composeRule.onAllNodesWithText("#001").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("#001").assertExists()
        composeRule.onNodeWithText("Height: 0.7 m").assertExists()
        composeRule.onNodeWithText("Weight: 6.9 kg").assertExists()
    }

    private fun bulbasaurDetail(): PokemonDetail {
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
