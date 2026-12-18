package com.example.androidsprints.features.recipes.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.androidsprints.R
import com.example.androidsprints.core.ui.EmptyMessage
import com.example.androidsprints.core.ui.ErrorMessage
import com.example.androidsprints.core.ui.ScreenHeader
import com.example.androidsprints.features.recipes.presentation.RecipesViewModel
import com.example.androidsprints.features.recipes.presentation.model.RecipesUiState
import com.example.androidsprints.ui.theme.Dimens

@Composable
fun RecipesScreen(
    viewModel: RecipesViewModel, onRecipeClick: (Int) -> Unit, modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val retry = viewModel::loadRecipe
    RecipesContent(
        uiState = uiState,
        onRecipeClick = onRecipeClick,
        onRetry = retry,
        modifier = modifier,
    )
}

@Composable
fun RecipesContent(
    uiState: RecipesUiState,
    onRecipeClick: (Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.testTag("recipes_screen")) {
        ScreenHeader(
            imagePainter = rememberAsyncImagePainter(
                model = ImageRequest.Builder(LocalContext.current).data(uiState.image)
                    .crossfade(true).build()
            ), contentDescription = stringResource(R.string.recipes), title = uiState.title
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
                    message = stringResource(R.string.errorMessageRecipe),
                    onRetry = onRetry,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .testTag("error_message")
                )

                uiState.isEmpty -> EmptyMessage(
                    text = stringResource(R.string.recipes_empty),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .testTag("empty_state"),
                )

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("recipes_grid"),
                        contentPadding = PaddingValues(Dimens.PaddingMain),
                        verticalArrangement = Arrangement.spacedBy(Dimens.PaddingMedium)
                    ) {
                        items(uiState.recipes, key = { it.id }) { recipe ->
                            RecipeItem(
                                recipe = recipe, onClick = onRecipeClick
                            )
                        }
                    }
                }
            }
        }
    }
}