package com.cardgame.data

import com.cardgame.domain.auth.ClientAuthRepository
import com.cardgame.network.AuthApiClient

/**
 * [ClientAuthRepository] の実装。認証操作を [AuthApiClient] に委譲する。
 *
 * @param apiClient 認証 REST API クライアント
 */
class AuthRepositoryImpl(private val apiClient: AuthApiClient) : ClientAuthRepository {

    /**
     * POST /auth/login でログインし JWT トークンを返す。
     *
     * @param username ユーザー名
     * @param password パスワード
     * @return JWT トークン文字列
     * @throws com.cardgame.domain.auth.AuthException 認証失敗またはネットワークエラーの場合
     */
    override suspend fun login(username: String, password: String): String =
        apiClient.login(username, password)

    /**
     * POST /auth/register で新規登録し JWT トークンを返す。
     *
     * @param username ユーザー名（1〜20文字）
     * @param password パスワード（6文字以上）
     * @return JWT トークン文字列
     * @throws com.cardgame.domain.auth.AuthException username 重複またはバリデーション違反の場合
     */
    override suspend fun register(username: String, password: String): String =
        apiClient.register(username, password)
}
