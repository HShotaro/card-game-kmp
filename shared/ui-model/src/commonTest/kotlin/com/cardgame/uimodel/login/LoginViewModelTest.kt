package com.cardgame.uimodel.login

import com.cardgame.domain.auth.AuthException
import com.cardgame.domain.auth.ClientAuthRepository
import com.cardgame.domain.auth.TokenStorage
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

// ─── Fake 実装 ───────────────────────────────────────────────────────────────

private class FakeAuthRepository(
    private val loginResult: suspend () -> String = { "fake-token" },
    private val registerResult: suspend () -> String = { "fake-token" },
) : ClientAuthRepository {
    var loginCallCount = 0
    var registerCallCount = 0

    override suspend fun login(username: String, password: String): String {
        loginCallCount++
        return loginResult()
    }

    override suspend fun register(username: String, password: String): String {
        registerCallCount++
        return registerResult()
    }
}

private class FakeTokenStorage : TokenStorage {
    private val store = mutableMapOf<String, String>()

    override fun getToken(): String? = store["token"]
    override fun saveToken(token: String) { store["token"] = token }
    override fun getUsername(): String? = store["username"]
    override fun saveUsername(username: String) { store["username"] = username }
    override fun clear() { store.clear() }
}

// ─── テスト ──────────────────────────────────────────────────────────────────

/**
 * [LoginViewModel] のユニットテスト。
 *
 * **テスト観点:**
 * - 初期状態: `isSubmitEnabled=false`, `isRegisterMode=false`
 * - バリデーション: username 1〜20文字 / password 6文字以上 で `isSubmitEnabled=true`
 * - `submit` 成功 → `isSuccess=true`・TokenStorage に token・username 保存
 * - `submit` 失敗 → `error` にメッセージ設定
 * - `isLoading=true` 中の `submit` を無視する
 * - 新規登録モードでの登録成功・失敗（username 重複）
 * - `onToggleMode` でエラーがクリアされる
 */
@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var authRepository: FakeAuthRepository
    private lateinit var tokenStorage: FakeTokenStorage
    private lateinit var viewModel: LoginViewModel

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        authRepository = FakeAuthRepository()
        tokenStorage = FakeTokenStorage()
        viewModel = LoginViewModel(authRepository, tokenStorage)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ─── 初期状態 ────────────────────────────────────────────────────────────

    @Test
    fun initialState() {
        val state = viewModel.uiState.value
        assertEquals("", state.username)
        assertEquals("", state.password)
        assertFalse(state.isRegisterMode)
        assertFalse(state.isLoading)
        assertFalse(state.isSubmitEnabled)
        assertNull(state.error)
        assertFalse(state.isSuccess)
    }

    // ─── 入力・バリデーション ──────────────────────────────────────────────

    @Test
    fun onUsernameChange_updatesUsername() {
        viewModel.onUsernameChange("alice")
        assertEquals("alice", viewModel.uiState.value.username)
    }

    @Test
    fun onPasswordChange_updatesPassword() {
        viewModel.onPasswordChange("pass12")
        assertEquals("pass12", viewModel.uiState.value.password)
    }

    @Test
    fun isSubmitEnabled_trueWhenValid() {
        viewModel.onUsernameChange("alice")
        viewModel.onPasswordChange("pass12")
        assertTrue(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun isSubmitEnabled_falseWhenUsernameEmpty() {
        viewModel.onUsernameChange("")
        viewModel.onPasswordChange("pass12")
        assertFalse(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun isSubmitEnabled_falseWhenPasswordTooShort() {
        viewModel.onUsernameChange("alice")
        viewModel.onPasswordChange("ab")
        assertFalse(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun isSubmitEnabled_falseWhenUsernameTooLong() {
        viewModel.onUsernameChange("a".repeat(21))
        viewModel.onPasswordChange("pass12")
        assertFalse(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun onToggleMode_switchesMode() {
        assertFalse(viewModel.uiState.value.isRegisterMode)
        viewModel.onToggleMode()
        assertTrue(viewModel.uiState.value.isRegisterMode)
    }

    @Test
    fun onToggleMode_clearsError() {
        viewModel.onUsernameChange("alice")
        viewModel.onPasswordChange("pass12")
        authRepository = FakeAuthRepository(loginResult = { throw AuthException("エラー") })
        viewModel = LoginViewModel(authRepository, tokenStorage)
        viewModel.onUsernameChange("alice")
        viewModel.onPasswordChange("pass12")
        viewModel.submit()
        viewModel.onToggleMode()
        assertNull(viewModel.uiState.value.error)
    }

    // ─── submit (login) ───────────────────────────────────────────────────────

    @Test
    fun submit_loginSuccess() = runTest {
        viewModel.onUsernameChange("alice")
        viewModel.onPasswordChange("pass12")
        viewModel.submit()

        val state = viewModel.uiState.value
        assertTrue(state.isSuccess)
        assertFalse(state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun submit_loginSuccess_savesToTokenStorage() = runTest {
        viewModel.onUsernameChange("alice")
        viewModel.onPasswordChange("pass12")
        viewModel.submit()

        assertEquals("fake-token", tokenStorage.getToken())
        assertEquals("alice", tokenStorage.getUsername())
    }

    @Test
    fun submit_loginFailure_setsError() = runTest {
        authRepository = FakeAuthRepository(loginResult = { throw AuthException("認証に失敗しました") })
        viewModel = LoginViewModel(authRepository, tokenStorage)
        viewModel.onUsernameChange("alice")
        viewModel.onPasswordChange("wrong!")
        viewModel.submit()

        val state = viewModel.uiState.value
        assertFalse(state.isSuccess)
        assertEquals("認証に失敗しました", state.error)
    }

    @Test
    fun submit_ignoresWhenAlreadyLoading() = runTest {
        // CompletableDeferred で最初の login を一時停止させ、isLoading=true の間に2回目を呼ぶ
        val deferred = CompletableDeferred<String>()
        authRepository = FakeAuthRepository(loginResult = { deferred.await() })
        viewModel = LoginViewModel(authRepository, tokenStorage)
        viewModel.onUsernameChange("alice")
        viewModel.onPasswordChange("pass12")

        viewModel.submit()                              // deferred.await() で一時停止
        assertTrue(viewModel.uiState.value.isLoading)  // isLoading=true の状態
        viewModel.submit()                              // 無視されるべき
        assertEquals(1, authRepository.loginCallCount)

        deferred.complete("token")                     // 最初の呼び出しを完了させる
    }

    // ─── submit (register) ───────────────────────────────────────────────────

    @Test
    fun submit_registerSuccess() = runTest {
        viewModel.onToggleMode()
        viewModel.onUsernameChange("newuser")
        viewModel.onPasswordChange("pass12")
        viewModel.submit()

        assertTrue(viewModel.uiState.value.isSuccess)
        assertEquals(1, authRepository.registerCallCount)
    }

    @Test
    fun submit_registerFailure_conflict() = runTest {
        authRepository = FakeAuthRepository(
            registerResult = { throw AuthException("このユーザー名はすでに使われています") }
        )
        viewModel = LoginViewModel(authRepository, tokenStorage)
        viewModel.onToggleMode()
        viewModel.onUsernameChange("existing")
        viewModel.onPasswordChange("pass12")
        viewModel.submit()

        assertEquals("このユーザー名はすでに使われています", viewModel.uiState.value.error)
    }
}
