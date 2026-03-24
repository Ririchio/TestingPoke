package ru.fefu.pokedex.ui

import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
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
import ru.fefu.pokedex.data.model.PokemonListResponse
import ru.fefu.pokedex.fakes.FakePokeApiHolder
import ru.fefu.pokedex.fakes.TestPokemonFactory

@HiltAndroidTest
class FavoritesFlowIntegrationTest {

    private val hiltRule = HiltAndroidRule(this)

    @Suppress("DEPRECATED")
    private val activityRule = ActivityTestRule(MainActivity::class.java, true, false)

    @Suppress("DEPRECATED")
    val composeRule: AndroidComposeTestRule<ActivityTestRule<MainActivity>, MainActivity> =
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
                results = listOf(TestPokemonFactory.bulbasaurItem)
            )

            activityRule.launchActivity(null)
        }

        override fun finished(description: Description) {
            activityRule.finishActivity()
        }
    }

    @get:Rule
    val chain: RuleChain =
        RuleChain.outerRule(hiltRule)
            .around(composeRule)
            .around(setupRule)

    @Test
    fun add_favorite_then_open_favorites_screen_shows_item() {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Bulbasaur").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onAllNodesWithContentDescription("Toggle favorite")
            .onFirst()
            .performClick()

        composeRule.onNodeWithContentDescription("Favorites").performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Bulbasaur").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Bulbasaur").assertExists()
    }
}
