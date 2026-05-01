# Web アーキテクチャ

## 技術スタック

| 技術 | 用途 |
|---|---|
| Compose Multiplatform for Web (Wasm) | UI（Android と共有） |
| Kotlin/Wasm | コンパイルターゲット |
| Ktor クライアント（JS エンジン） | HTTP / WebSocket |
| Koin | DI |

## ディレクトリ構成

```
composeApp/src/
├── commonMain/               # Android と共有する UI コンポーネント
│   └── kotlin/com/cardgame/
│       ├── screen/           # 画面（LoginScreen, RoomListScreen, GameScreen）
│       └── component/        # 共通 UI パーツ
└── wasmJsMain/
    ├── kotlin/com/cardgame/
    │   ├── main.kt           # エントリーポイント
    │   └── di/WebModule.kt   # Web 固有 Koin モジュール
    └── resources/
        ├── index.html        # SEO メタタグ・OGP・JSON-LD
        └── sitemap.xml
```

## Koin 初期化

```kotlin
// wasmJsMain/main.kt
fun main() {
    startKoin {
        modules(webModules())
    }
    CanvasBasedWindow("Card Game") {
        CardGameApp()
    }
}

fun webModules() = listOf(
    networkModule,
    repositoryModule,
    viewModelModule,
    module {
        single<Settings> { JsSettings() }
    }
)
```

## SEO 対策

Compose for Web（Wasm）はキャンバスレンダリングのため検索エンジンに内容が認識されない。以下で対処する。

### index.html

```html
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Card Game KMP — オンラインポーカー</title>
  <meta name="description" content="リアルタイムオンラインポーカー。Texas Hold'em をブラウザで楽しもう。">

  <!-- OGP -->
  <meta property="og:type"        content="website">
  <meta property="og:title"       content="Card Game KMP">
  <meta property="og:description" content="リアルタイムオンラインポーカー">
  <meta property="og:url"         content="https://cardgame.example.com">
  <meta property="og:image"       content="https://cardgame.example.com/ogp.png">

  <!-- 構造化データ（JSON-LD） -->
  <script type="application/ld+json">
  {
    "@context": "https://schema.org",
    "@type": "WebApplication",
    "name": "Card Game KMP",
    "description": "リアルタイムオンラインポーカー",
    "applicationCategory": "Game",
    "operatingSystem": "Web"
  }
  </script>
</head>
```

### URL 設計

| URL | 内容 |
|---|---|
| `/` | ランディングページ（静的 HTML）|
| `/login` | ログイン画面 |
| `/rooms` | ルーム一覧 |
| `/rooms/{id}` | ゲーム画面 |

- `#hash` ではなく `/path` 形式を使用
- ランディングページ（`/`）は純粋な HTML/CSS で提供し、クローラーが確実に読める状態にする

### sitemap.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
  <url><loc>https://cardgame.example.com/</loc></url>
  <url><loc>https://cardgame.example.com/login</loc></url>
  <url><loc>https://cardgame.example.com/rooms</loc></url>
</urlset>
```

## ビルド・デプロイ

```bash
# 開発サーバー
make web

# 本番ビルド（composeApp/build/dist/wasmJs/productionExecutable/）
make web-build
```

本番ビルド出力を静的ホスティング（Vercel / Netlify / Cloudflare Pages）に配置する。
