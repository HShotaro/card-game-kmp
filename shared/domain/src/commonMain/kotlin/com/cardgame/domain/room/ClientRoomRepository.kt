package com.cardgame.domain.room

/**
 * クライアント向けルームリポジトリインターフェース。
 * REST 操作のみを公開する。
 * `shared:data` モジュールの `RoomRepositoryImpl` が実装する。
 */
interface ClientRoomRepository {

    /**
     * GET /rooms でルーム一覧を取得する。
     *
     * @return [RoomSummary] のリスト
     */
    suspend fun getRooms(): List<RoomSummary>

    /**
     * POST /rooms で新しいルームを作成する。
     *
     * @param name ルーム名（空白不可）
     * @return 作成された [RoomSummary]
     * @throws IllegalArgumentException name が空白の場合
     */
    suspend fun createRoom(name: String): RoomSummary

    /**
     * DELETE /rooms/{id} でルームを削除する。
     *
     * @param id 削除するルームの識別子
     * @throws RoomException 権限不足（403）またはルームが存在しない（404）場合
     */
    suspend fun deleteRoom(id: String)

    /**
     * POST /rooms/{id}/join でルームに参加する。
     * 同一ユーザーが再度参加しても冪等に成功する。
     *
     * @param id 参加するルームの識別子
     * @throws RoomException 満員（400）またはルームが存在しない（404）場合
     */
    suspend fun joinRoom(id: String)
}

/** ルーム操作で発生するエラー。 */
class RoomException(message: String) : Exception(message)
