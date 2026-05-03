package com.cardgame.uimodel.room

import com.cardgame.domain.room.RoomSummary

/**
 * ルーム一覧画面の UI 状態。
 *
 * @property rooms 取得済みのルーム一覧
 * @property isLoading データ取得中または操作中の場合 `true`
 * @property error エラーメッセージ（`null` = エラーなし）
 * @property currentUsername ログイン中のユーザー名（削除ボタン表示制御に使用）
 * @property newRoomName ルーム作成フォームの入力値
 * @property joinedRoomId 参加成功したルームの ID（画面遷移トリガー。処理後は `null` にリセット）
 * @property isLoggedOut ログアウト完了の場合 `true`（ログイン画面遷移トリガー）
 */
data class RoomListUiState(
    val rooms: List<RoomSummary> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentUsername: String = "",
    val newRoomName: String = "",
    val joinedRoomId: String? = null,
    val isLoggedOut: Boolean = false,
)
