package com.cardgame.screen

import com.cardgame.domain.card.Card
import com.cardgame.domain.poker.ActionType
import com.cardgame.domain.poker.GamePhase
import com.cardgame.domain.poker.GameResult
import com.cardgame.domain.poker.GameState
import com.cardgame.domain.poker.PlayerState
import com.cardgame.uimodel.game.PokerGameUiState
import com.cardgame.uimodel.game.PokerGameViewModel
import kotlinx.browser.document
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.html.InputType
import kotlinx.html.button
import kotlinx.html.div
import kotlinx.html.dom.append
import kotlinx.html.h2
import kotlinx.html.h3
import kotlinx.html.id
import kotlinx.html.input
import kotlinx.html.p
import kotlinx.html.span
import org.w3c.dom.HTMLButtonElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLInputElement

/**
 * ゲーム画面を [root] に描画する。
 * [viewModel] の connect() を呼び出して WebSocket 接続を開始し、
 * uiState の変化ごとに DOM を再描画する。
 */
fun renderGameScreen(root: HTMLElement, viewModel: PokerGameViewModel, scope: CoroutineScope) {
    root.innerHTML = ""
    viewModel.connect()

    scope.launch {
        viewModel.uiState.collect { state ->
            renderGameState(root, state, viewModel)
        }
    }
}

private fun renderGameState(root: HTMLElement, state: PokerGameUiState, viewModel: PokerGameViewModel) {
    root.innerHTML = ""
    root.append {
        div("game-container") {
            div("game-header") {
                h2 { +"ゲーム" }
                // カウントダウン中はロビーへ戻るボタンを非表示
                if (state.countdownSeconds == null) {
                    button(classes = "btn-text btn-small") { id = "lobby-btn"; +"ロビーへ戻る" }
                }
            }

            when {
                state.isConnecting -> div("connecting") { p { +"接続中..." } }
                state.gameState?.phase == GamePhase.WAITING ->
                    renderWaiting(this, state)
                state.gameResult != null || state.gameState?.phase == GamePhase.FINISHED ->
                    renderFinished(this, state)
                state.gameState != null ->
                    renderGame(this, state)
                else -> div("connecting") { p { +"接続中..." } }
            }

            state.error?.let { div("error-msg") { p { +it } } }
        }
    }

    (document.getElementById("lobby-btn") as? HTMLElement)?.onclick = {
        viewModel.navigateToRooms()
        Unit
    }

    // フェーズ別イベントバインド
    val gameState = state.gameState
    when {
        gameState?.phase == GamePhase.WAITING -> bindWaitingEvents(state, viewModel)
        state.gameResult != null || gameState?.phase == GamePhase.FINISHED ->
            bindFinishedEvents(state, viewModel)
        gameState != null -> bindGameEvents(state, viewModel)
    }
}

private fun kotlinx.html.FlowContent.renderWaiting(parent: kotlinx.html.FlowContent, state: PokerGameUiState) {
    val s = state.gameState ?: return
    val countdown = state.countdownSeconds
    val proposal  = state.proposal

    div("waiting-panel") {
        when {
            // ── カウントダウン中 ──
            countdown != null -> {
                h3 { +"${countdown}秒後にゲーム開始" }
                p { +"SB: ${proposal?.smallBlind ?: s.smallBlind}  /  BB: ${proposal?.bigBlind ?: s.bigBlind}" }
            }

            // ── 提案中 ──
            proposal != null -> {
                val proposerName = s.players.find { it.userId == proposal.proposerUserId }
                    ?.username?.ifBlank { proposal.proposerUserId } ?: proposal.proposerUserId
                h3 { +"${proposerName}が提案" }
                p { +"SB: ${proposal.smallBlind}  /  BB: ${proposal.bigBlind}" }
                p { id = "ready-status"; +"準備完了: ${state.readyUserIds.size} / ${s.players.size} 人" }
                state.error?.let { p { +"エラー: $it" } }
                val alreadyReady = state.myUserId in state.readyUserIds
                button(classes = "btn-primary") {
                    id = "ready-btn"
                    disabled = alreadyReady
                    +(if (alreadyReady) "準備完了済み" else "準備完了")
                }
                button(classes = "btn-danger btn-small") { id = "cancel-propose-btn"; +"提案をキャンセル" }
            }

            // ── 提案前（ブラインド設定）──
            else -> {
                h3 { +"WAITING — 参加者 ${s.players.size} 人" }
                div("blind-settings") {
                    p { +"ブラインド設定（BB = SB × 2）" }
                    div("form-group") {
                        input(type = InputType.number) {
                            id = "sb-input"
                            placeholder = "SB"
                            value = s.smallBlind.toString()
                            min = "1"
                        }
                        input(type = InputType.number) {
                            id = "bb-input"
                            placeholder = "BB"
                            value = s.bigBlind.toString()
                        }
                    }
                }
                state.error?.let { p { +"エラー: $it" } }
                button(classes = "btn-primary") { id = "propose-btn"; +"ゲーム開始を提案" }
            }
        }
    }
}

