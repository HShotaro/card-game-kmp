package com.cardgame.domain.auth

/**
 * クライアントが認証 REST API と通信するためのリポジトリインターフェース。
 * `shared:data` モジュールの `AuthRepositoryImpl` が Ktor で実装する。
 */
interface ClientAuthRepository {

    /**
     * POST /auth/login でログインし JWT トークンを返す。
     *
     * @param username 検証済みユーザー名
     * @param password 検証済みパスワード
     * @return JWT トークン文字列
     * @throws AuthException 認証失敗（401）またはネットワークエラーの場合
     */
    suspend fun login(username: Username, password: RawPassword): String

    /**
     * POST /auth/register で新規登録し JWT トークンを返す。
     *
     * @param username 検証済みユーザー名（1〜20文字）
     * @param password 検証済みパスワード（6文字以上）
     * @return JWT トークン文字列
     * @throws AuthException username 重複（409）の場合
     * @throws AuthException バリデーション違反（400）の場合
     */
    suspend fun register(username: Username, password: RawPassword): String
}

/**
 * 認証操作で発生する例外。
 *
 * @param message ユーザーへ表示するエラーメッセージ
 */
class AuthException(message: String) : Exception(message)
