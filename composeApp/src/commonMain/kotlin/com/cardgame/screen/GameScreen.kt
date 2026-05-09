package com.cardgame.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cardgame.domain.card.Card
import com.cardgame.domain.poker.ActionType
import com.cardgame.domain.poker.GamePhase
import com.cardgame.domain.poker.GameState
import com.cardgame.domain.poker.GameResult
import com.cardgame.domain.poker.PlayerState
import com.cardgame.uimodel.game.PokerGameUiState
import com.cardgame.uimodel.game.PokerGameViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * ゲーム画面。Android / Web で共有する Composable。
 * LaunchedEffect で WebSocket 接続、DisposableEffect で切断する。
 *
 * @param roomId 参加しているルームの識別子
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(roomId: String) {
    val viewModel: PokerGameViewModel = koinViewModel(key = roomId, parameters = { parametersOf(roomId) })
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(roomId) { viewModel.connect() }
    DisposableEffect(roomId) { onDispose { viewModel.disconnect() } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ゲーム") },
                actions = {
                    if (uiState.countdownSeconds == null) {
                        TextButton(onClick = viewModel::navigateToRooms) { Text("ロビーへ戻る") }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            when {
                uiState.isConnecting -> ConnectingContent()
                uiState.gameState?.phase == GamePhase.WAITING -> WaitingContent(uiState, viewModel)
                uiState.gameState?.phase == GamePhase.FINISHED || uiState.gameResult != null ->
                    FinishedContent(uiState, viewModel)
                uiState.gameState != null -> GameContent(uiState, viewModel)
                else -> ConnectingContent()
            }
        }
    }
}

@Composable
private fun ConnectingContent() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(12.dp))
            Text("接続中...")
        }
    }
}

@Composable
private fun WaitingContent(uiState: PokerGameUiState, viewModel: PokerGameViewModel) {
    val state = uiState.gameState ?: return
    val countdown = uiState.countdownSeconds
    val proposal  = uiState.proposal

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        when {
            // ── カウントダウン中 ──
            countdown != null -> {
                Text("${countdown}秒後にゲーム開始", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("SB: ${proposal?.smallBlind ?: state.smallBlind}  /  BB: ${proposal?.bigBlind ?: state.bigBlind}")
            }

            // ── 提案中（全員の準備完了待ち）──
            proposal != null -> {
                val proposerName = state.players.find { it.userId == proposal.proposerUserId }
                    ?.username?.ifBlank { proposal.proposerUserId } ?: proposal.proposerUserId
                Text("${proposerName}が提案", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("SB: ${proposal.smallBlind}  /  BB: ${proposal.bigBlind}")
                Spacer(modifier = Modifier.height(4.dp))
                Text("準備完了: ${uiState.readyUserIds.size} / ${state.players.size} 人", style = MaterialTheme.typography.bodyMedium)
                uiState.error?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(16.dp))
                val alreadyReady = uiState.myUserId in uiState.readyUserIds
                Button(onClick = viewModel::sendReady, enabled = !alreadyReady) {
                    Text(if (alreadyReady) "準備完了済み" else "準備完了")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = viewModel::sendCancelPropose,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text("提案をキャンセル") }
            }

            // ── 提案前（ブラインド設定）──
            else -> {
                var sbInput by remember { mutableStateOf(state.smallBlind.toString()) }
                var bbInput by remember { mutableStateOf(state.bigBlind.toString()) }
                val sb = sbInput.toIntOrNull() ?: state.smallBlind
                val bb = bbInput.toIntOrNull() ?: state.bigBlind
                val canPropose = sb >= 1 && bb == sb * 2

                Text("参加中: ${state.players.size} 人", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(16.dp))
                Text("ブラインド設定（BB = SB × 2）", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = sbInput,
                        onValueChange = {
                            sbInput = it
                            it.toIntOrNull()?.let { v -> bbInput = (v * 2).toString() }
                        },
                        label = { Text("SB") },
                        singleLine = true,
                        modifier = Modifier.width(100.dp),
                    )
                    OutlinedTextField(
                        value = bbInput,
                        onValueChange = {
                            bbInput = it
                            it.toIntOrNull()?.let { v -> sbInput = (v / 2).toString() }
                        },
                        label = { Text("BB") },
                        singleLine = true,
                        modifier = Modifier.width(100.dp),
                    )
                }
                uiState.error?.let {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = { viewModel.sendPropose(sb, bb) }, enabled = canPropose) {
                    Text("ゲーム開始を提案")
                }
            }
        }
    }
}

@Composable
private fun GameContent(uiState: PokerGameUiState, viewModel: PokerGameViewModel) {
    val state = uiState.gameState ?: return
    val isMyTurn = state.currentTurnUserId == uiState.myUserId
    val myPlayer = state.players.find { it.userId == uiState.myUserId }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PhaseHeader(state)
        CommunityCards(state.communityCards)
        PlayerList(state, uiState.myUserId)
        myPlayer?.let { HoleCards(it.holeCards) }

        uiState.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        if (isMyTurn && myPlayer != null) {
            ActionPanel(state, myPlayer, uiState, viewModel)
        }
    }
}

