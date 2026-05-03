package com.cardgame.uimodel.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardgame.domain.auth.AuthException
import com.cardgame.domain.auth.ClientAuthRepository
import com.cardgame.domain.auth.TokenStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ログイン画面の ViewModel。
 *
 * @param authRepository 認証リポジトリ
 * @param tokenStorage JWT・ユーザー名の永続化ストレージ
 */
class LoginViewModel(
    private val authRepository: ClientAuthRepository,
    private val tokenStorage: TokenStorage,
) : ViewModel(), LoginViewModelInterface {

    private val _uiState = MutableStateFlow(LoginUiState())
    override val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    override fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, isSubmitEnabled = isValid(value, it.password)) }
    }

    override fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, isSubmitEnabled = isValid(it.username, value)) }
    }

    override fun onToggleMode() {
        _uiState.update { it.copy(isRegisterMode = !it.isRegisterMode, error = null) }
    }

    override fun submit() {
        val state = _uiState.value
        if (state.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val token = if (state.isRegisterMode) {
                    authRepository.register(state.username, state.password)
                } else {
                    authRepository.login(state.username, state.password)
                }
                tokenStorage.saveToken(token)
                tokenStorage.saveUsername(state.username)
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            } catch (e: AuthException) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "通信エラーが発生しました") }
            }
        }
    }

    private fun isValid(username: String, password: String): Boolean =
        username.length in 1..20 && password.length >= 6
}