private fun kotlinx.html.FlowContent.renderGame(parent: kotlinx.html.FlowContent, state: PokerGameUiState) {
    val s = state.gameState ?: return
    val myPlayer = s.players.find { it.userId == state.myUserId }
    val isMyTurn = s.currentTurnUserId == state.myUserId

    div("game-panel") {
        // フェーズヘッダー
        div("phase-header") {
            span { +s.phase.name }
            span { +"ポット: ${s.pot}  ベット: ${s.currentBet}" }
        }

        // コミュニティカード
        div("community-cards") {
            p { +"コミュニティカード: ${if (s.communityCards.isEmpty()) "（未公開）" else s.communityCards.joinToString(" ") { "$it" }}" }
        }

        // 手札
        myPlayer?.let { me ->
            div("hole-cards") {
                p { +"手札: ${if (me.holeCards.isEmpty()) "（裏向き）" else me.holeCards.joinToString(" ") { "$it" }}" }
            }
        }

        // プレイヤー一覧
        div("player-list") {
            s.players.forEach { player ->
                val isMe = player.userId == state.myUserId
                val isTurn = player.userId == s.currentTurnUserId
                div("player-row") {
                    p {
                        val label = buildString {
                            player.position?.let { append("[$it] ") }
                            append(if (isMe) "あなた" else player.username.ifBlank { player.userId })
                            append("  chips: ${player.chips}  bet: ${player.roundBet}")
                            if (!player.isActive) append("  (FOLD)")
                            if (isTurn) append("  ← 行動中")
                        }
                        +label
                    }
                }
            }
        }

        // アクションパネル（自分のターン時のみ）
        if (isMyTurn && myPlayer != null) {
            div("action-panel") { id = "action-panel"
                val canCheck = s.currentBet <= myPlayer.roundBet
                val canCall = s.currentBet > myPlayer.roundBet
                val canBet = s.currentBet == 0
                val canRaise = s.currentBet > 0

                button(classes = "btn-danger btn-small") { id = "fold-btn"; +"FOLD" }
                if (canCheck) button(classes = "btn-outline btn-small") { id = "check-btn"; +"CHECK" }
                if (canCall) button(classes = "btn-primary btn-small") { id = "call-btn"; +"CALL" }
                if (canBet || canRaise) {
                    input(type = InputType.number) {
                        id = "bet-input"
                        placeholder = if (canBet) "BET 額" else "RAISE 額"
                        value = state.betAmountInput
                    }
                    button(classes = "btn-primary btn-small") {
                        id = "bet-raise-btn"
                        +if (canBet) "BET" else "RAISE"
                    }
                }
            }
        }
    }
}

private fun kotlinx.html.FlowContent.renderFinished(parent: kotlinx.html.FlowContent, state: PokerGameUiState) {
    val result    = state.gameResult
    val myChips   = state.gameState?.players?.find { it.userId == state.myUserId }?.chips
    val players   = state.gameState?.players ?: emptyList()
    val countdown = state.countdownSeconds
    val proposal  = state.proposal
    val defaultSb = state.gameState?.smallBlind ?: 5
    val defaultBb = state.gameState?.bigBlind ?: 10

    div("finished-panel") {
        // ── ゲーム結果（取得できている場合のみ表示）──
        if (result != null) {
            val winnerName = if (result.winnerId == state.myUserId) "あなた" else {
                players.find { it.userId == result.winnerId }?.username?.ifBlank { result.winnerId } ?: result.winnerId
            }
            h3 { +"ゲーム結果" }
            p { +"勝者: $winnerName" }
            p { +"手役: ${result.handRank}" }
            if (result.bestCards.isNotEmpty()) {
                p { +"ベストカード: ${result.bestCards.joinToString(" ") { "$it" }}" }
            }
            if (myChips != null) p { +"あなたのチップ: $myChips" }
        }

        // ── カウントダウン中 ──
        if (countdown != null) {
            h3 { +"${countdown}秒後にゲーム開始" }
            p { +"SB: ${proposal?.smallBlind ?: defaultSb}  /  BB: ${proposal?.bigBlind ?: defaultBb}" }

        // ── 提案中 ──
        } else if (proposal != null) {
            val proposerName = players.find { it.userId == proposal.proposerUserId }
                ?.username?.ifBlank { proposal.proposerUserId } ?: proposal.proposerUserId
            p { +"${proposerName}が再戦を提案: SB=${proposal.smallBlind} / BB=${proposal.bigBlind}" }
            p { id = "ready-status"; +"準備完了: ${state.readyUserIds.size} / ${players.size} 人" }
            if (state.error != null) p { +"エラー: ${state.error}" }
            val alreadyReady = state.myUserId in state.readyUserIds
            button(classes = "btn-primary") {
                id = "ready-btn"
                disabled = alreadyReady
                +(if (alreadyReady) "準備完了済み" else "準備完了")
            }
            button(classes = "btn-danger btn-small") { id = "cancel-propose-btn"; +"提案をキャンセル" }

        // ── 提案前 ──
        } else {
            div("blind-settings") {
                p { +"ブラインド設定（BB = SB × 2）" }
                div("form-group") {
                    input(type = InputType.number) {
                        id = "restart-sb-input"
                        placeholder = "SB"
                        value = defaultSb.toString()
                        min = "1"
                    }
                    input(type = InputType.number) {
                        id = "restart-bb-input"
                        placeholder = "BB"
                        value = defaultBb.toString()
                    }
                }
            }
            if (state.error != null) p { +"エラー: ${state.error}" }
            button(classes = "btn-primary") { id = "restart-btn"; +"再戦を提案" }
        }
    }
}

