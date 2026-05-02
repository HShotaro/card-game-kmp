# プラットフォーム サービスインターフェース

サーバー実装が満たすべきサービス・リポジトリの契約定義。  
実装コードは `docs/server/auth/` および `docs/server/room/` を参照。

---

## AuthService

```kotlin
interface AuthService {

    /**
     * ユーザーを新規登録し JWT トークンを返す。
     *
     * @param username ユーザー名（1〜20文字）
     * @param password パスワード（6文字以上）
     * @return 生成した JWT トークン文字列
     * @throws ConflictException username が既に存在する場合
     * @throws BadRequestException username または password がバリデーション違反の場合
     */
    suspend fun register(username: String, password: String): String

    /**
     * ユーザー名とパスワードでログイン認証を行い JWT トークンを返す。
     *
     * @param username ユーザー名
     * @param password パスワード
     * @return 生成した JWT トークン文字列
     * @throws AuthenticationException username または password が一致しない場合
     */
    suspend fun login(username: String, password: String): String
}
```

**バリデーション条件:**
- `username`: 1〜20文字、重複不可
- `password`: 6文字以上

---

## AuthRepository

```kotlin
interface AuthRepository {

    /**
     * ユーザー名でユーザーを検索する。
     *
     * @param username 検索するユーザー名
     * @return 見つかった [User]、存在しない場合は `null`
     */
    suspend fun findByUsername(username: String): User?

    /**
     * ユーザーを永続化する。
     *
     * @param user 保存するユーザーエンティティ
     * @return 保存後の [User]
     */
    suspend fun save(user: User): User

    /**
     * 指定した username が既に存在するか確認する。
     *
     * @param username 確認するユーザー名
     * @return 存在する場合 `true`
     */
    suspend fun existsByUsername(username: String): Boolean
}
```

---

## RoomService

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

## RoomRepository

```kotlin
interface RoomRepository {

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
     * @return 見つかった [Room]、存在しない場合は `null`
     */
    suspend fun findById(id: String): Room?

    /**
     * ルームを永続化する。
     *
     * @param room 保存するルームエンティティ
     * @return 保存後の [Room]
     */
    suspend fun save(room: Room): Room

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
