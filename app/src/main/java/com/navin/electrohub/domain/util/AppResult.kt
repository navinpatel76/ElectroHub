package com.navin.electrohub.domain.util

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(val message: String, val cause: Throwable? = null) : AppResult<Nothing>
    data object Loading : AppResult<Nothing>
}

/** Wraps a value as [AppResult.Success] with the sealed [AppResult] type (needed for Flow `.catch`). */
fun <T> success(data: T): AppResult<T> = AppResult.Success(data)
