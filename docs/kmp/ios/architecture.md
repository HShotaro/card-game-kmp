# iOS アーキテクチャ

## 技術スタック

| 技術 | 用途 |
|---|---|
| SwiftUI | UI |
| KMP Shared.xcframework | ビジネスロジック・ViewModel |
| HSMacro（ローカル SPM） | `@KmpObservableViewModel` / `@KmpForwardAll` |
| SwiftUI_Utility（ローカル SPM） | 共通 UI ユーティリティ |
| Darwin（Ktor エンジン） | HTTP / WebSocket クライアント |

## ディレクトリ構成

```
iosApp/iosApp/
├── iOSApp.swift                  # @main エントリーポイント・Koin 初期化
├── View/
│   ├── Screen/                   # 画面単位（XxxScreen.swift）
│   └── Component/                # 複数画面共通の UI パーツ
├── Route/
│   └── AppDestination.swift      # NavigationStack のパス定義
├── ViewModel/                    # IosXxxViewModel（HSMacro で生成）
├── Util/                         # ユーティリティ・拡張
└── Data/                         # iOS 固有のデータ層
```

## Koin 初期化

```swift
// iOSApp.swift
@main
struct iOSApp: App {
    init() {
        KoinInitKt.doInitKoin()  // shared/core の KoinHelper
    }
    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
```

## HSMacro パターン

ViewModelInterface を KMP 側で定義し、iOS 側で HSMacro を使って SwiftUI と橋渡しする。

```swift
// ViewModel/IosPokerGameViewModel.swift
@KmpObservableViewModel
@MainActor
class IosPokerGameViewModel: ObservableObject {}

@KmpForwardAll
extension IosPokerGameViewModel: @MainActor PokerGameViewModelInterface {
    func connect(roomId: String)
    func sendAction(action: PlayerAction)
    func disconnect()
}
```

```swift
// 画面から利用
struct GameScreen: View {
    @StateObject private var viewModel = IosPokerGameViewModel()

    var body: some View {
        // viewModel.uiState を参照
    }
}
```

## ナビゲーション

```swift
// Route/AppDestination.swift
enum AppDestination: Hashable {
    case login
    case roomList
    case game(roomId: String)
}
```

```swift
// ContentView.swift
NavigationStack(path: $path) {
    LoginScreen()
        .navigationDestination(for: AppDestination.self) { destination in
            switch destination {
            case .roomList:       RoomListScreen()
            case .game(let id):  GameScreen(roomId: id)
            default:              EmptyView()
            }
        }
}
```

## Swift Package 依存

```swift
// Package.swift 相当（Xcode SPM 設定）
.package(path: "~/HSMacro")
.package(path: "~/SwiftUI_Utility")
```

## XCFramework ビルド

```bash
make ios-framework  # :shared を Shared.xcframework として書き出す
make open           # Xcode で開く
```

Xcode Build Phase に `make ios-embed` を追加し、ビルド時に自動で KMP フレームワークを組み込む。
