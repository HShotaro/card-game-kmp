package com.cardgame.uimodel.room

import com.cardgame.domain.room.RoomSummary

/**
 * ルーム一覧画面の UI 状態。
 * 画面遷移は [com.cardgame.uimodel.navigation.AppNavigator] が管理するため、この状態には含まない。
 *
 * @property rooms 取得済みのルーム一覧
 * @property isLoading データ取得中または操作中の場合 `true`
 * @property error エラーメッセージ（`null` = エラーなし）
 * @property currentUsername ログイン中のユーザー名（削除ボタン表示制御に使用）
 * @property newRoomName ルーム作成フォームの入力値
 */
data class RoomListUiState(
    val rooms: List<RoomSummary> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentUsername: String = "",
    val newRoomName: String = "",
)
