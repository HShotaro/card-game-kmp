package com.cardgame.data

import com.cardgame.domain.auth.TokenStorage
import com.russhwolf.settings.Settings

/**
 * [TokenStorage] の実装。multiplatform-settings を使用してプラットフォーム固有のストレージに永続化する。
 * Android: SharedPreferences / iOS: NSUserDefaults / Web: localStorage
 */
class TokenStorageImpl : TokenStorage {

    private val settings: Settings = Settings()

    /**
     * 保存されている JWT トークンを返す。
     *
     * @return JWT トークン文字列。未保存の場合は `null`
     */
    override fun getToken(): String? = settings.getStringOrNull(KEY_TOKEN)

    /**
     * JWT トークンを保存する。
     *
     * @param token 保存する JWT トークン文字列
     */
    override fun saveToken(token: String) = settings.putString(KEY_TOKEN, token)

    /**
     * 保存されているユーザー名を返す。
     *
     * @return ユーザー名。未保存の場合は `null`
     */
    override fun getUsername(): String? = settings.getStringOrNull(KEY_USERNAME)

    /**
     * ユーザー名を保存する。
     *
     * @param username 保存するユーザー名
     */
    override fun saveUsername(username: String) = settings.putString(KEY_USERNAME, username)

    /**
     * 保存されているユーザー ID を返す。
     *
     * @return userId 文字列。未保存の場合は `null`
     */
    override fun getUserId(): String? = settings.getStringOrNull(KEY_USER_ID)

    /**
     * ユーザー ID を保存する。
     *
     * @param userId 保存するユーザー ID
     */
    override fun saveUserId(userId: String) = settings.putString(KEY_USER_ID, userId)

    /**
     * トークン・ユーザー名・ユーザー ID をすべて削除する（ログアウト用）。
     */
    override fun clear() {
        settings.remove(KEY_TOKEN)
        settings.remove(KEY_USERNAME)
        settings.remove(KEY_USER_ID)
    }

    private companion object {
        const val KEY_TOKEN = "token"
        const val KEY_USERNAME = "username"
        const val KEY_USER_ID = "user_id"
    }
}
