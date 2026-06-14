package com.navin.electrohub.domain.usecase.store

import com.navin.electrohub.data.remote.firebase.RemoteConfigSource
import com.navin.electrohub.domain.model.AboutInfo
import javax.inject.Inject

class GetAboutInfoUseCase @Inject constructor(
    private val remoteConfigSource: RemoteConfigSource,
) {
    operator fun invoke(): AboutInfo = remoteConfigSource.fetchAboutInfo()
}
