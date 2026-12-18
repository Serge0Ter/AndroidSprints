package com.example.androidsprints.features.categories.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.androidsprints.R
import com.example.androidsprints.core.ui.EmptyMessage
import com.example.androidsprints.core.ui.ErrorMessage
import com.example.androidsprints.core.ui.ScreenHeader
import com.example.androidsprints.features.categories.presentation.CategoriesUiState
import com.example.androidsprints.features.categories.presentation.CategoriesViewModel
import com.example.androidsprints.ui.theme.Dimens

@Composable
fun CategoriesScreen(
    modifier: Modifier = Modifier,
    onCategoryClick: (Int, String, String) -> Unit,
) {
    val viewModel: CategoriesViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val retry = viewModel::loadCategories
    CategoriesContent(
        uiState = uiState,
        onRetry = retry,
        onCategoryClick = onCategoryClick,
        modifier = modifier,
    )
}

@Composable
fun CategoriesContent(
    uiState: CategoriesUiState,
    onRetry: () -> Unit,
    onCategoryClick: (Int, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.testTag("categories_screen")) {
        ScreenHeader(
            imagePainter = painterResource(id = R.drawable.categories),
            contentDescription = stringResource(R.string.categories),
            title = stringResource(R.string.categories),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .testTag("loading_indicator")
                )

                uiState.isError -> ErrorMessage(
                    message = stringResource(R.string.errorMessageCategory),
                    onRetry = onRetry,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .testTag("error_message")
                )

                uiState.categories.isEmpty() ->
                    EmptyMessage(
                        text = stringResource(R.string.categories_empty),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .testTag("empty_state"),
                    )

                else -> LazyVerticalGrid(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("categories_grid"),
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(Dimens.PaddingMain),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.PaddingMain),
                    verticalArrangement = Arrangement.spacedBy(Dimens.PaddingMain),
                ) {
                    items(uiState.categories, key = { category -> category.id }) { category ->
                        CategoryItem(
                            category = category,
                            onClick = {
                                onCategoryClick(
                                    category.id,
                                    category.title,
                                    category.imageUrl
                                )
                            })
                    }
                }
            }
        }
    }
}