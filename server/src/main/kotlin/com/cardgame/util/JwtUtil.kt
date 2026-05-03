package com.cardgame.util

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import java.util.Date

/** JWT の生成・検証ユーティリティ。 */
object JwtUtil {

    private val secret   = System.getenv("JWT_SECRET") ?: "dev-secret-change-in-production"
    private val issuer   = "cardgame"
    private val audience = "cardgame-users"
    private val validMs  = 24 * 60 * 60 * 1000L

    /**
     * userId・username・role を含む JWT を生成する。
     *
     * @param userId JWT の subject に埋め込むユーザー識別子
     * @param username カスタムクレーム `username` に埋め込む名前
     * @param role カスタムクレーム `role` に埋め込む権限（"ADMIN" / "NORMAL"）
     * @return 署名済み JWT 文字列
     */
    fun generate(userId: String, username: String, role: String = "NORMAL"): String =
        JWT.create()
            .withIssuer(issuer)
            .withAudience(audience)
            .withSubject(userId)
            .withClaim("username", username)
            .withClaim("role", role)
            .withExpiresAt(Date(System.currentTimeMillis() + validMs))
            .sign(Algorithm.HMAC256(secret))

    /**
     * JWT 検証器を返す。
     *
     * @return issuer・audience・署名を検証する [JWTVerifier]
     */
    fun buildVerifier(): JWTVerifier = JWT
        .require(Algorithm.HMAC256(secret))
        .withIssuer(issuer)
        .withAudience(audience)
        .build()
}
