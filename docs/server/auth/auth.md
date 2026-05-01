# 認証モジュール

インターフェース契約: [`docs/requirement/platform/interfaces.md`](../../requirement/platform/interfaces.md)

## 構成ファイル

```
server/src/main/kotlin/com/cardgame/auth/
├── AuthRoute.kt        # POST /auth/register, /auth/login
├── AuthService.kt      # ユーザー登録・認証ロジック
├── AuthRepository.kt   # users テーブルへのアクセス
└── AuthModule.kt       # Koin モジュール定義
```

## Koin モジュール

```kotlin
val authModule = module {
    single<AuthRepository> { AuthRepositoryImpl() }
    single { AuthService(get()) }
}
```

## JWT 設定

```kotlin
// util/JwtUtil.kt
object JwtUtil {
    private val secret = System.getenv("JWT_SECRET") ?: error("JWT_SECRET is not set")
    private val issuer = "cardgame"
    private val audience = "cardgame-users"
    private val validityMs = 24 * 60 * 60 * 1000L  // 24時間

    fun generate(userId: String): String = JWT.create()
        .withIssuer(issuer)
        .withAudience(audience)
        .withSubject(userId)
        .withExpiresAt(Date(System.currentTimeMillis() + validityMs))
        .sign(Algorithm.HMAC256(secret))

    fun buildVerifier(): JWTVerifier = JWT.require(Algorithm.HMAC256(secret))
        .withIssuer(issuer)
        .withAudience(audience)
        .build()
}
```

```kotlin
// config/Security.kt
fun Application.configureSecurity() {
    install(Authentication) {
        jwt("auth-jwt") {
            verifier(JwtUtil.buildVerifier())
            validate { credential ->
                if (credential.payload.subject != null) JWTPrincipal(credential.payload) else null
            }
        }
    }
}
```

## AuthService

```kotlin
class AuthService(private val repository: AuthRepository) {

    suspend fun register(username: String, password: String): String {
        if (repository.findByUsername(username) != null)
            throw ConflictException("Username already exists")
        val userId = UUID.randomUUID().toString()
        val hashed = BCrypt.hashpw(password, BCrypt.gensalt())
        repository.save(User(id = userId, username = username, password = hashed))
        return JwtUtil.generate(userId)
    }

    suspend fun login(username: String, password: String): String {
        val user = repository.findByUsername(username)
            ?: throw AuthenticationException("Invalid credentials")
        if (!BCrypt.checkpw(password, user.password))
            throw AuthenticationException("Invalid credentials")
        return JwtUtil.generate(user.id)
    }
}
```

## ルート定義

```kotlin
// auth/AuthRoute.kt
fun Route.authRoutes(service: AuthService) {
    post("/auth/register") {
        val req = call.receive<AuthRequest>()
        val token = service.register(req.username, req.password)
        call.respond(HttpStatusCode.Created, TokenResponse(token))
    }
    post("/auth/login") {
        val req = call.receive<AuthRequest>()
        val token = service.login(req.username, req.password)
        call.respond(TokenResponse(token))
    }
}
```
