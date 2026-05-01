# Android アーキテクチャ

## 技術スタック

| 技術 | 用途 |
|---|---|
| Compose Multiplatform | UI（Android + Web で共有） |
| Navigation Compose | 画面遷移 |
| Koin Android | DI（`KoinApplication`） |
| Coil 3 | 画像読み込み |
| OkHttp | Ktor クライアントエンジン |

## ディレクトリ構成

```
composeApp/src/androidMain/kotlin/com/cardgame/
├── MainActivity.kt          # setContent { CardGameApp() }
├── App.kt                   # KoinApplication + NavHost
└── di/
    └── AndroidModule.kt     # Android固有 Koin モジュール
```

## Koin 初期化

```kotlin
// MainActivity.kt
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startKoin {
            androidContext(this@MainActivity)
            modules(androidModules())
        }
        setContent { CardGameApp() }
    }
}
```

```kotlin
// di/AndroidModule.kt
fun androidModules() = listOf(
    networkModule,
    repositoryModule,
    viewModelModule,
    module {
        single<Settings> { PreferencesSettings(get<Context>().getSharedPreferences("prefs", 0)) }
    }
)
```

## ナビゲーション

```kotlin
sealed class AppDestination {
    object Login     : AppDestination()
    object RoomList  : AppDestination()
    data class Game(val roomId: String) : AppDestination()
}
```

```kotlin
@Composable
fun CardGameApp() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = "login") {
        composable("login")          { LoginScreen(navController) }
        composable("rooms")          { RoomListScreen(navController) }
        composable("game/{roomId}")  { backStack ->
            GameScreen(navController, backStack.arguments?.getString("roomId") ?: "")
        }
    }
}
```

## UI テスト

Compose UI Test（`@AndroidComposeUiTest`）で各画面のゴールデンパステストを実装。詳細は各 feature ドキュメント参照。
