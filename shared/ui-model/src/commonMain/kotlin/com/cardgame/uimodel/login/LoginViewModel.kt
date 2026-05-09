package com.cardgame.uimodel.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardgame.domain.auth.AuthException
import com.cardgame.domain.auth.ClientAuthRepository
import com.cardgame.domain.auth.RawPassword
import com.cardgame.domain.auth.TokenStorage
import com.cardgame.domain.auth.Username
import com.cardgame.uimodel.navigation.AppNavigator
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ログイン画面の ViewModel。
 * 認証成功時は [AppNavigator.navigateToRooms] を呼び出し、画面遷移を委譲する。
 *
 * @param authRepository 認証リポジトリ
 * @param tokenStorage JWT・ユーザー名の永続化ストレージ
 * @param appNavigator アプリ全体のナビゲーション管理
 */
class LoginViewModel(
    private val authRepository: ClientAuthRepository,
    private val tokenStorage: TokenStorage,
    private val appNavigator: AppNavigator,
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
                val username = Username.of(state.username)
                val password = RawPassword.of(state.password)
                val token = if (state.isRegisterMode) {
                    authRepository.register(username, password)
                } else {
                    authRepository.login(username, password)
                }
                tokenStorage.saveToken(token)
                tokenStorage.saveUsername(state.username)
                extractUserIdFromJwt(token)?.let { tokenStorage.saveUserId(it) }
                _uiState.update { it.copy(isLoading = false) }
                appNavigator.navigateToRooms()
            } catch (e: AuthException) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "通信エラーが発生しました") }
            }
        }
    }

    private fun isValid(username: String, password: String): Boolean =
        runCatching { Username.of(username); RawPassword.of(password) }.isSuccess
}

/**
 * JWT のペイロード部分をデコードし、`sub` クレーム（userId）を返す。
 * デコードまたはパースに失敗した場合は `null` を返す。
 *
 * @param token JWT トークン文字列
 * @return JWT `sub` クレームの値。失敗時は `null`
 */
@OptIn(ExperimentalEncodingApi::class)
internal fun extractUserIdFromJwt(token: String): String? = runCatching {
    val payload = token.split(".").getOrNull(1) ?: return null
    // JWT base64url は無パディング。ABSENT_OPTIONAL でパディングの有無を問わずデコードする
    val decoded = Base64.UrlSafe
        .withPadding(Base64.PaddingOption.ABSENT_OPTIONAL)
        .decode(payload)
        .decodeToString()
    Regex(""""sub"\s*:\s*"([^"]+)"""").find(decoded)?.groupValues?.getOrNull(1)
}.getOrNull()
