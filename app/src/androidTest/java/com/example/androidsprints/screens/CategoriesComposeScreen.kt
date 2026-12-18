package com.example.androidsprints.screens

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode

class CategoriesComposeScreen(semanticsProvider: SemanticsNodeInteractionsProvider) :
    ComposeScreen<CategoriesComposeScreen>(
        semanticsProvider = semanticsProvider,
        viewBuilderAction = { hasTestTag("categories_screen") }
    ) {
    private val provider = semanticsProvider

    val loadingIndicator: KNode = child { hasTestTag("loading_indicator") }
    val categoriesGrid: KNode = child { hasTestTag("categories_grid") }

    fun clickFirstCategory() {
        provider.onAllNodes(hasTestTag("category_item"))
            .onFirst()
            .performClick()
    }
}