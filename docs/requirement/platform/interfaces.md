# プラットフォーム サービスインターフェース

サーバー実装が満たすべきサービス・リポジトリの契約定義。  
実装コードは `docs/server/auth/` および `docs/server/room/` を参照。

---

## AuthService

```kotlin
interface AuthService {
    /**
     * ユーザー新規登録。
     * @throws ConflictException username が既に存在する場合
     * @throws BadRequestException username/password がバリデーション違反の場合
     * @return 生成した JWT トークン
     */
    suspend fun register(username: String, password: String): String

    /**
     * ログイン認証。
     * @throws AuthenticationException username/password が一致しない場合
     * @return 生成した JWT トークン
     */
    suspend fun login(username: String, password: String): String
}
```

**バリデーション条件:**
- `username`: 1〜20文字、英数字・アンダースコアのみ
- `password`: 6文字以上

---

## AuthRepository

```kotlin
interface AuthRepository {
    suspend fun findByUsername(username: String): User?
    suspend fun save(user: User): User
    suspend fun existsByUsername(username: String): Boolean
}
```

---

## RoomService

```kotlin
interface RoomService {
    /**
     * 全ルーム一覧を返す。
     */
    suspend fun getRooms(): List<RoomSummary>

    /**
     * 新規ルームを作成する。
     * @throws BadRequestException name が空の場合
     */
    suspend fun createRoom(name: String, createdBy: String): RoomSummary

    /**
     * ルームを削除する。
     * @throws NotFoundException ルームが存在しない場合
     * @throws ForbiddenException 作成者以外が削除しようとした場合
     */
    suspend fun deleteRoom(id: String, requestUserId: String)

    /**
     * ルームに参加する（冪等: 既に参加済みなら何もしない）。
     * @throws NotFoundException ルームが存在しない場合
     * @throws BadRequestException 参加人数が上限（10人）を超える場合
     */
    suspend fun joinRoom(roomId: String, userId: String)
}
```

---

## RoomRepository

```kotlin
interface RoomRepository {
    suspend fun findAll(): List<RoomSummary>
    suspend fun findById(id: String): Room?
    suspend fun save(room: Room): Room
    suspend fun delete(id: String)
    suspend fun addPlayer(roomId: String, userId: String)
    suspend fun getPlayerCount(roomId: String): Int
}
```
