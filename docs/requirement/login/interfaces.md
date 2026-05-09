# 認証インターフェース

## クライアント（shared:domain / shared:data / shared:ui-model）

| インターフェース | モジュール | ファイル |
|---|---|---|
| `ClientAuthRepository` | shared:domain | [ClientAuthRepository.kt](../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/auth/ClientAuthRepository.kt) |
| `TokenStorage` | shared:domain | [TokenStorage.kt](../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/auth/TokenStorage.kt) |
| `Username` (VO) | shared:domain | [Username.kt](../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/auth/Username.kt) |
| `RawPassword` (VO) | shared:domain | [RawPassword.kt](../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/auth/RawPassword.kt) |
| `AuthRepositoryImpl` | shared:data | [AuthRepositoryImpl.kt](../../../shared/data/src/commonMain/kotlin/com/cardgame/data/AuthRepositoryImpl.kt) |
| `TokenStorageImpl` | shared:data | [TokenStorageImpl.kt](../../../shared/data/src/commonMain/kotlin/com/cardgame/data/TokenStorageImpl.kt) |
| `LoginUiState` | shared:ui-model | [LoginUiState.kt](../../../shared/ui-model/src/commonMain/kotlin/com/cardgame/uimodel/login/LoginUiState.kt) |
| `LoginViewModelInterface` | shared:ui-model | [LoginViewModelInterface.kt](../../../shared/ui-model/src/commonMain/kotlin/com/cardgame/uimodel/login/LoginViewModelInterface.kt) |
| `LoginViewModel` | shared:ui-model | [LoginViewModel.kt](../../../shared/ui-model/src/commonMain/kotlin/com/cardgame/uimodel/login/LoginViewModel.kt) |

## サーバー（server / shared:domain）

| インターフェース | モジュール | ファイル |
|---|---|---|
| `ServerAuthRepository` | shared:domain | [ServerAuthRepository.kt](../../../shared/domain/src/commonMain/kotlin/com/cardgame/domain/auth/ServerAuthRepository.kt) |
| `AuthService` | server | [AuthService.kt](../../../server/src/main/kotlin/com/cardgame/auth/AuthService.kt) |
| `AuthRepositoryImpl` | server | [AuthRepositoryImpl.kt](../../../server/src/main/kotlin/com/cardgame/auth/AuthRepositoryImpl.kt) |

## テスト

| テスト対象 | ファイル |
|---|---|
| `AuthService` | [AuthServiceTest.kt](../../../server/src/test/kotlin/com/cardgame/auth/AuthServiceTest.kt) |
| `LoginViewModel` | [LoginViewModelTest.kt](../../../shared/ui-model/src/commonTest/kotlin/com/cardgame/uimodel/login/LoginViewModelTest.kt) |
