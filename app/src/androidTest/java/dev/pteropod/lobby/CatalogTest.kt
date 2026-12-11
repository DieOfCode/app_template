package dev.pteropod.lobby

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.AnnotatedString
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.pteropod.verification.captureScreen
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CatalogTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val catalog = "Каталог"
    private val search = "Поиск"
    private val reset = "Сбросить"
    private val forestMap = "Карта леса"
    private val seaMap = "Карта моря"
    private val compass = "Компас"
    private val cardTitles = listOf(forestMap, seaMap, compass)
    private val emptyResult = "Ничего не найдено"
    private val verticalList = hasScrollAction() and
        SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)

    @Test
    fun lobbyOpensCatalogWithSearchAndThreeCards() {
        openCatalog()

        composeRule.onNodeWithText(search, useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNode(hasSetTextAction()).assertIsDisplayed()
        composeRule.onNode(verticalList, useUnmergedTree = true).assertIsDisplayed()
        assertResetAbsent()
        composeRule.onNodeWithText(emptyResult).assertDoesNotExist()
        card(forestMap).assertIsDisplayed()
        composeRule.waitForIdle()
        captureScreen("606bf47abbb64a1a9e36bb436efbede9")

        for (title in cardTitles) {
            assertCardDisplayed(title)
            assertExplanationBelowTitle(title)
        }
    }

    @Test
    fun resetRestoresCardsAfterMatchingAndNonMatchingSearches() {
        openCatalog()
        val field = composeRule.onNode(hasSetTextAction())
        field.performTextInput("рТа")

        assertCardDisplayed(forestMap)
        assertCardDisplayed(seaMap)
        assertCardAbsent(compass)
        composeRule.onNodeWithText(emptyResult).assertDoesNotExist()

        field.performTextReplacement("лЕсА")

        assertCardDisplayed(forestMap)
        assertCardAbsent(seaMap)
        assertCardAbsent(compass)
        composeRule.onNodeWithText(emptyResult).assertDoesNotExist()

        clickResetBelowSearch()
        assertSearchReset()

        field.performTextReplacement("яЯяЯя")

        composeRule.onNodeWithText(emptyResult).assertIsDisplayed()
        for (title in cardTitles) {
            assertCardAbsent(title)
        }

        clickResetBelowSearch()
        assertSearchReset()
    }

    private fun clickResetBelowSearch() {
        val field = composeRule.onNode(hasSetTextAction())
        val resetButton = composeRule.onNode(hasText(reset) and hasClickAction())
            .assertIsDisplayed()
        assertTrue(
            "Expected '$reset' below the search field",
            resetButton.fetchSemanticsNode().boundsInRoot.top >=
                field.fetchSemanticsNode().boundsInRoot.bottom,
        )
        resetButton.performClick()
    }

    private fun assertSearchReset() {
        composeRule.onNode(hasSetTextAction()).assert(
            SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("")),
        )
        assertResetAbsent()
        composeRule.onNodeWithText(emptyResult).assertDoesNotExist()
        for (title in cardTitles) {
            assertCardDisplayed(title)
        }
    }

    private fun assertResetAbsent() {
        composeRule.onNodeWithText(reset, useUnmergedTree = true).assertDoesNotExist()
    }

    private fun openCatalog() {
        composeRule.onNodeWithText("Игровое лобби").assertIsDisplayed()
        composeRule.onNode(hasText(catalog) and hasClickAction())
            .assertIsDisplayed()
            .performClick()
        composeRule.onNodeWithText(catalog).assertIsDisplayed()
    }

    private fun titleText(title: String) = SemanticsMatcher("text starting with line '$title'") {
        it.textLines().firstOrNull() == title
    }

    private fun card(title: String) = composeRule.onNode(
        titleText(title) and hasAnyAncestor(verticalList),
        useUnmergedTree = true,
    )

    private fun assertCardAbsent(title: String) {
        composeRule.onNode(titleText(title), useUnmergedTree = true).assertDoesNotExist()
    }

    private fun assertCardDisplayed(title: String) {
        val cardTitle = card(title)
        if (!cardTitle.isDisplayed()) {
            composeRule.onNode(verticalList, useUnmergedTree = true)
                .performScrollToNode(titleText(title))
        }
        cardTitle.assertIsDisplayed()
    }

    private fun assertExplanationBelowTitle(title: String) {
        val titleNode = card(title).fetchSemanticsNode()
        if (titleNode.textLines().drop(1).any { it.isNotBlank() }) return

        val titleBottom = titleNode.positionInRoot.y + titleNode.size.height
        val nextText = composeRule.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.Text) and hasAnyAncestor(verticalList),
            useUnmergedTree = true,
        ).fetchSemanticsNodes()
            .filter { it.positionInRoot.y >= titleBottom && it.textLines().any(String::isNotBlank) }
            .minByOrNull { it.positionInRoot.y }

        // The next text line must belong to this card, before another card title appears.
        assertTrue(
            "Expected an explanation on a separate line below '$title'",
            nextText != null && nextText.textLines().first() !in cardTitles,
        )
    }

    private fun SemanticsNode.textLines(): List<String> =
        config.getOrNull(SemanticsProperties.Text).orEmpty().flatMap { it.text.lines() }
}
