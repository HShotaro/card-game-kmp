package com.cardgame.domain.auth

/**
 * ユーザー名を表す Value Object。生成時にドメインルールを強制する。
 * バリデーション違反は [IllegalArgumentException] でスローされる。
 *
 * @property value ユーザー名の文字列値（1〜20文字、空白不可）
 */
data class Username private constructor(val value: String) {

    companion object {
        /**
         * ユーザー名を生成する。
         *
         * @param value ユーザー名文字列
         * @return 検証済み [Username]
         * @throws IllegalArgumentException 1文字未満または20文字超過の場合
         */
        fun of(value: String): Username {
            require(value.isNotBlank() && value.length <= 20) {
                "Username must be 1–20 characters"
            }
            return Username(value)
        }
    }
}
