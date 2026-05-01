# iOS コードレビュー観点

## HSMacro パターン

- [ ] iOS ViewModel が `@KmpObservableViewModel` を付与した `ObservableObject` クラスとして定義されているか
- [ ] `@KmpForwardAll` を使って KMP の `ViewModelInterface` に準拠しているか
- [ ] KMP 側の `ViewModelInterface` が `:shared:ui-model` に定義されているか
- [ ] `@MainActor` が ViewModel クラスと extension の両方に付与されているか

```swift
// ✅ 正しいパターン
@KmpObservableViewModel
@MainActor
class IosPokerGameViewModel: ObservableObject {}

@KmpForwardAll
extension IosPokerGameViewModel: @MainActor PokerGameViewModelInterface {
    func connect(roomId: String)
}
```

## SwiftUI ライフサイクル

- [ ] ViewModel の接続・切断が `onAppear` / `onDisappear` で管理されているか
- [ ] `@StateObject` で ViewModel を保持しているか（`@ObservedObject` は ViewModel の所有に使わない）
- [ ] WebSocket 接続が画面離脱時に確実に `disconnect()` されているか

## Swift 6 Concurrency

- [ ] KMP の型を Swift に渡す際に `Sendable` 準拠が確認されているか
- [ ] `Task { @MainActor in }` のパターンで UI 更新をメインスレッドで行っているか
- [ ] `@nonisolated` を不必要に使用していないか

## ナビゲーション

- [ ] 画面遷移が `AppDestination` enum と `NavigationStack` のパス方式で管理されているか（`NavigationLink(destination:)` の直接使用を避ける）
- [ ] `path.append(AppDestination.xxx)` の形式で遷移しているか
- [ ] ログアウト時に `path.removeAll()` でスタックをクリアしているか

## SwiftUI_Utility 活用

- [ ] 共通 UI パーツ（ボタン、カードコンポーネント等）が `SwiftUI_Utility` の既存コンポーネントを活用しているか
- [ ] スワイプ削除などインタラクションに `SwiftUI_Utility` のユーティリティを使用しているか

## Swift コーディング規約

- [ ] `!` による強制アンラップがないか（`guard let` / `if let` / `?? default` を使用）
- [ ] `guard` を使って早期 return でネストを浅くしているか
- [ ] `View` が 300 行を超えていないか（超える場合はサブビューに分割）
- [ ] ファイル構成が `View/Screen/`, `View/Component/`, `ViewModel/` の規約に従っているか
