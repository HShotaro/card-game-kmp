# Web コードレビュー観点

## Compose Multiplatform 共有互換性

- [ ] `commonMain` に置いた Composable が `wasmJsMain` でコンパイルエラーにならないか
  - Android 固有の API（`LocalContext`, `Toast`, `Modifier.pointerInput` 等）を使用していないか
- [ ] `expect/actual` でプラットフォーム差異を吸収しているか（必要な箇所のみ）
- [ ] フォント・リソースが `composeApp/src/commonMain/composeResources/` に配置されているか

## SEO 対策

- [ ] `composeApp/src/wasmJsMain/resources/index.html` に以下が設定されているか
  - `<meta name="description">` — ページ説明文
  - `<meta property="og:title">`, `og:description`, `og:url`, `og:image` — OGP
  - JSON-LD 構造化データ（WebApplication スキーマ）
- [ ] `sitemap.xml` が存在し、インデックス対象ページが列挙されているか
- [ ] `robots.txt` で認証必須ページ（`/login`, `/rooms` 等）が `Disallow` されているか
- [ ] URL が `#hash` 形式ではなく `/path` 形式になっているか（History API ベース）

## ブラウザ固有の考慮事項

- [ ] ページリロード時にトークンが `localStorage` から復元されているか
- [ ] WebSocket 接続がタブクローズ時に切断されているか（`beforeunload` またはライフサイクル）
- [ ] `localStorage` へのアクセスが SSR 環境（`typeof window === 'undefined'`）でエラーにならないか

## パフォーマンス

- [ ] 本番ビルド（`wasmJsBrowserDistribution`）のバンドルサイズが不必要に大きくないか
- [ ] 不要な依存が `wasmJsMain.dependencies` に含まれていないか
- [ ] 画像・アセットが適切に最適化されているか（WebP 推奨）

## アクセシビリティ（Compose for Web）

- [ ] ボタン・テキストフィールドにセマンティクスが設定されているか（`Modifier.semantics`）
- [ ] キーボード操作（Enter でフォーム送信など）が動作するか
