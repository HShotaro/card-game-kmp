# ルーム管理モジュール

インターフェース契約: [`docs/requirement/platform/interfaces.md`](../../requirement/platform/interfaces.md)

## 構成ファイル

```
server/src/main/kotlin/com/cardgame/room/
├── RoomRoute.kt        # GET/POST/DELETE /rooms, POST /rooms/{id}/join
├── RoomService.kt      # ルーム CRUD・参加ロジック
├── RoomRepository.kt   # rooms テーブルへのアクセス
└── RoomModule.kt       # Koin モジュール定義
```

## Koin モジュール

```kotlin
val roomModule = module {
    single<RoomRepository> { RoomRepositoryImpl() }
    single { RoomService(get()) }
}
```

## RoomService

```kotlin
class RoomService(private val repository: RoomRepository) {

    suspend fun getRooms(): List<RoomSummary> = repository.findAll()

    suspend fun createRoom(name: String, createdBy: String): RoomSummary {
        if (name.isBlank()) throw BadRequestException("Room name cannot be blank")
        val room = Room(id = UUID.randomUUID().toString(), name = name, createdBy = createdBy)
        return repository.save(room).toSummary()
    }

    suspend fun deleteRoom(id: String, requestUserId: String) {
        val room = repository.findById(id) ?: throw NotFoundException("Room not found")
        if (room.createdBy != requestUserId) throw ForbiddenException("Only creator can delete")
        repository.delete(id)
    }

    suspend fun joinRoom(roomId: String, userId: String) {
        val room = repository.findById(roomId) ?: throw NotFoundException("Room not found")
        if (room.playerCount >= 10) throw BadRequestException("Room is full")
        repository.addPlayer(roomId, userId)
    }
}
```

## ルート定義

```kotlin
// room/RoomRoute.kt
fun Route.roomRoutes(service: RoomService) {
    authenticate("auth-jwt") {
        get("/rooms") {
            call.respond(service.getRooms())
        }
        post("/rooms") {
            val userId = call.principal<JWTPrincipal>()!!.subject
            val req = call.receive<CreateRoomRequest>()
            call.respond(HttpStatusCode.Created, service.createRoom(req.name, userId))
        }
        delete("/rooms/{id}") {
            val userId = call.principal<JWTPrincipal>()!!.subject
            service.deleteRoom(call.parameters["id"]!!, userId)
            call.respond(HttpStatusCode.NoContent)
        }
        post("/rooms/{id}/join") {
            val userId = call.principal<JWTPrincipal>()!!.subject
            service.joinRoom(call.parameters["id"]!!, userId)
            call.respond(HttpStatusCode.Created)
        }
    }
}
```
