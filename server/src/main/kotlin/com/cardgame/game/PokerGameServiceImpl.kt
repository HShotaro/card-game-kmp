package com.cardgame.game

import com.cardgame.domain.card.*
import com.cardgame.domain.poker.*
import java.util.UUID

/**
 * [PokerGameService] の実装クラス。
 * ゲームロジックは `:shared:domain` の [HandEvaluator] と [PokerGameLogic] を利用する。
 *
 * @param repository ゲームデータへのアクセスを提供する [GamePersistenceRepository]
 */
class PokerGameServiceImpl(private val repository: GamePersistenceRepository) : PokerGameService {

    override suspend fun getState(roomId: String, requestUserId: String): GameState {
        val game    = repository.findGameByRoomId(roomId)   ?: error("Game not found: $roomId")
        val players = repository.findPlayersByGameId(game.id)
        val community = parseCards(game.communityCardsEncoded)

        val playerStates = players.map { p ->
            val showCards = p.userId == requestUserId || game.phase == GamePhase.FINISHED
            PlayerState(
                userId      = p.userId,
                holeCards   = if (showCards) parseCards(p.holeCardsEncoded) else emptyList(),
                isActive    = p.isActive,
                chips       = p.chips,
                roundBet    = p.roundBet,
                position    = p.position,
            )
        }
        return GameState(
            gameId            = game.id,
            roomId            = roomId,
            phase             = game.phase,
            communityCards    = community,
            pot               = game.pot,
            currentBet        = game.currentBet,
            currentTurnUserId = game.currentTurnUserId,
            smallBlind        = game.smallBlind,
            bigBlind          = game.bigBlind,
            players           = playerStates,
        )
    }

    override suspend fun startGame(roomId: String, smallBlind: Int, bigBlind: Int): GameState {
        require(bigBlind >= smallBlind) { "bigBlind($bigBlind) must be >= smallBlind($smallBlind)" }
        val game = repository.findGameByRoomId(roomId) ?: error("Game not found: $roomId")
        check(game.phase == GamePhase.WAITING) { "Game already started: ${game.phase}" }

        val players = repository.findPlayersByGameId(game.id)
        check(players.size >= 2) { "Need at least 2 players (current: ${players.size})" }

        val n      = players.size
        val btnIdx = players.indexOfFirst { it.userId == game.btnUserId }.let { if (it < 0) 0 else it }
        val sbIdx  = (btnIdx + 1) % n
        val bbIdx  = if (n == 2) sbIdx else (btnIdx + 2) % n

        val deck = createDeck().shuffled().toMutableList()

        // ポジション割り当て・ホールカード配布・ブラインド自動支払い
        players.forEachIndexed { i, player ->
            val holeCards   = listOf(deck.removeFirst(), deck.removeFirst())
            val position    = PokerGameLogic.resolvePosition(i, btnIdx, n)
            val blindAmount = when {
                n == 2 && i == btnIdx -> smallBlind  // 2人ゲームでは BTN = SB
                i == sbIdx && n > 2   -> smallBlind
                i == bbIdx            -> bigBlind
                else                  -> 0
            }
            repository.savePlayer(player.copy(
                holeCardsEncoded = encodeCards(holeCards),
                position         = position,
                roundBet         = blindAmount,
                chips            = player.chips - blindAmount,
                isActive         = true,
            ))
        }

        // プリフロップ最初のアクタ: 2人=BTN, 3人以上=UTG(BBの次)
        val firstActorIdx = if (n == 2) btnIdx else (bbIdx + 1) % n
        val updatedGame = repository.saveGame(game.copy(
            phase             = GamePhase.PREFLOP,
            pot               = smallBlind + bigBlind,
            currentBet        = bigBlind,
            currentTurnUserId = players[firstActorIdx].userId,
            btnUserId         = players[btnIdx].userId,
            smallBlind        = smallBlind,
            bigBlind          = bigBlind,
        ))
        return getState(roomId, players[firstActorIdx].userId)
    }

