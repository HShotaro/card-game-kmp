package com.cardgame.domain.auth

/**
 * 未ハッシュパスワードを表す Value Object。生成時にドメインルールを強制する。
 * ハッシュ化は Service 層で行う。この VO 自体はプレーンテキストを保持する。
 *
 * @property value パスワードの文字列値（6文字以上）
 */
data class RawPassword private constructor(val value: String) {

    companion object {
        /**
         * パスワードを生成する。
         *
         * @param value パスワード文字列
         * @return 検証済み [RawPassword]
         * @throws IllegalArgumentException 6文字未満の場合
         */
        fun of(value: String): RawPassword {
            require(value.length >= 6) { "Password must be at least 6 characters" }
            return RawPassword(value)
        }
    }
}
