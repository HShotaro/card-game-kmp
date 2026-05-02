# ルーム管理インターフェース定義

---

## ドメインモデル

### RoomSummary（shared:domain）

```kotlin
/**
 * ルームの概要情報。一覧 API のレスポンスおよびクライアント UI で使用する。
 *
 * @property id ルームの一意識別子
 * @property name ルーム名
 * @property createdBy 作成者の userId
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
```

---

## サーバー側インターフェース（server）

実装コードは `docs/server/room/room.md` を参照。

### RoomService

```kotlin
interface RoomService {

    /**
     * 全ルームの一覧を返す。
     *
     * @return ルーム概要のリスト（空の場合は空リスト）
     */
    suspend fun getRooms(): List<RoomSummary>

    /**
     * 新しいルームを作成する。
     *
     * @param name ルーム名（空文字不可）
     * @param createdBy 作成者の userId
     * @return 作成されたルームの概要
     * @throws BadRequestException name が空文字の場合
     */
    suspend fun createRoom(name: String, createdBy: String): RoomSummary

    /**
     * ルームを削除する。削除できるのは作成者のみ。
     *
     * @param id 削除するルームの識別子
     * @param requestUserId 削除を要求するユーザーの userId
     * @throws NotFoundException id に対応するルームが存在しない場合
     * @throws ForbiddenException requestUserId がルーム作成者でない場合
     */
    suspend fun deleteRoom(id: String, requestUserId: String)

    /**
     * ルームに参加する。既に参加済みの場合は何もしない（冪等）。
     *
     * @param roomId 参加するルームの識別子
     * @param userId 参加するユーザーの識別子
     * @throws NotFoundException roomId に対応するルームが存在しない場合
     * @throws BadRequestException 参加人数が上限（10人）を超える場合
     */
    suspend fun joinRoom(roomId: String, userId: String)
}
```

---

### ServerRoomRepository

```kotlin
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
     * ルームを永続化する。
     *
     * @param room 保存するルームエンティティ
     * @return 保存後の [RoomSummary]
     */
    suspend fun save(room: RoomSummary): RoomSummary

    /**
     * 指定 id のルームを削除する。
     *
     * @param id 削除するルームの識別子
     */
    suspend fun delete(id: String)

    /**
     * ルームにプレイヤーを追加する。
     *
     * @param roomId 対象ルームの識別子
     * @param userId 追加するプレイヤーの userId
     */
    suspend fun addPlayer(roomId: String, userId: String)

    /**
     * ルームの現在の参加人数を返す。
     *
     * @param roomId 対象ルームの識別子
     * @return 現在の参加人数
     */
    suspend fun getPlayerCount(roomId: String): Int
}
```

---

## クライアント側インターフェース（shared:domain / shared:data / shared:ui-model）

### RoomRepository（shared:domain）

```kotlin
/**
 * クライアントがルーム管理 REST API と通信するためのリポジトリインターフェース。
 * `shared:data` モジュールの `RoomRepositoryImpl` が Ktor で実装する。
 */
interface RoomRepository {

    /**
     * GET /rooms でルーム一覧を取得する。
     *
     * @param token 認証用 JWT トークン
     * @return [RoomSummary] のリスト（空の場合は空リスト）
     * @throws RoomException ネットワークエラーの場合
     */
    suspend fun getRooms(token: String): List<RoomSummary>

    /**
     * POST /rooms でルームを作成する。
     *
     * @param name ルーム名（空文字不可）
     * @param token 認証用 JWT トークン
     * @return 作成された [RoomSummary]
     * @throws RoomException name が空文字（400）またはネットワークエラーの場合
     */
    suspend fun createRoom(name: String, token: String): RoomSummary

    /**
     * DELETE /rooms/{id} でルームを削除する。
     *
     * @param id 削除するルームの識別子
     * @param token 認証用 JWT トークン
     * @throws RoomException 権限なし（403）・不存在（404）・ネットワークエラーの場合
     */
    suspend fun deleteRoom(id: String, token: String)

    /**
     * POST /rooms/{id}/join でルームに参加する。
     *
     * @param roomId 参加するルームの識別子
     * @param token 認証用 JWT トークン
     * @throws RoomException 満員（400）・不存在（404）・ネットワークエラーの場合
     */
    suspend fun joinRoom(roomId: String, token: String)
}
```

---

### RoomListUiState / RoomListViewModelInterface（shared:ui-model）

```kotlin
/**
 * ルーム一覧画面の UI 状態。
 *
 * @property rooms 取得済みのルーム一覧
 * @property isLoading 読み込み中フラグ
 * @property error エラーメッセージ（null = エラーなし）
 * @property currentUserId ログイン中のユーザー ID（削除権限判定に使用）
 */
data class RoomListUiState(
    val rooms: List<RoomSummary> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentUserId: String = "",
)

/**
 * ルーム一覧 ViewModel の iOS Interop 用インターフェース。
 */
interface RoomListViewModelInterface {

    /** 現在の UI 状態 */
    val uiState: StateFlow<RoomListUiState>

    /**
     * ルーム一覧を取得して [RoomListUiState.rooms] を更新する。
     * 通信中は [RoomListUiState.isLoading] を `true` にする。
     */
    fun loadRooms()

    /**
     * ルームを作成し、成功後に一覧を再取得する。
     *
     * @param name ルーム名（空文字不可）
     */
    fun createRoom(name: String)

    /**
     * ルームに参加し、成功後にゲーム画面へ遷移する。
     *
     * @param roomId 参加するルームの識別子
     */
    fun joinRoom(roomId: String)

    /**
     * ルームを削除し、成功後に一覧を再取得する。作成者のみ呼び出し可能。
     *
     * @param roomId 削除するルームの識別子
     */
    fun deleteRoom(roomId: String)

    /**
     * ログアウトする。TokenStorage を全消去し、ログイン画面へ遷移する。
     */
    fun logout()
}

/**
 * ルーム一覧画面の ViewModel。
 *
 * @param roomRepository ルームリポジトリ
 * @param tokenStorage JWT・ユーザー名の永続化ストレージ
 */
class RoomListViewModel(
    private val roomRepository: RoomRepository,
    private val tokenStorage: TokenStorage,
) : ViewModel(), RoomListViewModelInterface
```
