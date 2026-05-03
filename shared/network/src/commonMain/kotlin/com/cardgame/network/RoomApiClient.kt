package com.cardgame.network

import com.cardgame.core.AppConfig
import com.cardgame.domain.room.RoomException
import com.cardgame.domain.room.RoomSummary
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.serialization.Serializable

@Serializable
private data class CreateRoomRequest(val name: String)

/**
 * ルーム管理 REST API のクライアント。全エンドポイントは JWT 認証が必要。
 *
 * @param httpClient ContentNegotiation がインストールされた [HttpClient]
 */
class RoomApiClient(private val httpClient: HttpClient) {

    /**
     * GET /rooms でルーム一覧を取得する。
     *
     * @param token 認証用 JWT トークン
     * @return [RoomSummary] のリスト
     * @throws RoomException 通信エラーまたはサーバーエラーの場合
     */
    suspend fun getRooms(token: String): List<RoomSummary> {
        val response: HttpResponse = httpClient.get("${AppConfig.baseUrl}/rooms") {
            headers { append("Authorization", "Bearer $token") }
        }
        return when (response.status) {
            HttpStatusCode.OK -> response.body()
            else -> throw RoomException("ルーム一覧の取得に失敗しました（${response.status.value}）")
        }
    }

    /**
     * POST /rooms で新しいルームを作成する。
     *
     * @param name ルーム名（空白不可）
     * @param token 認証用 JWT トークン
     * @return 作成された [RoomSummary]
     * @throws RoomException 400（name 空白）またはサーバーエラーの場合
     */
    suspend fun createRoom(name: String, token: String): RoomSummary {
        val response: HttpResponse = httpClient.post("${AppConfig.baseUrl}/rooms") {
            headers { append("Authorization", "Bearer $token") }
            contentType(ContentType.Application.Json)
            setBody(CreateRoomRequest(name))
        }
        return when (response.status) {
            HttpStatusCode.Created -> response.body()
            HttpStatusCode.BadRequest -> throw RoomException("ルーム名を入力してください")
            else -> throw RoomException("ルームの作成に失敗しました（${response.status.value}）")
        }
    }

    /**
     * DELETE /rooms/{id} でルームを削除する。
     *
     * @param id 削除するルームの識別子
     * @param token 認証用 JWT トークン
     * @throws RoomException 403（権限不足）、404（未存在）またはサーバーエラーの場合
     */
    suspend fun deleteRoom(id: String, token: String) {
        val response: HttpResponse = httpClient.delete("${AppConfig.baseUrl}/rooms/$id") {
            headers { append("Authorization", "Bearer $token") }
        }
        when (response.status) {
            HttpStatusCode.NoContent -> return
            HttpStatusCode.Forbidden -> throw RoomException("このルームを削除する権限がありません")
            HttpStatusCode.NotFound -> throw RoomException("ルームが見つかりません")
            else -> throw RoomException("ルームの削除に失敗しました（${response.status.value}）")
        }
    }

    /**
     * POST /rooms/{id}/join でルームに参加する。
     *
     * @param id 参加するルームの識別子
     * @param token 認証用 JWT トークン
     * @throws RoomException 400（満員）、404（未存在）またはサーバーエラーの場合
     */
    suspend fun joinRoom(id: String, token: String) {
        val response: HttpResponse = httpClient.post("${AppConfig.baseUrl}/rooms/$id/join") {
            headers { append("Authorization", "Bearer $token") }
        }
        when (response.status) {
            HttpStatusCode.Created, HttpStatusCode.OK -> return
            HttpStatusCode.BadRequest -> throw RoomException("このルームは満員です")
            HttpStatusCode.NotFound -> throw RoomException("ルームが見つかりません")
            else -> throw RoomException("ルームへの参加に失敗しました（${response.status.value}）")
        }
    }
}
