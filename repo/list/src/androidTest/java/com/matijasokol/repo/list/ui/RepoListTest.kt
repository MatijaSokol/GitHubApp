package com.matijasokol.repo.list.ui

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.test.core.app.ApplicationProvider
import com.matijasokol.coreui.components.LocalSharedTransitionScope
import com.matijasokol.coreui.dispatchers.LocalAppDispatchers
import com.matijasokol.coreui.text.asString
import com.matijasokol.coreui.theme.GitHubAppTheme
import com.matijasokol.repo.datasourcetest.network.serializeRepoResponseData
import com.matijasokol.repo.domain.Paginator
import com.matijasokol.repo.domain.RepoSortType
import com.matijasokol.repo.list.RepoList
import com.matijasokol.repo.list.RepoListEvent
import com.matijasokol.repo.list.RepoListUiMapper
import com.matijasokol.repo.list.test.TAG_LOADING_INDICATOR
import com.matijasokol.repo.list.test.TAG_REPO_LIST_ITEM
import com.matijasokol.test.coroutines.asAppDispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RepoListTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val query = "kotlin"
    private val resources = ApplicationProvider.getApplicationContext<android.content.Context>().resources
    private val uiMapper = RepoListUiMapper()
    private val appDispatchers = UnconfinedTestDispatcher().asAppDispatchers()
    private val testText = uiMapper.initialState(query).text

    // Workaround to provide required parameters due to shared transition animation
    // Without this, test will fail. See SharedElement.kt for more details.
    // Static palettes keep results independent of the device wallpaper.
    // Test dispatchers replace the app's, which AppContent provides in production.
    @SuppressLint("UnusedContentLambdaTargetStateParameter")
    @Composable
    private fun FakeRootComposable(content: @Composable () -> Unit) {
        GitHubAppTheme(dynamicColor = false) {
            AnimatedContent(Unit) {
                SharedTransitionLayout {
                    CompositionLocalProvider(
                        LocalSharedTransitionScope provides this,
                        LocalNavAnimatedContentScope provides this@AnimatedContent,
                        LocalAppDispatchers provides appDispatchers,
                    ) {
                        content()
                    }
                }
            }
        }
    }

    @Test
    fun repoListSuccessShowData() {
        val errorText = testText.loadErrorMessage.asString(resources)
        val emptyResultTitle = testText.emptyResultTitle.asString(resources)
        val emptyResultMessage = testText.emptyResultMessage.asString(resources)

        val state = uiMapper.toUiState(
            loadState = Paginator.LoadState.Loaded,
            items = serializeRepoResponseData(
                jsonData = requireNotNull(this::class.java.getResource("/repo_list_valid.json")).readText(),
            ),
            query = query,
            repoSortType = RepoSortType.Unknown(),
        )

        composeTestRule.setContent {
            FakeRootComposable {
                RepoList(
                    state = state,
                    onEvent = {},
                )
            }
        }

        composeTestRule.onNodeWithText(errorText).assertDoesNotExist()
        composeTestRule.onNodeWithText(emptyResultTitle).assertDoesNotExist()
        composeTestRule.onNodeWithText(emptyResultMessage).assertDoesNotExist()
        composeTestRule
            .onNodeWithText(query, useUnmergedTree = true)
            .assertExists()

        composeTestRule.onAllNodesWithTag(TAG_REPO_LIST_ITEM).fetchSemanticsNodes().isNotEmpty()
            .let(::assert)

        composeTestRule
            .onNodeWithText("${state.items.first().authorName}/${state.items.first().name}")
            .assertExists()
    }

    @Test
    fun repoListEmptyShowsEmptyMessage() {
        val errorText = testText.loadErrorMessage.asString(resources)
        val emptyResultTitle = testText.emptyResultTitle.asString(resources)
        val emptyResultMessage = testText.emptyResultMessage.asString(resources)

        val state = uiMapper.toUiState(
            loadState = Paginator.LoadState.Loaded,
            items = serializeRepoResponseData(
                jsonData = requireNotNull(this::class.java.getResource("/repo_list_empty.json")).readText(),
            ),
            query = query,
            repoSortType = RepoSortType.Unknown(),
        )

        composeTestRule.setContent {
            FakeRootComposable {
                RepoList(
                    state = state,
                    onEvent = {},
                )
            }
        }

        composeTestRule
            .onNodeWithText(query, useUnmergedTree = true)
            .assertExists()

        composeTestRule.onAllNodesWithTag(TAG_REPO_LIST_ITEM).fetchSemanticsNodes().isEmpty()
            .let(::assert)

        composeTestRule.onNodeWithText(errorText).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TAG_LOADING_INDICATOR).assertDoesNotExist()
        composeTestRule
            .onNodeWithText(emptyResultTitle)
            .assertExists()
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.LiveRegion,
                    LiveRegionMode.Polite,
                ),
            )
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        composeTestRule.onNodeWithText(emptyResultMessage).assertExists()
    }

    @Test
    fun repoListLoadingShowProgress() {
        val emptyResultTitle = testText.emptyResultTitle.asString(resources)
        val emptyResultMessage = testText.emptyResultMessage.asString(resources)

        composeTestRule.setContent {
            FakeRootComposable {
                RepoList(
                    state = uiMapper.initialState(query),
                    onEvent = {},
                )
            }
        }

        composeTestRule
            .onNodeWithTag(TAG_LOADING_INDICATOR)
            .assertExists()
        composeTestRule.onNodeWithText(emptyResultTitle).assertDoesNotExist()
        composeTestRule.onNodeWithText(emptyResultMessage).assertDoesNotExist()
    }

    @Test
    fun repoListSearchSendsQueryChanges() {
        val newQuery = "android"
        val clearDescription = testText.clearSearchButtonContentDescription.asString(resources)
        val events = mutableListOf<RepoListEvent>()

        composeTestRule.setContent {
            FakeRootComposable {
                RepoList(
                    state = uiMapper.initialState(query),
                    onEvent = events::add,
                )
            }
        }

        composeTestRule.onNode(hasSetTextAction()).performTextReplacement(newQuery)
        composeTestRule.runOnIdle {
            assertEquals(RepoListEvent.OnQueryChanged(newQuery), events.last())
        }

        composeTestRule.onNodeWithContentDescription(clearDescription).performClick()
        composeTestRule.runOnIdle {
            assertEquals(RepoListEvent.OnQueryChanged(""), events.last())
        }
    }
}
