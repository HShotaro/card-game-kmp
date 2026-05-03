package com.cardgame.domain.room

import kotlinx.serialization.Serializable

/**
 * ルームの概要情報。一覧 API のレスポンスおよびクライアント UI で使用する。
 *
 * @property id ルームの一意識別子
 * @property name ルーム名
 * @property createdBy 作成者のユーザー名
 * @property playerCount 現在の参加人数
 * @property maxPlayers 最大参加人数（固定: 10）
 * @property status ルームの状態（"WAITING" / "IN_GAME"）
 */
@Serializable
data class RoomSummary(
    val id: String,
    val name: String,
    val createdBy: String,
    val playerCount: Int,
    val maxPlayers: Int,
    val status: String,
)
