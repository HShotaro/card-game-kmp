# Room List 画面（Android）

## 概要

参加可能なルームの一覧表示・新規ルーム作成・参加・削除（作成者のみ）を行うロビー画面。

## UiState

```kotlin
data class RoomListUiState(
    val rooms: List<RoomSummary> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentUserId: String = "",
)
```

## ViewModel

```kotlin
class RoomListViewModel(private val gameRepository: GameRepository) : ViewModel() {
    val uiState: StateFlow<RoomListUiState>
    fun loadRooms()
    fun createRoom(name: String)
    fun joinRoom(roomId: String)
    fun deleteRoom(roomId: String)
    fun logout()
}
```

## UI コンポーネント

| コンポーネント | 説明 |
|---|---|
| `LazyColumn` | ルーム一覧 |
| `RoomCard` | ルーム名・参加人数・ステータス・参加ボタン・削除ボタン（作成者のみ） |
| `TextField` + `Button` | ルーム名入力・作成ボタン |
| `TopAppBar` | タイトル + ログアウトボタン |
| `CircularProgressIndicator` | 読み込み中 |

## 画面遷移

- ルーム参加 → `navController.navigate("game/${roomId}")`
- ログアウト → `navController.navigate("login") { popUpTo(0) }`

## Pull-to-Refresh

`androidx.compose.material3.pullrefresh` で実装。
