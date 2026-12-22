package com.matijasokol.repo.detail.ui

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.hasAnySibling
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.test.core.app.ApplicationProvider
import arrow.core.left
import arrow.core.right
import com.matijasokol.core.error.NetworkError
import com.matijasokol.coreui.components.LocalSharedTransitionScope
import com.matijasokol.coreui.dispatchers.LocalAppDispatchers
import com.matijasokol.coreui.text.asString
import com.matijasokol.coreui.theme.GitHubAppTheme
import com.matijasokol.repo.datasourcetest.network.serializeRepoResponseData
import com.matijasokol.repo.detail.RepoDetail
import com.matijasokol.repo.detail.RepoDetailState
import com.matijasokol.repo.detail.RepoDetailsUiMapper
import com.matijasokol.repo.detail.test.TAG_REPO_DETAIL_PROGRESS
import com.matijasokol.test.coroutines.asAppDispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Rule
import org.junit.Test

class RepoDetailTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val repoData = serializeRepoResponseData(
        jsonData = requireNotNull(this::class.java.getResource("/repo_list_valid.json")).readText(),
    )
    private val repoFullName = "JetBrains/kotlin"
    private val resources = ApplicationProvider.getApplicationContext<android.content.Context>().resources
    private val uiMapper = RepoDetailsUiMapper()
    private val appDispatchers = UnconfinedTestDispatcher().asAppDispatchers()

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
    fun repoDetailShownCorrectly() {
        val repo = repoData.random()
        val state = uiMapper.toUiState(
            isLoading = false,
            repoOrError = repo.right(),
            repoFullName = repoFullName,
            authorImageUrl = "",
        ) as RepoDetailState.Success

        composeTestRule.setContent {
            FakeRootComposable {
                RepoDetail(
                    state = state,
                    onEvent = {},
                )
            }
        }

        composeTestRule
            .onNodeWithText(state.repositoryLinkTitle.asString(resources), useUnmergedTree = true)
            .assertExists()

        // Values can repeat across cards (watchers and stars are always equal), so each value is
        // matched next to its own label instead of on its own.
        state.repoUi.info.forEach { infoText ->
            val [label, value] = infoText.asString(resources).split(":", limit = 2)
            composeTestRule
                .onNode(hasText(label) and hasAnySibling(hasText(value.trim())), useUnmergedTree = true)
                .assertExists()
        }
    }

    @Test
    fun repoDetailErrorShowsErrorMessage() {
        val state = uiMapper.toUiState(
            isLoading = false,
            repoOrError = NetworkError.UnknownNetworkError.left(),
            repoFullName = repoFullName,
            authorImageUrl = "",
        ) as RepoDetailState.Error

        composeTestRule.setContent {
            FakeRootComposable {
                RepoDetail(
                    state = state,
                    onEvent = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(TAG_REPO_DETAIL_PROGRESS).assertDoesNotExist()
        composeTestRule.onNodeWithText(state.errorTitle.asString(resources), useUnmergedTree = true).assertExists()
        composeTestRule
            .onNodeWithText(state.loadErrorMessage.asString(resources), useUnmergedTree = true)
            .assertExists()
    }

    @Test
    fun repoDetailLoadingShowsProgress() {
        val state = uiMapper.loadingState(repoFullName = repoFullName, authorImageUrl = "")

        composeTestRule.setContent {
            FakeRootComposable {
                RepoDetail(
                    state = state,
                    onEvent = {},
                )
            }
        }

        composeTestRule.onNodeWithTag(TAG_REPO_DETAIL_PROGRESS).assertExists()
    }
}
