# 認証モジュール 設計方針

実装: `server/src/main/kotlin/com/cardgame/auth/`

## 構成ファイル

```
server/src/main/kotlin/com/cardgame/auth/
├── AuthRoute.kt        # POST /auth/register, /auth/login
├── AuthService.kt      # 登録・認証ロジック
├── AuthRepositoryImpl.kt # users テーブルアクセス
└── AuthModule.kt       # Koin モジュール
```

## 設計方針

- バリデーション（username 文字数・password 最低文字数）は `shared:domain` の Value Object（`Username`, `RawPassword`）が担当し、Service は呼び出すだけ
- パスワードは BCrypt でハッシュ化して DB に保存。平文は永続化しない
- JWT は `JwtUtil.generate(userId, username, role)` で生成。subject に userId、カスタムクレームに username・role を含める
- 認証失敗は "Invalid credentials" に統一（username 存在有無を公開しない）
- ADMIN ロールは DB を直接更新して付与する。API 経由での取得は不可
- `StatusPages` が `IllegalArgumentException` → 400、`ConflictException` → 409、`AuthenticationException` → 401 に変換する

## Koin

```kotlin
val authModule = module {
    single<ServerAuthRepository> { AuthRepositoryImpl() }
    single { AuthService(get()) }
}
```
