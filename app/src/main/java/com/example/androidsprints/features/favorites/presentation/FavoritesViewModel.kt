package com.example.androidsprints.features.favorites.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidsprints.data.repository.RecipesRepository
import com.example.androidsprints.features.favorites.presentation.model.FavoritesUiState
import com.example.androidsprints.features.recipes.presentation.model.toUiModel
import com.example.androidsprints.ui.utils.FavoriteDataStoreManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModel @Inject constructor(
    private val repository: RecipesRepository,
    private val favoriteManager: FavoriteDataStoreManager
) : ViewModel() {
    private val _retryTrigger = MutableStateFlow(0)
    val uiState: StateFlow<FavoritesUiState> = _retryTrigger.flatMapLatest {
        favoriteManager.getFavoriteIdsFlow()
            .map { rawIds -> rawIds.mapNotNull { it.toIntOrNull() } }
            .flatMapLatest { ids ->
                if (ids.isEmpty()) flowOf(emptyList()) else repository.getRecipesByIds(ids)
            }
            .map { dtos -> dtos.map { it.toUiModel() } }
            .map { recipes ->
                if (recipes.isEmpty()) FavoritesUiState.Empty else FavoritesUiState.Content(recipes)
            }
            .onStart { emit(FavoritesUiState.Loading) }
            .catch { e ->
                Log.e("FavoritesViewModel", "favorites flow failed", e)
                emit(FavoritesUiState.Error)
            }
    }
        .stateIn(
            scope = viewModelScope,
            initialValue = FavoritesUiState.Loading,
            started = SharingStarted.WhileSubscribed(5_000)
        )

    fun retry() = _retryTrigger.update { it + 1 }
}