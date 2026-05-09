package com.cardgame.domain.auth

/**
 * 認証ユーザーのエンティティ。サーバー内部で使用する。
 * `password` は BCrypt ハッシュ値。クライアントには公開しない。
 *
 * @property id ユーザーの一意識別子（UUID）
 * @property username ユーザー名（1〜20文字）
 * @property password BCrypt でハッシュ化されたパスワード
 * @property role ユーザー権限（"ADMIN" / "NORMAL"）
 */
data class User(
    val id: String,
    val username: String,
    val password: String,
    val role: String = "NORMAL",
)

/**
 * 認証リポジトリインターフェース（サーバー側）。
 * users テーブルへのアクセスを抽象化する。
 * `server` モジュールの `AuthRepositoryImpl` が Exposed で実装する。
 */
interface ServerAuthRepository {

    /**
     * ユーザー ID でユーザーを検索する。
     *
     * @param id 検索するユーザーの識別子（UUID）
     * @return 見つかった [User]、存在しない場合は `null`
     */
    suspend fun findById(id: String): User?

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
}
