package com.cardgame.auth

import com.cardgame.domain.auth.RawPassword
import com.cardgame.domain.auth.ServerAuthRepository
import com.cardgame.domain.auth.User
import com.cardgame.domain.auth.Username
import com.cardgame.exception.AuthenticationException
import com.cardgame.exception.ConflictException
import com.cardgame.util.JwtUtil
import org.mindrot.jbcrypt.BCrypt
import java.util.UUID

/**
 * 認証サービス。ユーザー登録とログインを担当する。
 * 入力値のドメインルール（文字数・書式）は [Username] / [RawPassword] が強制する。
 *
 * @param repository サーバー認証リポジトリ
 */
class AuthService(private val repository: ServerAuthRepository) {

    /**
     * ユーザーを新規登録し JWT トークンを返す。
     * 新規登録ユーザーのロールは "NORMAL" に固定される。
     *
     * @param username ユーザー名（1〜20文字）
     * @param password パスワード（6文字以上）
     * @return [RegisterResult]（id・username・token）
     * @throws IllegalArgumentException バリデーション違反の場合（[Username]・[RawPassword] がスロー）
     * @throws ConflictException username が既に存在する場合
     */
    suspend fun register(username: String, password: String): RegisterResult {
        val validUsername = Username.of(username)
        val validPassword = RawPassword.of(password)

        if (repository.findByUsername(validUsername.value) != null)
            throw ConflictException("Username already exists")

        val userId = UUID.randomUUID().toString()
        val hashed = BCrypt.hashpw(validPassword.value, BCrypt.gensalt())
        repository.save(User(id = userId, username = validUsername.value, password = hashed, role = "NORMAL"))
        val token = JwtUtil.generate(userId, validUsername.value, "NORMAL")
        return RegisterResult(id = userId, username = validUsername.value, token = token)
    }

    /**
     * ユーザー名とパスワードでログイン認証を行い JWT トークンを返す。
     *
     * @param username ユーザー名
     * @param password パスワード
     * @return JWT トークン文字列
     * @throws AuthenticationException username または password が一致しない場合
     */
    suspend fun login(username: String, password: String): String {
        val user = repository.findByUsername(username)
            ?: throw AuthenticationException("Invalid credentials")
        if (!BCrypt.checkpw(password, user.password))
            throw AuthenticationException("Invalid credentials")
        return JwtUtil.generate(user.id, user.username, user.role)
    }
}

/** 登録成功時のレスポンスデータ。 */
data class RegisterResult(val id: String, val username: String, val token: String)
