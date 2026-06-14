package com.navin.electrohub.presentation.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.electrohub.domain.usecase.category.GetCategoriesUseCase
import com.navin.electrohub.domain.util.AppResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val getCategoriesUseCase: GetCategoriesUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoriesUiState())
    val uiState: StateFlow<CategoriesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getCategoriesUseCase().collect { result ->
                _uiState.value = when (result) {
                    is AppResult.Success -> CategoriesUiState(
                        categories = result.data.sortedBy { it.displayOrder },
                        isLoading = false,
                    )
                    is AppResult.Loading -> _uiState.value.copy(isLoading = _uiState.value.categories.isEmpty())
                    is AppResult.Error -> _uiState.value.copy(isLoading = false)
                }
            }
        }
    }
}
