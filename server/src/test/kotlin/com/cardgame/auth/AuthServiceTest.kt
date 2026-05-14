package com.cardgame.auth

import com.cardgame.domain.auth.ServerAuthRepository
import com.cardgame.domain.auth.User
import com.cardgame.exception.AuthenticationException
import com.cardgame.exception.ConflictException
import kotlinx.coroutines.test.runTest
import kotlin.test.*

// ─── Fake ──────────────────────────────────────────────────────────────────

private class FakeAuthRepository() : ServerAuthRepository {
    private val store = mutableMapOf<String, User>()

    override suspend fun findById(id: String): User? = store.values.find { it.id == id }
    override suspend fun findByUsername(username: String): User? = store[username]
    override suspend fun save(user: User): User { store[user.username] = user; return user }
}

// ─── Tests ─────────────────────────────────────────────────────────────────

/**
 * [AuthService] のユニットテスト。
 *
 * **テスト観点:**
 * - 正常登録 → JWT 返却・ユーザーが保存される・デフォルトロールが NORMAL
 * - username 重複 → [com.cardgame.exception.ConflictException]
 * - バリデーション違反（username 空・長すぎ / password 短すぎ）→ [IllegalArgumentException]（Value Object）
 * - 正常ログイン → JWT 返却
 * - 誤パスワード / 未登録 username → [com.cardgame.exception.AuthenticationException]
 */
class AuthServiceTest {

    private lateinit var repository: FakeAuthRepository
    private lateinit var service: AuthService

    @BeforeTest
    fun setUp() {
        repository = FakeAuthRepository()
        service    = AuthService(repository)
    }

    // ── register ──────────────────────────────────────────────────────────

    @Test
    fun register_success_returnsToken() = runTest {
        val result = service.register("alice", "secret123")
        assertNotNull(result.token)
        assertEquals("alice", result.username)
        assertNotNull(result.id)
    }

    @Test
    fun register_duplicateUsername_throwsConflict() = runTest {
        service.register("alice", "secret123")
        assertFailsWith<ConflictException> {
            service.register("alice", "other123")
        }
    }

    // バリデーションは Username / RawPassword Value Object が担う → IllegalArgumentException
    @Test
    fun register_emptyUsername_throwsIllegalArgument() = runTest {
        assertFailsWith<IllegalArgumentException> {
            service.register("", "secret123")
        }
    }

    @Test
    fun register_usernameTooLong_throwsIllegalArgument() = runTest {
        assertFailsWith<IllegalArgumentException> {
            service.register("a".repeat(21), "secret123")
        }
    }

    @Test
    fun register_passwordTooShort_throwsIllegalArgument() = runTest {
        assertFailsWith<IllegalArgumentException> {
            service.register("alice", "ab")
        }
    }

    @Test
    fun register_defaultRoleIsNormal() = runTest {
        service.register("alice", "secret123")
        val user = repository.findByUsername("alice")
        assertEquals("NORMAL", user?.role)
    }

    // ── login ─────────────────────────────────────────────────────────────

    @Test
    fun login_success_returnsToken() = runTest {
        service.register("alice", "secret123")
        val token = service.login("alice", "secret123")
        assertNotNull(token)
    }

    @Test
    fun login_wrongPassword_throwsAuthentication() = runTest {
        service.register("alice", "secret123")
        assertFailsWith<AuthenticationException> {
            service.login("alice", "wrongpass")
        }
    }

    @Test
    fun login_unknownUsername_throwsAuthentication() = runTest {
        assertFailsWith<AuthenticationException> {
            service.login("nobody", "secret123")
        }
    }
}
