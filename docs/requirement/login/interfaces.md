# 認証インターフェース定義

---

## ドメインモデル

### User（shared:domain）

```kotlin
/**
 * 認証ユーザーのエンティティ。
 *
 * @property id ユーザーの一意識別子
 * @property username ユーザー名（1〜20文字）
 * @property passwordHash BCrypt でハッシュ化されたパスワード
 */
data class User(
    val id: String,
    val username: String,
    val passwordHash: String,
)
```

---

## サーバー側インターフェース（server）

実装コードは `docs/server/auth/auth.md` を参照。

### AuthService

```kotlin
interface AuthService {

    /**
     * ユーザーを新規登録し JWT トークンを返す。
     *
     * @param username ユーザー名（1〜20文字）
     * @param password パスワード（6文字以上）
     * @return 生成した JWT トークン文字列
     * @throws ConflictException username が既に存在する場合
     * @throws BadRequestException username または password がバリデーション違反の場合
     */
    suspend fun register(username: String, password: String): String

    /**
     * ユーザー名とパスワードでログイン認証を行い JWT トークンを返す。
     *
     * @param username ユーザー名
     * @param password パスワード
     * @return 生成した JWT トークン文字列
     * @throws AuthenticationException username または password が一致しない場合
     */
    suspend fun login(username: String, password: String): String
}
```

**バリデーション条件:**
- `username`: 1〜20文字、重複不可
- `password`: 6文字以上

---

### ServerAuthRepository

```kotlin
interface ServerAuthRepository {

    /**
     * ユーザー名でユーザーを検索する。
     *
     * @param username 検索するユーザー名
     * @return 見つかった [User]、存在しない場合は `null`
     */
    suspend fun findByUsername(username: String): User?

    /**
     * ユーザーを永続化する。
     *
     * @param user 保存するユーザーエンティティ
     * @return 保存後の [User]
     */
    suspend fun save(user: User): User

    /**
     * 指定した username が既に存在するか確認する。
     *
     * @param username 確認するユーザー名
     * @return 存在する場合 `true`
     */
    suspend fun existsByUsername(username: String): Boolean
}
```

---

## クライアント側インターフェース（shared:domain / shared:data / shared:ui-model）

### AuthRepository（shared:domain）

```kotlin
/**
 * クライアントが認証 REST API と通信するためのリポジトリインターフェース。
 * `shared:data` モジュールの `AuthRepositoryImpl` が Ktor で実装する。
 */
interface AuthRepository {

    /**
     * POST /auth/login でログインし JWT トークンを返す。
     *
     * @param username ユーザー名
     * @param password パスワード
     * @return JWT トークン文字列
     * @throws AuthException 認証失敗（401）またはネットワークエラーの場合
     */
    suspend fun login(username: String, password: String): String

    /**
     * POST /auth/register で新規登録し JWT トークンを返す。
     *
     * @param username ユーザー名（1〜20文字）
     * @param password パスワード（6文字以上）
     * @return JWT トークン文字列
     * @throws AuthException username 重複（409）の場合
     * @throws AuthException バリデーション違反（400）の場合
     */
    suspend fun register(username: String, password: String): String
}
```

---

### TokenStorage（shared:core）

```kotlin
/**
 * JWT トークンとユーザー名をローカルに永続化するストレージ。
 * `multiplatform-settings` を使用して実装する。
 */
interface TokenStorage {

    /**
     * 保存されている JWT トークンを返す。
     *
     * @return JWT トークン文字列。未保存の場合は `null`
     */
    fun getToken(): String?

    /**
     * JWT トークンを保存する。
     *
     * @param token 保存する JWT トークン文字列
     */
    fun saveToken(token: String)

    /**
     * 保存されているユーザー名を返す。
     *
     * @return ユーザー名。未保存の場合は `null`
     */
    fun getUsername(): String?

    /**
     * ユーザー名を保存する。
     *
     * @param username 保存するユーザー名
     */
    fun saveUsername(username: String)

    /**
     * トークンとユーザー名をすべて削除する（ログアウト用）。
     */
    fun clear()
}
```

---

### LoginUiState / LoginViewModelInterface（shared:ui-model）

```kotlin
/**
 * ログイン画面の UI 状態。
 */
sealed class LoginUiState {
    /** 初期状態・入力待ち */
    object Idle : LoginUiState()
    /** API 通信中 */
    object Loading : LoginUiState()
    /** 認証成功 */
    object Success : LoginUiState()
    /**
     * エラー発生。
     *
     * @property message ユーザーへ表示するエラーメッセージ
     */
    data class Error(val message: String) : LoginUiState()
}

/**
 * ログイン ViewModel の iOS Interop 用インターフェース。
 * Android / Web は `LoginViewModel` を直接利用する。
 */
interface LoginViewModelInterface {

    /** 現在の UI 状態 */
    val uiState: StateFlow<LoginUiState>

    /**
     * ログインを実行する。成功時は [LoginUiState.Success]、失敗時は [LoginUiState.Error] に遷移する。
     *
     * @param username ユーザー名
     * @param password パスワード
     */
    fun login(username: String, password: String)

    /**
     * 新規登録を実行する。成功時は [LoginUiState.Success]、失敗時は [LoginUiState.Error] に遷移する。
     *
     * @param username ユーザー名（1〜20文字）
     * @param password パスワード（6文字以上）
     */
    fun register(username: String, password: String)
}

/**
 * ログイン画面の ViewModel。
 *
 * @param authRepository 認証リポジトリ
 * @param tokenStorage JWT・ユーザー名の永続化ストレージ
 */
class LoginViewModel(
    private val authRepository: AuthRepository,
    private val tokenStorage: TokenStorage,
) : ViewModel(), LoginViewModelInterface
```
