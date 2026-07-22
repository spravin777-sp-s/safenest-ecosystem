package com.safenest.parent.presentation.common

/**
 * Sealed interface representing clean unidirectional UI state across Parent App ViewModels.
 * Supports Loading, Success with generic payload, Error with message and optional cause,
 * and Empty for no data states.
 */
sealed interface UiState<out T> {
    object Loading : UiState<Nothing>
    data class Success<out T>(val data: T) : UiState<T>
    data class Error(val message: String, val cause: Throwable? = null) : UiState<Nothing>
    object Empty : UiState<Nothing>

    val isLoading: Boolean get() = this is Loading
    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error
    val isEmpty: Boolean get() = this is Empty

    fun getOrNull(): T? = (this as? Success)?.data
}
