package com.cardgame.data

import com.cardgame.domain.auth.ClientAuthRepository
import com.cardgame.domain.auth.RawPassword
import com.cardgame.domain.auth.Username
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
     * @param username 検証済みユーザー名
     * @param password 検証済みパスワード
     * @return JWT トークン文字列
     * @throws com.cardgame.domain.auth.AuthException 認証失敗またはネットワークエラーの場合
     */
    override suspend fun login(username: Username, password: RawPassword): String =
        apiClient.login(username.value, password.value)

    /**
     * POST /auth/register で新規登録し JWT トークンを返す。
     *
     * @param username 検証済みユーザー名（1〜20文字）
     * @param password 検証済みパスワード（6文字以上）
     * @return JWT トークン文字列
     * @throws com.cardgame.domain.auth.AuthException username 重複またはバリデーション違反の場合
     */
    override suspend fun register(username: Username, password: RawPassword): String =
        apiClient.register(username.value, password.value)
}
