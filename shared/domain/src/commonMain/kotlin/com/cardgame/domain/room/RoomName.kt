package com.cardgame.domain.room

/**
 * ルーム名を表す Value Object。生成時にドメインルールを強制する。
 *
 * @property value ルーム名の文字列値（空白不可）
 */
data class RoomName private constructor(val value: String) {

    companion object {
        /**
         * ルーム名を生成する。
         *
         * @param value ルーム名文字列
         * @return 検証済み [RoomName]
         * @throws IllegalArgumentException 空白の場合
         */
        fun of(value: String): RoomName {
            require(value.isNotBlank()) { "Room name cannot be blank" }
            return RoomName(value)
        }
    }
}
