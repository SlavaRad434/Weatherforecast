package com.example.weatherforecast.domain.result

sealed interface AppResult<out T> {
    data class Success<T>(val value: T) : AppResult<T>
    data class Error(val error: AppError) : AppResult<Nothing>
}

sealed interface AppError {
    data object EmptyQuery : AppError
    data object CityNotFound : AppError
    data object InvalidRemoteData : AppError
    data class Network(val message: String? = null) : AppError
    data class Unknown(val cause: Throwable) : AppError
}
