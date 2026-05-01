# Android コードレビュー観点

## Compose ベストプラクティス

- [ ] `remember {}` と `derivedStateOf {}` の使い分けが適切か
  - 計算コストが高い値の再計算に `derivedStateOf` を使用しているか
- [ ] `LazyColumn` / `LazyRow` のアイテムに適切な `key` が設定されているか
- [ ] Composable 関数にビジネスロジックが直接書かれていないか（ViewModel に移動）
- [ ] `@Preview` が主要コンポーネントに付与されているか

## 状態管理

- [ ] `collectAsStateWithLifecycle()` を使用しているか（`collectAsState()` は Lifecycle を考慮しないため非推奨）
- [ ] `uiState` の `sealed class` の全ケースが `when` で網羅されているか
- [ ] `MutableState` の不必要な `by remember` がないか（ViewModel の StateFlow で管理すべきもの）

## Koin DI

- [ ] ViewModel の取得に `koinViewModel()` を使用しているか
- [ ] `get()` / `inject()` の使い分けが適切か（Composable では `koinViewModel()`）

## ナビゲーション

- [ ] `NavController` が Composable 関数の引数として渡されているか（内部で `rememberNavController()` を呼ばない）
- [ ] `popUpTo` でバックスタックの制御が適切に行われているか
  - 例: ログイン成功後に `popUpTo("login") { inclusive = true }`
- [ ] 深いネストを避けるため `NavHost` がトップレベルの `App()` で定義されているか

## ライフサイクル

- [ ] WebSocket 接続・切断が `LaunchedEffect` / `DisposableEffect` で管理されているか
- [ ] `LaunchedEffect` のキーが適切か（`roomId` など、変化したら再実行すべきキー）
- [ ] `DisposableEffect` の `onDispose` で必要なクリーンアップが行われているか

## パフォーマンス

- [ ] 不必要な recomposition が発生していないか（`remember` でラムダをキャプチャする等）
- [ ] 画像読み込みに Coil3 を使用しているか（`AsyncImage`）
- [ ] `Modifier.fillMaxSize()` などが過剰に使用されていないか
