package com.cardgame.data

import com.cardgame.domain.auth.TokenStorage
import com.cardgame.domain.room.ClientRoomRepository
import com.cardgame.domain.room.RoomSummary
import com.cardgame.network.RoomApiClient

/**
 * [ClientRoomRepository] の実装。ルーム操作を [RoomApiClient] に委譲する。
 * JWT トークンは [TokenStorage] から取得する。
 *
 * @param apiClient ルーム REST API クライアント
 * @param tokenStorage JWT トークンを保持するストレージ
 */
class RoomRepositoryImpl(
    private val apiClient: RoomApiClient,
    private val tokenStorage: TokenStorage,
) : ClientRoomRepository {

    private fun requireToken(): String =
        tokenStorage.getToken() ?: error("認証トークンがありません")

    /**
     * GET /rooms でルーム一覧を取得する。
     *
     * @return [RoomSummary] のリスト
     */
    override suspend fun getRooms(): List<RoomSummary> =
        apiClient.getRooms(requireToken())

    /**
     * POST /rooms で新しいルームを作成する。
     *
     * @param name ルーム名（空白不可）
     * @return 作成された [RoomSummary]
     */
    override suspend fun createRoom(name: String): RoomSummary =
        apiClient.createRoom(name, requireToken())

    /**
     * DELETE /rooms/{id} でルームを削除する。
     *
     * @param id 削除するルームの識別子
     */
    override suspend fun deleteRoom(id: String) =
        apiClient.deleteRoom(id, requireToken())

    /**
     * POST /rooms/{id}/join でルームに参加する。
     *
     * @param id 参加するルームの識別子
     */
    override suspend fun joinRoom(id: String) =
        apiClient.joinRoom(id, requireToken())
}
