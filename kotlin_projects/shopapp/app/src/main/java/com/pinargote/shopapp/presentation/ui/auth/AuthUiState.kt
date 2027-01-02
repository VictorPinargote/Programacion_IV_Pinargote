package com.pinargote.shopapp.presentation.ui.auth

import com.pinargote.shopapp.domain.model.LoggedUser

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Success(val user: LoggedUser) : AuthUiState
    data class Error(val message: String) : AuthUiState
}