@Composable
private fun PhaseHeader(state: GameState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(state.phase.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("ポット: ${state.pot}  ベット: ${state.currentBet}", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun CommunityCards(cards: List<Card>) {
    Column {
        Text("コミュニティカード", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (cards.isEmpty()) {
                Text("（未公開）", style = MaterialTheme.typography.bodySmall)
            } else {
                cards.forEach { card -> Text("$card") }
            }
        }
    }
}

@Composable
private fun HoleCards(cards: List<Card>) {
    Column {
        Text("手札", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (cards.isEmpty()) {
                Text("（裏向き）", style = MaterialTheme.typography.bodySmall)
            } else {
                cards.forEach { card -> Text("$card", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun PlayerList(state: GameState, myUserId: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("プレイヤー", style = MaterialTheme.typography.labelMedium)
        state.players.forEach { player ->
            val isMe = player.userId == myUserId
            val isTurn = player.userId == state.currentTurnUserId
            val label = buildString {
                if (player.position != null) append("[${player.position}] ")
                append(if (isMe) "あなた" else player.username.ifBlank { player.userId })
                append("  chips: ${player.chips}")
                append("  bet: ${player.roundBet}")
                if (!player.isActive) append("  (FOLD)")
                if (isTurn) append("  ← 行動中")
            }
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ActionPanel(
    state: GameState,
    myPlayer: PlayerState,
    uiState: PokerGameUiState,
    viewModel: PokerGameViewModel,
) {
    val canCheck = state.currentBet <= myPlayer.roundBet
    val canCall = state.currentBet > myPlayer.roundBet
    val canBet = state.currentBet == 0
    val canRaise = state.currentBet > 0
    val betAmount = uiState.betAmountInput.toIntOrNull() ?: 0

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("アクション", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { viewModel.sendAction(ActionType.FOLD) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            ) { Text("FOLD") }

            if (canCheck) {
                OutlinedButton(onClick = { viewModel.sendAction(ActionType.CHECK) }) { Text("CHECK") }
            }
            if (canCall) {
                Button(onClick = { viewModel.sendAction(ActionType.CALL) }) { Text("CALL") }
            }
        }

        if (canBet || canRaise) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = uiState.betAmountInput,
                    onValueChange = viewModel::onBetAmountChange,
                    label = { Text(if (canBet) "BET 額" else "RAISE 額") },
                    singleLine = true,
                    modifier = Modifier.width(120.dp),
                )
                Button(
                    onClick = {
                        val action = if (canBet) ActionType.BET else ActionType.RAISE
                        viewModel.sendAction(action, betAmount)
                    },
                    enabled = betAmount > 0,
                ) { Text(if (canBet) "BET" else "RAISE") }
            }
        }
    }
}

@Composable
private fun FinishedContent(uiState: PokerGameUiState, viewModel: PokerGameViewModel) {
    val result    = uiState.gameResult
    val myChips   = uiState.gameState?.players?.find { it.userId == uiState.myUserId }?.chips
    val countdown = uiState.countdownSeconds
    val proposal  = uiState.proposal
    val players   = uiState.gameState?.players ?: emptyList()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // ── ゲーム結果（取得できている場合のみ表示）──
        result?.let { r ->
            val winnerName = if (r.winnerId == uiState.myUserId) "あなた" else {
                players.find { it.userId == r.winnerId }?.username?.ifBlank { r.winnerId } ?: r.winnerId
            }
            Text("ゲーム結果", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            Text("勝者: $winnerName")
            Text("手役: ${r.handRank}")
            if (r.bestCards.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    r.bestCards.forEach { card -> Text("$card") }
                }
            }
            myChips?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text("あなたのチップ: $it", style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // ── カウントダウン中 ──
        when {
            countdown != null -> {
                Text("${countdown}秒後にゲーム開始", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("SB: ${proposal?.smallBlind}  /  BB: ${proposal?.bigBlind}")
            }

            // ── 提案中（全員の準備完了待ち）──
            proposal != null -> {
                val proposerName = players.find { it.userId == proposal.proposerUserId }
                    ?.username?.ifBlank { proposal.proposerUserId } ?: proposal.proposerUserId
                Text("${proposerName}が再戦を提案", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("SB: ${proposal.smallBlind}  /  BB: ${proposal.bigBlind}")
                Spacer(modifier = Modifier.height(4.dp))
                Text("準備完了: ${uiState.readyUserIds.size} / ${players.size} 人", style = MaterialTheme.typography.bodyMedium)
                uiState.error?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(16.dp))
                val alreadyReady = uiState.myUserId in uiState.readyUserIds
                Button(onClick = viewModel::sendReady, enabled = !alreadyReady) {
                    Text(if (alreadyReady) "準備完了済み" else "準備完了")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = viewModel::sendCancelPropose,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text("提案をキャンセル") }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = viewModel::navigateToRooms) { Text("ロビーへ戻る") }
            }

            // ── 提案前（ブラインド設定）──
            else -> {
                var sbInput by remember { mutableStateOf(uiState.gameState?.smallBlind?.toString() ?: "5") }
                var bbInput by remember { mutableStateOf(uiState.gameState?.bigBlind?.toString() ?: "10") }
                val sb = sbInput.toIntOrNull() ?: 5
                val bb = bbInput.toIntOrNull() ?: 10
                val canPropose = sb >= 1 && bb == sb * 2

                Text("ブラインド設定（BB = SB × 2）", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = sbInput,
                        onValueChange = {
                            sbInput = it
                            it.toIntOrNull()?.let { v -> bbInput = (v * 2).toString() }
                        },
                        label = { Text("SB") },
                        singleLine = true,
                        modifier = Modifier.width(100.dp),
                    )
                    OutlinedTextField(
                        value = bbInput,
                        onValueChange = {
                            bbInput = it
                            it.toIntOrNull()?.let { v -> sbInput = (v / 2).toString() }
                        },
                        label = { Text("BB") },
                        singleLine = true,
                        modifier = Modifier.width(100.dp),
                    )
                }
                uiState.error?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { viewModel.sendPropose(sb, bb) }, enabled = canPropose) {
                    Text("再戦を提案")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = viewModel::navigateToRooms) { Text("ロビーへ戻る") }
            }
        }
    }
}
