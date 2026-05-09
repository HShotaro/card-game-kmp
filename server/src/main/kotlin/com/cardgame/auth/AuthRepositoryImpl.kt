package com.cardgame.auth

import com.cardgame.database.Users
import com.cardgame.domain.auth.ServerAuthRepository
import com.cardgame.domain.auth.User
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

/**
 * [ServerAuthRepository] の Exposed + PostgreSQL 実装。
 */
class AuthRepositoryImpl : ServerAuthRepository {

    override suspend fun findById(id: String): User? =
        newSuspendedTransaction {
            Users.selectAll()
                .where { Users.id eq id }
                .singleOrNull()
                ?.let { row ->
                    User(
                        id       = row[Users.id],
                        username = row[Users.username],
                        password = row[Users.password],
                        role     = row[Users.role],
                    )
                }
        }

    override suspend fun findByUsername(username: String): User? =
        newSuspendedTransaction {
            Users.selectAll()
                .where { Users.username eq username }
                .singleOrNull()
                ?.let { row ->
                    User(
                        id       = row[Users.id],
                        username = row[Users.username],
                        password = row[Users.password],
                        role     = row[Users.role],
                    )
                }
        }

    override suspend fun save(user: User): User =
        newSuspendedTransaction {
            Users.insert {
                it[id]       = user.id
                it[username] = user.username
                it[password] = user.password
                it[role]     = user.role
            }
            user
        }
}