    override suspend fun performAction(roomId: String, userId: String, action: PlayerAction): GameState {
        val game   = repository.findGameByRoomId(roomId) ?: error("Game not found: $roomId")
        check(game.phase != GamePhase.WAITING && game.phase != GamePhase.FINISHED) { "No active betting round" }
        check(game.currentTurnUserId == userId) { "Not your turn (current: ${game.currentTurnUserId})" }

        val player = repository.findPlayerByGameIdAndUserId(game.id, userId)
            ?: error("Player not found: $userId")
        check(player.isActive) { "Already folded" }

        // アクション処理
        val (updatedPlayer, updatedGame) = when (action.type) {
            ActionType.FOLD -> {
                repository.saveAction(newAction(game.id, userId, game.phase, ActionType.FOLD))
                Pair(repository.savePlayer(player.copy(isActive = false)), game)
            }
            ActionType.CHECK -> {
                check(game.currentBet <= player.roundBet) {
                    "Cannot check — call ${game.currentBet - player.roundBet} chips first"
                }
                repository.saveAction(newAction(game.id, userId, game.phase, ActionType.CHECK))
                Pair(player, game)
            }
            ActionType.CALL -> {
                val callAmount = (game.currentBet - player.roundBet).coerceAtMost(player.chips)
                check(callAmount > 0) { "Nothing to call — use CHECK instead" }
                val p = repository.savePlayer(player.copy(
                    chips    = player.chips - callAmount,
                    roundBet = player.roundBet + callAmount,
                ))
                val g = repository.saveGame(game.copy(pot = game.pot + callAmount))
                repository.saveAction(newAction(game.id, userId, game.phase, ActionType.CALL, callAmount))
                Pair(p, g)
            }
            ActionType.BET -> {
                check(game.currentBet == 0) { "A bet is already placed — use RAISE instead" }
                check(action.amount > 0) { "Bet amount must be positive" }
                check(action.amount <= player.chips) { "Not enough chips" }
                val p = repository.savePlayer(player.copy(
                    chips    = player.chips - action.amount,
                    roundBet = player.roundBet + action.amount,
                ))
                val g = repository.saveGame(game.copy(
                    pot        = game.pot + action.amount,
                    currentBet = action.amount,
                ))
                repository.saveAction(newAction(game.id, userId, game.phase, ActionType.BET, action.amount))
                Pair(p, g)
            }
            ActionType.RAISE -> {
                check(action.amount > game.currentBet) {
                    "Raise amount must exceed current bet (${game.currentBet})"
                }
                val additional = action.amount - player.roundBet
                check(additional <= player.chips) { "Not enough chips" }
                val p = repository.savePlayer(player.copy(
                    chips    = player.chips - additional,
                    roundBet = action.amount,
                ))
                val g = repository.saveGame(game.copy(
                    pot        = game.pot + additional,
                    currentBet = action.amount,
                ))
                repository.saveAction(newAction(game.id, userId, game.phase, ActionType.RAISE, action.amount))
                Pair(p, g)
            }
        }

        // フォールドで1人だけ残ったら即時終了
        val remaining = repository.findPlayersByGameId(game.id).filter { it.isActive }
        if (remaining.size == 1) {
            val winner = remaining.first()
            repository.savePlayer(winner.copy(chips = winner.chips + updatedGame.pot))
            repository.saveGame(updatedGame.copy(phase = GamePhase.FINISHED, currentTurnUserId = null))
            return getState(roomId, userId)
        }

        // 次のターン
        val activePlayers = repository.findPlayersByGameId(game.id)
            .filter { it.isActive }
            .map { PlayerSeat(it.userId, it.isActive, it.roundBet) }
        val nextUserId     = PokerGameLogic.nextTurn(activePlayers, userId)
        val gameWithTurn   = repository.saveGame(updatedGame.copy(currentTurnUserId = nextUserId))

        // ラウンド完了チェック → 自動フェーズ進行
        val actedUserIds = repository
            .findActionsByGameIdAndPhase(game.id, gameWithTurn.phase)
            .map { it.userId }.toSet()
        val freshActive  = repository.findPlayersByGameId(game.id)
            .filter { it.isActive }
            .map { PlayerSeat(it.userId, it.isActive, it.roundBet) }

        if (PokerGameLogic.isRoundComplete(freshActive, actedUserIds, gameWithTurn.currentBet)) {
            return when (gameWithTurn.phase) {
                GamePhase.PREFLOP, GamePhase.FLOP, GamePhase.TURN -> dealNextPhase(roomId, gameWithTurn)
                GamePhase.RIVER -> showdown(roomId, gameWithTurn)
                else -> getState(roomId, userId)
            }
        }
        return getState(roomId, userId)
    }

    override suspend fun restart(roomId: String): GameState {
        val game       = repository.findGameByRoomId(roomId) ?: error("Game not found: $roomId")
        check(game.phase == GamePhase.FINISHED) { "Game is not finished yet" }

        val allPlayers  = repository.findPlayersByGameId(game.id)
        val currentBtnIdx = allPlayers.indexOfFirst { it.userId == game.btnUserId }.let { if (it < 0) 0 else it }
        val nextBtnUserId = allPlayers[(currentBtnIdx + 1) % allPlayers.size].userId

        repository.saveGame(game.copy(
            phase             = GamePhase.WAITING,
            communityCardsEncoded = "",
            pot               = 0,
            currentBet        = 0,
            currentTurnUserId = null,
            btnUserId         = nextBtnUserId,
        ))
        repository.resetPlayers(game.id)
        repository.deleteActionsByGameId(game.id)
        return getState(roomId, allPlayers.first().userId)
    }

