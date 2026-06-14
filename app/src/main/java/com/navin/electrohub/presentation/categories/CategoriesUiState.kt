package com.navin.electrohub.presentation.categories

import com.navin.electrohub.domain.model.Category

data class CategoriesUiState(
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
)