private fun bindWaitingEvents(state: PokerGameUiState, viewModel: PokerGameViewModel) {
    val s = state.gameState ?: return
    when {
        // カウントダウン中は何もバインドしない
        state.countdownSeconds != null -> Unit

        // 提案中: 準備完了・キャンセルボタン
        state.proposal != null -> {
            (document.getElementById("ready-btn") as? HTMLButtonElement)?.onclick = {
                viewModel.sendReady()
                Unit
            }
            (document.getElementById("cancel-propose-btn") as? HTMLButtonElement)?.onclick = {
                viewModel.sendCancelPropose()
                Unit
            }
        }

        // 提案前: SB/BB 入力 + 提案ボタン
        else -> {
            val sbInput = document.getElementById("sb-input") as? HTMLInputElement
            val bbInput = document.getElementById("bb-input") as? HTMLInputElement
            sbInput?.oninput = {
                sbInput.value.toIntOrNull()?.let { v -> bbInput?.value = (v * 2).toString() }
                Unit
            }
            bbInput?.oninput = {
                bbInput.value.toIntOrNull()?.let { v -> sbInput?.value = (v / 2).toString() }
                Unit
            }
            (document.getElementById("propose-btn") as? HTMLButtonElement)?.onclick = {
                val sb = sbInput?.value?.toIntOrNull() ?: s.smallBlind
                val bb = bbInput?.value?.toIntOrNull() ?: s.bigBlind
                viewModel.sendPropose(sb, bb)
                Unit
            }
        }
    }
}

private fun bindGameEvents(state: PokerGameUiState, viewModel: PokerGameViewModel) {
    val s = state.gameState ?: return
    val myPlayer = s.players.find { it.userId == state.myUserId } ?: return
    val canBet = s.currentBet == 0
    val canRaise = s.currentBet > 0
    val betInput = document.getElementById("bet-input") as? HTMLInputElement

    (document.getElementById("fold-btn") as? HTMLButtonElement)?.onclick = {
        viewModel.sendAction(ActionType.FOLD)
        Unit
    }
    (document.getElementById("check-btn") as? HTMLButtonElement)?.onclick = {
        viewModel.sendAction(ActionType.CHECK)
        Unit
    }
    (document.getElementById("call-btn") as? HTMLButtonElement)?.onclick = {
        viewModel.sendAction(ActionType.CALL)
        Unit
    }
    betInput?.oninput = { viewModel.onBetAmountChange(betInput.value); Unit }
    (document.getElementById("bet-raise-btn") as? HTMLButtonElement)?.onclick = {
        val amount = betInput?.value?.toIntOrNull() ?: 0
        val action = if (canBet) ActionType.BET else ActionType.RAISE
        viewModel.sendAction(action, amount)
        Unit
    }
}

private fun bindFinishedEvents(state: PokerGameUiState, viewModel: PokerGameViewModel) {
    when {
        // カウントダウン中は何もバインドしない
        state.countdownSeconds != null -> Unit

        // 提案中: 準備完了・キャンセルボタン
        state.proposal != null -> {
            (document.getElementById("ready-btn") as? HTMLButtonElement)?.onclick = {
                viewModel.sendReady()
                Unit
            }
            (document.getElementById("cancel-propose-btn") as? HTMLButtonElement)?.onclick = {
                viewModel.sendCancelPropose()
                Unit
            }
        }

        // 提案前: SB/BB 入力 + 提案ボタン
        else -> {
            val sbInput = document.getElementById("restart-sb-input") as? HTMLInputElement
            val bbInput = document.getElementById("restart-bb-input") as? HTMLInputElement
            sbInput?.oninput = {
                sbInput.value.toIntOrNull()?.let { v -> bbInput?.value = (v * 2).toString() }
                Unit
            }
            bbInput?.oninput = {
                bbInput.value.toIntOrNull()?.let { v -> sbInput?.value = (v / 2).toString() }
                Unit
            }
            (document.getElementById("restart-btn") as? HTMLButtonElement)?.onclick = {
                val sb = sbInput?.value?.toIntOrNull() ?: state.gameState?.smallBlind ?: 5
                val bb = bbInput?.value?.toIntOrNull() ?: state.gameState?.bigBlind ?: 10
                viewModel.sendPropose(sb, bb)
                Unit
            }
        }
    }
}
