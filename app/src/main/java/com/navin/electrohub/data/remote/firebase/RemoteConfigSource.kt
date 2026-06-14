package com.navin.electrohub.data.remote.firebase

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import com.navin.electrohub.R
import com.navin.electrohub.data.remote.model.StoreInfoDto
import com.navin.electrohub.data.remote.model.toDomain
import com.navin.electrohub.domain.model.AboutInfo
import com.navin.electrohub.domain.model.StoreInfo
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteConfigSource @Inject constructor(
    private val remoteConfig: FirebaseRemoteConfig,
) {
    fun configure(isDebug: Boolean) {
        remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)
        remoteConfig.setConfigSettingsAsync(
            remoteConfigSettings {
                minimumFetchIntervalInSeconds = if (isDebug) {
                    DEBUG_FETCH_INTERVAL_SECONDS
                } else {
                    RELEASE_FETCH_INTERVAL_SECONDS
                }
            },
        )
    }

    suspend fun fetchAndActivate(): Boolean = remoteConfig.fetchAndActivate().await()

    fun fetchPrivacyPolicyUrl(): String =
        remoteConfig.getString(KEY_PRIVACY_POLICY_URL)

    fun fetchAboutInfo(): AboutInfo = AboutInfo(
        story = remoteConfig.getString(KEY_ABOUT_STORY),
        yearsInBusiness = remoteConfig.getString(KEY_YEARS_IN_BUSINESS),
        specialties = remoteConfig.getString(KEY_SPECIALTIES),
    )

    fun fetchStoreInfo(): StoreInfo {
        val socialLinks = buildMap {
            val instagram = remoteConfig.getString(KEY_SOCIAL_INSTAGRAM)
            val facebook = remoteConfig.getString(KEY_SOCIAL_FACEBOOK)
            if (instagram.isNotBlank()) put("Instagram", instagram)
            if (facebook.isNotBlank()) put("Facebook", facebook)
        }

        return StoreInfoDto(
            storeName = remoteConfig.getString(KEY_STORE_NAME),
            storeAddress = remoteConfig.getString(KEY_STORE_ADDRESS),
            phoneNumber = remoteConfig.getString(KEY_PHONE_NUMBER),
            whatsappNumber = remoteConfig.getString(KEY_WHATSAPP_NUMBER),
            email = remoteConfig.getString(KEY_EMAIL),
            storeHours = remoteConfig.getString(KEY_STORE_HOURS),
            mapLatitude = remoteConfig.getDouble(KEY_MAP_LATITUDE),
            mapLongitude = remoteConfig.getDouble(KEY_MAP_LONGITUDE),
            socialLinks = socialLinks,
        ).toDomain()
    }

    companion object {
        const val KEY_STORE_NAME = "store_name"
        const val KEY_STORE_ADDRESS = "store_address"
        const val KEY_PHONE_NUMBER = "phone_number"
        const val KEY_WHATSAPP_NUMBER = "whatsapp_number"
        const val KEY_EMAIL = "email"
        const val KEY_STORE_HOURS = "store_hours"
        const val KEY_MAP_LATITUDE = "map_latitude"
        const val KEY_MAP_LONGITUDE = "map_longitude"
        const val KEY_SOCIAL_INSTAGRAM = "social_instagram"
        const val KEY_SOCIAL_FACEBOOK = "social_facebook"
        const val KEY_ABOUT_STORY = "about_story"
        const val KEY_YEARS_IN_BUSINESS = "years_in_business"
        const val KEY_SPECIALTIES = "store_specialties"
        const val KEY_PRIVACY_POLICY_URL = "privacy_policy_url"
        private const val RELEASE_FETCH_INTERVAL_SECONDS = 3600L
        private const val DEBUG_FETCH_INTERVAL_SECONDS = 0L
    }
}