    // ── 内部処理 ────────────────────────────────────────────

    /**
     * 次のフェーズへコミュニティカードを配布し、ベットラウンドをリセットする。
     */
    private suspend fun dealNextPhase(roomId: String, game: GameEntity): GameState {
        val nextPhase = when (game.phase) {
            GamePhase.PREFLOP -> GamePhase.FLOP
            GamePhase.FLOP    -> GamePhase.TURN
            GamePhase.TURN    -> GamePhase.RIVER
            else              -> return getState(roomId, game.currentTurnUserId ?: "")
        }
        val allPlayers = repository.findPlayersByGameId(game.id)
        val usedCards  = parseCards(game.communityCardsEncoded) +
                         allPlayers.flatMap { parseCards(it.holeCardsEncoded) }
        val deck       = createDeck().shuffled().filter { it !in usedCards }.toMutableList()
        val newCards   = if (nextPhase == GamePhase.FLOP)
            listOf(deck.removeFirst(), deck.removeFirst(), deck.removeFirst())
        else
            listOf(deck.removeFirst())

        // ベットラウンドリセット
        val activePlayers = allPlayers.filter { it.isActive }
        activePlayers.forEach { repository.savePlayer(it.copy(roundBet = 0)) }

        // ポストフロップ最初のアクタ
        val seats         = allPlayers.map { PlayerSeat(it.userId, it.isActive, 0) }
        val firstActorId  = PokerGameLogic.postFlopFirstActor(seats, game.btnUserId)

        repository.saveGame(game.copy(
            phase             = nextPhase,
            communityCardsEncoded = encodeCards(parseCards(game.communityCardsEncoded) + newCards),
            currentBet        = 0,
            currentTurnUserId = firstActorId,
        ))
        return getState(roomId, firstActorId ?: "")
    }

    /**
     * ショーダウン: 全アクティブプレイヤーのハンドを比較して勝者を決定する。
     */
    private suspend fun showdown(roomId: String, game: GameEntity): GameState {
        val community = parseCards(game.communityCardsEncoded)
        val players   = repository.findPlayersByGameId(game.id).filter { it.isActive }

        val results = players.map { p ->
            val hand = HandEvaluator.evaluate(parseCards(p.holeCardsEncoded), community)
            Pair(p.userId, hand)
        }
        val winner = results.maxWith(PokerGameLogic.handComparator())
        val winnerPlayer = players.first { it.userId == winner.first }
        repository.savePlayer(winnerPlayer.copy(chips = winnerPlayer.chips + game.pot))
        repository.saveGame(game.copy(phase = GamePhase.FINISHED, currentTurnUserId = null))
        return getState(roomId, winner.first)
    }

    // ── ユーティリティ ───────────────────────────────────────

    private fun newAction(
        gameId: String, userId: String, phase: GamePhase,
        type: ActionType, amount: Int = 0,
    ) = ActionEntity(
        id         = UUID.randomUUID().toString(),
        gameId     = gameId,
        userId     = userId,
        phase      = phase,
        actionType = type,
        amount     = amount,
    )

    /** カードリストを "SUIT:RANK,..." 形式にエンコードする。 */
    private fun encodeCards(cards: List<Card>): String =
        cards.joinToString(",") { "${it.suit.name}:${it.rank.name}" }

    /** "SUIT:RANK,..." 形式の文字列をカードリストにデコードする。 */
    private fun parseCards(encoded: String): List<Card> {
        if (encoded.isBlank()) return emptyList()
        return encoded.split(",").map {
            val (s, r) = it.split(":")
            Card(Suit.valueOf(s), Rank.valueOf(r))
        }
    }
}

/**
 * ゲームサービスのインターフェース。
 * サーバー側で定義し、`:shared:domain` の [GameRepository] を使用する。
 * インターフェース契約の詳細は `docs/requirement/games/texas_holdem/interfaces.md` を参照。
 */
interface PokerGameService {
    suspend fun getState(roomId: String, requestUserId: String): GameState
    suspend fun startGame(roomId: String, smallBlind: Int, bigBlind: Int): GameState
    suspend fun performAction(roomId: String, userId: String, action: PlayerAction): GameState
    suspend fun restart(roomId: String): GameState
}
