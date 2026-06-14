package com.navin.electrohub.presentation.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.electrohub.domain.usecase.store.GetAboutInfoUseCase
import com.navin.electrohub.domain.usecase.store.GetStoreInfoUseCase
import com.navin.electrohub.domain.util.AppResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AboutUsUiState(
    val storeName: String = "ElectroHub",
    val story: String = "",
    val yearsInBusiness: String = "",
    val specialties: String = "",
)

@HiltViewModel
class AboutUsViewModel @Inject constructor(
    getAboutInfoUseCase: GetAboutInfoUseCase,
    getStoreInfoUseCase: GetStoreInfoUseCase,
) : ViewModel() {

    private val aboutInfo = getAboutInfoUseCase()

    private val _uiState = MutableStateFlow(
        AboutUsUiState(
            story = aboutInfo.story,
            yearsInBusiness = aboutInfo.yearsInBusiness,
            specialties = aboutInfo.specialties,
        ),
    )
    val uiState: StateFlow<AboutUsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getStoreInfoUseCase().collect { result ->
                if (result is AppResult.Success) {
                    _uiState.update { it.copy(storeName = result.data.storeName) }
                }
            }
        }
    }
}
