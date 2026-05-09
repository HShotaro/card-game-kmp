package com.cardgame.domain.auth

/**
 * JWT トークン・ユーザー名・ユーザー ID をローカルに永続化するストレージインターフェース。
 * `shared:data` モジュールの `TokenStorageImpl` が multiplatform-settings で実装する。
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
     * 保存されているユーザー ID を返す。
     * userId は JWT ペイロードの `sub` クレームと一致する。
     *
     * @return userId 文字列。未保存の場合は `null`
     */
    fun getUserId(): String?

    /**
     * ユーザー ID を保存する。
     *
     * @param userId 保存するユーザー ID（JWT `sub` クレームの値）
     */
    fun saveUserId(userId: String)

    /**
     * トークン・ユーザー名・ユーザー ID をすべて削除する（ログアウト用）。
     */
    fun clear()
}
