package com.cardgame.screen

import com.cardgame.domain.room.RoomSummary
import com.cardgame.uimodel.room.RoomListViewModel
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
import kotlinx.html.span
import org.w3c.dom.HTMLButtonElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLInputElement

/**
 * ルーム一覧画面を [root] に描画する。
 * ヘッダー・作成フォームは一度だけ構築し、ルームリストは状態変化ごとに再描画する。
 */
fun renderRoomsScreen(root: HTMLElement, viewModel: RoomListViewModel, scope: CoroutineScope) {
    root.innerHTML = ""
    root.append {
        div("rooms-header") {
            h2 { +"ルーム一覧" }
            a(classes = "btn-text btn-small") { id = "logout-btn"; +"ログアウト" }
        }

        div("create-room-form") {
            div("form-group") {
                label { +"ルーム名" }
                input(type = InputType.text) {
                    id = "room-name-input"
                    placeholder = "ルーム名"
                }
            }
            button(classes = "btn-primary btn-small") {
                id = "create-room-btn"
                disabled = true
                +"作成"
            }
            button(classes = "btn-outline btn-small") { id = "refresh-btn"; +"更新" }
        }

        p("error-msg") { id = "rooms-error" }

        div("room-list") { id = "room-list" }
    }

    val roomNameInput = document.getElementById("room-name-input") as HTMLInputElement
    val createBtn     = document.getElementById("create-room-btn") as HTMLButtonElement
    val refreshBtn    = document.getElementById("refresh-btn")     as HTMLElement
    val logoutBtn     = document.getElementById("logout-btn")      as HTMLElement
    val errorEl       = document.getElementById("rooms-error")     as HTMLElement
    val roomListEl    = document.getElementById("room-list")       as HTMLElement

    roomNameInput.oninput = { viewModel.onRoomNameChange(roomNameInput.value); Unit }
    createBtn.onclick     = { viewModel.createRoom(); Unit }
    refreshBtn.onclick    = { viewModel.load(); Unit }
    logoutBtn.onclick     = { viewModel.logout(); Unit }

    scope.launch {
        viewModel.uiState.collect { state ->
            createBtn.disabled    = state.newRoomName.isBlank() || state.isLoading
            createBtn.textContent = if (state.isLoading) "処理中..." else "作成"
            errorEl.textContent   = state.error ?: ""
            renderRoomList(roomListEl, state.rooms, state.currentUsername, viewModel)
        }
    }
}

private fun renderRoomList(
    container: HTMLElement,
    rooms: List<RoomSummary>,
    currentUsername: String,
    viewModel: RoomListViewModel,
) {
    container.innerHTML = ""
    if (rooms.isEmpty()) {
        container.append {
            p { +"ルームがありません" }
        }
        return
    }
    rooms.forEach { room ->
        container.append {
            div("room-card") {
                div("room-info") {
                    p("room-name") { +room.name }
                    span("room-meta") {
                        +"作成者: ${room.createdBy}　${room.playerCount}/${room.maxPlayers}人　${room.status}"
                    }
                }
                div("room-actions") {
                    button(classes = "btn-primary btn-small") { id = "join-${room.id}"; +"参加" }
                    if (room.createdBy == currentUsername) {
                        button(classes = "btn-danger btn-small") { id = "delete-${room.id}"; +"削除" }
                    }
                }
            }
        }
        (document.getElementById("join-${room.id}")   as? HTMLElement)?.onclick = { viewModel.joinRoom(room.id); Unit }
        (document.getElementById("delete-${room.id}") as? HTMLElement)?.onclick = { viewModel.deleteRoom(room.id); Unit }
    }
}
