package com.navin.electrohub.domain.usecase.store

import com.navin.electrohub.domain.model.StoreInfo
import com.navin.electrohub.domain.repository.StoreRepository
import com.navin.electrohub.domain.util.AppResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetStoreInfoUseCase @Inject constructor(
    private val storeRepository: StoreRepository,
) {
    operator fun invoke(): Flow<AppResult<StoreInfo>> =
        storeRepository.getStoreInfo()
}
