package com.cardgame.screen

import com.cardgame.uimodel.login.LoginViewModel
import kotlinx.browser.document
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.html.InputType
import kotlinx.html.a
import kotlinx.html.button
import kotlinx.html.div
import kotlinx.html.dom.append
import kotlinx.html.h2
import kotlinx.html.id
import kotlinx.html.input
import kotlinx.html.label
import kotlinx.html.p
import org.w3c.dom.HTMLButtonElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLInputElement

/**
 * ログイン・新規登録画面を [root] に描画する。
 * DOM は一度だけ構築し、StateFlow の変化は特定要素のみ更新する。
 */
fun renderLoginScreen(root: HTMLElement, viewModel: LoginViewModel, scope: CoroutineScope) {
    root.innerHTML = ""
    root.append {
        div("login-screen") {
            h2 { id = "login-title"; +"ログイン" }

            div("form-group") {
                label { +"ユーザー名" }
                input(type = InputType.text) {
                    id = "login-username"
                    placeholder = "ユーザー名（1〜20文字）"
                }
            }

            div("form-group") {
                label { +"パスワード" }
                input(type = InputType.password) {
                    id = "login-password"
                    placeholder = "パスワード（6文字以上）"
                }
            }

            p("error-msg") { id = "login-error" }

            button(classes = "btn-primary") { id = "login-submit"; disabled = true; +"ログイン" }
            a(classes = "btn-text") { id = "login-toggle"; +"新規登録はこちら" }
        }
    }

    val titleEl    = document.getElementById("login-title")    as HTMLElement
    val usernameEl = document.getElementById("login-username") as HTMLInputElement
    val passwordEl = document.getElementById("login-password") as HTMLInputElement
    val errorEl    = document.getElementById("login-error")    as HTMLElement
    val submitBtn  = document.getElementById("login-submit")   as HTMLButtonElement
    val toggleEl   = document.getElementById("login-toggle")   as HTMLElement

    usernameEl.oninput = { viewModel.onUsernameChange(usernameEl.value); Unit }
    passwordEl.oninput = { viewModel.onPasswordChange(passwordEl.value); Unit }
    submitBtn.onclick  = { viewModel.submit(); Unit }
    toggleEl.onclick   = { viewModel.onToggleMode(); Unit }

    scope.launch {
        viewModel.uiState.collect { state ->
            titleEl.textContent   = if (state.isRegisterMode) "新規登録" else "ログイン"
            submitBtn.disabled    = !state.isSubmitEnabled || state.isLoading
            submitBtn.textContent = when {
                state.isLoading      -> "処理中..."
                state.isRegisterMode -> "登録する"
                else                 -> "ログイン"
            }
            toggleEl.textContent = if (state.isRegisterMode) "ログインへ" else "新規登録はこちら"
            errorEl.textContent  = state.error ?: ""
        }
    }
}
