package com.cardgame.domain.room

/**
 * ルームリポジトリインターフェース（サーバー側）。
 * rooms テーブルへのアクセスを抽象化する。
 * `server` モジュールの `RoomRepositoryImpl` が Exposed で実装する。
 *
 * 読み取りは [RoomSummary]（createdBy = username）で返す。
 * 権限チェック用に [findCreatedByUserId] で userId を別途取得する。
 */
interface ServerRoomRepository {

    /**
     * 全ルームを取得する。
     *
     * @return [RoomSummary] のリスト
     */
    suspend fun findAll(): List<RoomSummary>

    /**
     * 指定 id のルームを取得する。
     *
     * @param id ルームの識別子
     * @return 見つかった [RoomSummary]、存在しない場合は `null`
     */
    suspend fun findById(id: String): RoomSummary?

    /**
     * 指定 id のルームを作成した userId（UUID）を返す。権限チェック用。
     *
     * @param id ルームの識別子
     * @return 作成者の userId、ルームが存在しない場合は `null`
     */
    suspend fun findCreatedByUserId(id: String): String?

    /**
     * ルームを永続化する。
     *
     * @param id ルームの一意識別子
     * @param name ルーム名
     * @param createdByUserId 作成者の userId（DB の FK 用）
     * @param createdByUsername 作成者のユーザー名（API レスポンス用）
     * @return 保存後の [RoomSummary]
     */
    suspend fun create(
        id: String,
        name: String,
        createdByUserId: String,
        createdByUsername: String,
    ): RoomSummary

    /**
     * 指定 id のルームを削除する。
     *
     * @param id 削除するルームの識別子
     */
    suspend fun delete(id: String)

    /**
     * ルームの参加人数を指定値に設定する。
     * WebSocket 接続/切断時に実際の接続数で同期するために使用する。
     *
     * @param roomId 対象ルームの識別子
     * @param count 設定する参加人数
     */
    suspend fun setPlayerCount(roomId: String, count: Int)

    /**
     * ルームの現在の参加人数を返す。参加上限チェック（最大10人）に使用する。
     *
     * @param roomId 対象ルームの識別子
     * @return 現在の参加人数
     */
    suspend fun getPlayerCount(roomId: String): Int
}
