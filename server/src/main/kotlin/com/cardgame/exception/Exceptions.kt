package com.cardgame.exception

/** JWT なし・無効・認証情報不一致の場合にスローする。 */
class AuthenticationException(message: String = "Unauthorized") : Exception(message)

/** リソースの重複（username 重複など）の場合にスローする。 */
class ConflictException(message: String) : Exception(message)

/** リソースが存在しない場合にスローする。 */
class NotFoundException(message: String) : Exception(message)

/** リソースへの操作権限がない場合にスローする。 */
class ForbiddenException(message: String) : Exception(message)

/** リクエストの入力値が不正な場合にスローする。 */
class BadRequestException(message: String) : Exception(message)
