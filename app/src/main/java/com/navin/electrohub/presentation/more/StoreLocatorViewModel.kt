package com.navin.electrohub.presentation.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.electrohub.domain.model.StoreInfo
import com.navin.electrohub.domain.usecase.store.GetStoreInfoUseCase
import com.navin.electrohub.domain.util.AppResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StoreLocatorUiState(
    val storeInfo: StoreInfo? = null,
    val mapsApiKeyConfigured: Boolean = false,
)

@HiltViewModel
class StoreLocatorViewModel @Inject constructor(
    private val getStoreInfoUseCase: GetStoreInfoUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(StoreLocatorUiState())
    val uiState: StateFlow<StoreLocatorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getStoreInfoUseCase().collect { result ->
                if (result is AppResult.Success) {
                    _uiState.update { it.copy(storeInfo = result.data) }
                }
            }
        }
    }

    fun setMapsApiKeyConfigured(configured: Boolean) {
        _uiState.update { it.copy(mapsApiKeyConfigured = configured) }
    }
}
