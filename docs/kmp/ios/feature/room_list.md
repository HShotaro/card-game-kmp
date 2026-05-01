# Room List 画面（iOS）

## 概要

参加可能なルームの一覧表示・新規ルーム作成・参加・削除（作成者のみ）を行うロビー画面。

## ViewModel

```swift
// ViewModel/IosRoomListViewModel.swift
@KmpObservableViewModel
@MainActor
class IosRoomListViewModel: ObservableObject {}

@KmpForwardAll
extension IosRoomListViewModel: @MainActor RoomListViewModelInterface {
    func loadRooms()
    func createRoom(name: String)
    func joinRoom(roomId: String)
    func deleteRoom(roomId: String)
    func logout()
}
```

## KMP 側インターフェース

```kotlin
interface RoomListViewModelInterface {
    val uiState: StateFlow<RoomListUiState>
    fun loadRooms()
    fun createRoom(name: String)
    fun joinRoom(roomId: String)
    fun deleteRoom(roomId: String)
    fun logout()
}
```

## UI

```swift
// View/Screen/RoomListScreen.swift
struct RoomListScreen: View {
    @StateObject private var viewModel = IosRoomListViewModel()
    @State private var newRoomName = ""

    var body: some View {
        NavigationStack {
            List(viewModel.uiState.rooms, id: \.id) { room in
                RoomRow(room: room,
                        currentUserId: viewModel.uiState.currentUserId,
                        onJoin: { viewModel.joinRoom(roomId: room.id) },
                        onDelete: { viewModel.deleteRoom(roomId: room.id) })
            }
            .refreshable { viewModel.loadRooms() }
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("ログアウト") { viewModel.logout() }
                }
            }
        }
    }
}
```

## 画面遷移

```swift
path.append(AppDestination.game(roomId: roomId))
```

## SwiftUI_Utility 活用

- `RoomRow` のスワイプ削除に `SwipeAction`（SwiftUI_Utility）を活用
