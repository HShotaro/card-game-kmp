package com.cardgame.room

import com.cardgame.domain.room.RoomName
import com.cardgame.domain.room.RoomSummary
import com.cardgame.domain.room.ServerRoomRepository
import com.cardgame.exception.ForbiddenException
import com.cardgame.exception.NotFoundException
import java.util.UUID

/**
 * ルーム管理サービス。CRUD とルーム参加を担当する。
 * 入力値のドメインルール（ルーム名が空でないこと等）は [RoomName] が強制する。
 *
 * @param repository ルームリポジトリ
 */
class RoomService(private val repository: ServerRoomRepository) {

    /**
     * 全ルームの一覧を返す。
     *
     * @return [RoomSummary] のリスト（空の場合は空リスト）
     */
    suspend fun getRooms(): List<RoomSummary> = repository.findAll()

    /**
     * 新しいルームを作成する。
     *
     * @param name ルーム名（空白不可）
     * @param createdByUserId 作成者の userId（JWT subject）
     * @param createdByUsername 作成者のユーザー名（JWT username クレーム）
     * @return 作成された [RoomSummary]
     * @throws IllegalArgumentException name が空白の場合（[RoomName] がスロー）
     */
    suspend fun createRoom(
        name: String,
        createdByUserId: String,
        createdByUsername: String,
    ): RoomSummary {
        val validName = RoomName.of(name)
        return repository.create(
            id                = UUID.randomUUID().toString(),
            name              = validName.value,
            createdByUserId   = createdByUserId,
            createdByUsername = createdByUsername,
        )
    }

    /**
     * ルームを削除する。ADMIN は全ルームを削除可能。NORMAL は作成者（userId 一致）のみ。
     *
     * @param id 削除するルームの識別子
     * @param requestUserId 削除を要求するユーザーの userId（JWT subject）
     * @param isAdmin ADMIN 権限を持つ場合 `true`
     * @throws NotFoundException id に対応するルームが存在しない場合
     * @throws ForbiddenException NORMAL ユーザーが作成者以外のルームを削除しようとした場合
     */
    suspend fun deleteRoom(id: String, requestUserId: String, isAdmin: Boolean) {
        val createdByUserId = repository.findCreatedByUserId(id)
            ?: throw NotFoundException("Room not found: $id")
        if (!isAdmin && createdByUserId != requestUserId)
            throw ForbiddenException("Only the creator or admin can delete this room")
        repository.delete(id)
    }

    /**
     * ルームに参加する。既に上限（10人）に達している場合はエラー。
     *
     * @param roomId 参加するルームの識別子
     * @param userId 参加するユーザーの userId
     * @throws NotFoundException roomId に対応するルームが存在しない場合
     * @throws IllegalArgumentException 参加人数が上限（10人）を超える場合
     */
    suspend fun joinRoom(roomId: String, userId: String) {
        repository.findById(roomId) ?: throw NotFoundException("Room not found: $roomId")
        val count = repository.getPlayerCount(roomId)
        require(count < 10) { "Room is full (max 10 players)" }
        // playerCount は WebSocket 接続/切断時に syncPlayerCount で同期するため、ここでは変更しない
    }

    /**
     * WebSocket の実際の接続数で rooms.player_count を同期する。
     * 接続時・切断時に呼び出す。
     *
     * @param roomId 対象ルームの識別子
     * @param count 現在の WebSocket 接続数
     */
    suspend fun syncPlayerCount(roomId: String, count: Int) {
        repository.setPlayerCount(roomId, count)
    }
}
