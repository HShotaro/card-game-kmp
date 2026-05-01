# Login 画面（iOS）

## 概要

ユーザー名・パスワードでログインまたは新規登録する画面。認証成功後にルーム一覧へ遷移する。

## ViewModel

```swift
// ViewModel/IosLoginViewModel.swift
@KmpObservableViewModel
@MainActor
class IosLoginViewModel: ObservableObject {}

@KmpForwardAll
extension IosLoginViewModel: @MainActor LoginViewModelInterface {
    func login(username: String, password: String)
    func register(username: String, password: String)
}
```

## KMP 側インターフェース

```kotlin
interface LoginViewModelInterface {
    val uiState: StateFlow<LoginUiState>
    fun login(username: String, password: String)
    fun register(username: String, password: String)
}
```

## UI

```swift
// View/Screen/LoginScreen.swift
struct LoginScreen: View {
    @StateObject private var viewModel = IosLoginViewModel()
    @State private var username = ""
    @State private var password = ""

    var body: some View {
        VStack(spacing: 16) {
            TextField("ユーザー名", text: $username)
                .textFieldStyle(.roundedBorder)
            SecureField("パスワード", text: $password)
                .textFieldStyle(.roundedBorder)
            Button("ログイン") {
                viewModel.login(username: username, password: password)
            }
            .buttonStyle(.borderedProminent)
        }
        .padding()
        .onChange(of: viewModel.uiState) { state in
            if state is LoginUiState.Success { /* navigate */ }
        }
    }
}
```

## 画面遷移

```swift
// Route で管理
path.append(AppDestination.roomList)
```

## バリデーション

- ユーザー名: 空文字不可、1〜20文字
- パスワード: 空文字不可、6文字以上
