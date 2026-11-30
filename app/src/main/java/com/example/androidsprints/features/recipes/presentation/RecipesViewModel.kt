package com.example.androidsprints.features.recipes.presentation

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidsprints.core.utils.NavArgs
import com.example.androidsprints.data.repository.RecipesRepository
import com.example.androidsprints.features.recipes.presentation.model.RecipesUiState
import com.example.androidsprints.features.recipes.presentation.model.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import javax.inject.Inject

@HiltViewModel
class RecipesViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: RecipesRepository
) : ViewModel() {
    private val categoryId: Int = checkNotNull(savedStateHandle[NavArgs.CATEGORY_ID])
    private val categoryTitle: String = URLDecoder.decode(
        savedStateHandle[NavArgs.CATEGORY_TITLE] ?: "",
        StandardCharsets.UTF_8.toString()
    )
    private val categoryImage: String = URLDecoder.decode(
        savedStateHandle[NavArgs.CATEGORY_IMAGE_URL] ?: "",
        StandardCharsets.UTF_8.toString()
    )
    private val _uiState = MutableStateFlow(
        RecipesUiState(
            title = categoryTitle,
            image = categoryImage,
            isLoading = true
        )
    )
    val uiState = _uiState.asStateFlow()

    init {
        loadRecipe()
    }

    fun loadRecipe() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isError = false) }
            try {
                repository.getRecipesByCategory(categoryId).collect { recipes ->
                    _uiState.update {
                        it.copy(
                            recipes = recipes.map { it.toUiModel() },
                            isLoading = false
                        )
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("RecipesViewModel", "loadRecipes failed", e)
                _uiState.update {
                    it.copy(isLoading = false, isError = true)
                }
            }
        }

    }
}