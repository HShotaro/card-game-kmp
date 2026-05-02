# KMP Shared コードレビュー観点

## KMP 互換性（commonMain）

- [ ] `commonMain` に Android / iOS / JVM 固有の import が含まれていないか
  - NG: `import android.*`, `import platform.*`, `import java.*`
- [ ] `expect/actual` の使い分けが正しいか
  - プラットフォーム差異がある場合のみ `expect/actual` を使用
  - 共通実装できるものは `commonMain` に直接書く
- [ ] `@Serializable` アノテーションが必要なクラスに付与されているか（KMP で JSON シリアライズするクラス全般）

## shared:domain

- [ ] ゲームロジック（`HandEvaluator`, ポジション計算等）がプラットフォーム非依存か
- [ ] `Card`, `GameState`, `PlayerState` などの DTO が `@Serializable` かつ immutable（`val` のみ）か
- [ ] `WsMessage` のシリアライズ形式が `docs/requirement/games/texas_holdem/api_spec.md` のメッセージフォーマットと一致しているか
- [ ] サーバーと共有するモデルに不要なフィールドが追加されていないか

## shared:network

- [ ] `createHttpClient()` の `expect/actual` が全プラットフォーム（android/ios/wasmJs）に実装されているか
- [ ] `WsClient.connect()` が `Flow<WsMessage>` を返しているか
- [ ] 再接続ロジック（retryWhen）が無限ループしないよう試行回数の上限が設定されているか
- [ ] 認証トークンが Authorization ヘッダーまたはクエリパラメータで適切に送信されているか

## shared:ui-model（ViewModel）

- [ ] `ViewModel` を継承しているか（`androidx.lifecycle.ViewModel`）
- [ ] UI 状態が `StateFlow<UiState>` で公開されているか（`MutableStateFlow` を直接公開していないか）
- [ ] `UiState` が `data class` で定義されているか（入力値・バリデーション・通信状態をすべて保持する形式。`sealed class` は使用しない）
- [ ] `viewModelScope.launch` を使用しているか（`GlobalScope` は使用禁止）
- [ ] UI を直接操作するコード（`Toast`, `Log.d` 等）が ViewModel に含まれていないか
- [ ] ViewModelInterface が定義されており、iOS Interop 用のメソッドシグネチャが含まれているか

## Koin DI

- [ ] `single<Interface> { Implementation() }` の形式で interface に対してバインドしているか
- [ ] ViewModel は `viewModel { XxxViewModel(get()) }` で登録されているか
- [ ] `platformModule` で各プラットフォーム固有の依存（`Settings`, エンジン等）を提供しているか

## コルーチン

- [ ] `suspend fun` が `viewModelScope` または適切なスコープで呼ばれているか
- [ ] `Flow` の `collect` が `lifecycleScope` または `viewModelScope` で行われているか（メモリリーク防止）
- [ ] `Dispatchers.Main` / `Dispatchers.IO` の使い分けが適切か
