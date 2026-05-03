package com.cardgame.uimodel.room

import kotlinx.coroutines.flow.StateFlow

/**
 * ルーム一覧 ViewModel の iOS Interop 用インターフェース。
 * Android / Web は [RoomListViewModel] を直接利用する。
 */
interface RoomListViewModelInterface {

    /** 現在の UI 状態 */
    val uiState: StateFlow<RoomListUiState>

    /**
     * ルーム一覧をサーバーから取得する。画面表示時・Pull-to-Refresh 時に呼び出す。
     */
    fun load()

    /**
     * ルーム作成フォームの入力値を更新する。
     *
     * @param value 入力されたルーム名
     */
    fun onRoomNameChange(value: String)

    /**
     * 入力中のルーム名でルームを作成する。成功後に一覧を再取得する。
     * [RoomListUiState.newRoomName] が空白の場合は何もしない。
     */
    fun createRoom()

    /**
     * 指定ルームを削除する。成功後に一覧を再取得する。
     *
     * @param id 削除するルームの識別子
     */
    fun deleteRoom(id: String)

    /**
     * 指定ルームに参加する。
     * 成功時は [RoomListUiState.joinedRoomId] を設定し、画面遷移をトリガーする。
     *
     * @param id 参加するルームの識別子
     */
    fun joinRoom(id: String)

    /**
     * [RoomListUiState.joinedRoomId] をリセットする。画面遷移処理後に呼び出す。
     */
    fun onJoinedRoomHandled()

    /**
     * ログアウト処理を実行する。
     * トークン・ユーザー名を削除し、[RoomListUiState.isLoggedOut] を `true` に設定する。
     */
    fun logout()
}
