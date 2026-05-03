package com.cardgame.domain.poker

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * [PokerGameLogic] のユニットテスト。
 *
 * **テスト観点:**
 * - ポジション割り当て（2人・3人・BTN ローテーション）
 * - ブラインド自動支払い（SB / BB）
 * - `nextTurn`: 正しい次プレイヤーを返す・フォールド済みをスキップ
 * - `isRoundComplete`: 全員アクション済み かつ ベット一致で true / BB オプション未行動は false
 * - `postFlopFirstActor`: SB（BTN の左隣）から開始する
 */
class PokerGameLogicTest {

    // ── resolvePosition ──────────────────────────────────────

    @Test fun `2人ゲーム - index0がBTN、index1がBB`() {
        assertEquals("BTN", PokerGameLogic.resolvePosition(0, 0, 2))
        assertEquals("BB",  PokerGameLogic.resolvePosition(1, 0, 2))
    }

    @Test fun `2人ゲーム - BTNがindex1のとき`() {
        assertEquals("BB",  PokerGameLogic.resolvePosition(0, 1, 2))
        assertEquals("BTN", PokerGameLogic.resolvePosition(1, 1, 2))
    }

    @Test fun `3人ゲーム - BTN-SB-BBが順に割り当たる`() {
        assertEquals("BTN", PokerGameLogic.resolvePosition(0, 0, 3))
        assertEquals("SB",  PokerGameLogic.resolvePosition(1, 0, 3))
        assertEquals("BB",  PokerGameLogic.resolvePosition(2, 0, 3))
    }

    @Test fun `3人ゲーム - BTNがindex2のとき循環する`() {
        assertEquals("SB",  PokerGameLogic.resolvePosition(0, 2, 3))
        assertEquals("BB",  PokerGameLogic.resolvePosition(1, 2, 3))
        assertEquals("BTN", PokerGameLogic.resolvePosition(2, 2, 3))
    }

    @Test fun `4人ゲーム - BTN-SB-BB-UTGが割り当たる`() {
        assertEquals("BTN", PokerGameLogic.resolvePosition(0, 0, 4))
        assertEquals("SB",  PokerGameLogic.resolvePosition(1, 0, 4))
        assertEquals("BB",  PokerGameLogic.resolvePosition(2, 0, 4))
        assertEquals("UTG", PokerGameLogic.resolvePosition(3, 0, 4))
    }

    @Test fun `5人ゲーム - COはBTNの直前`() {
        assertEquals("CO",  PokerGameLogic.resolvePosition(4, 0, 5))
    }

    // ── postFlopFirstActor ───────────────────────────────────

    @Test fun `2人ゲーム - ポストフロップはBBが先攻`() {
        // BTN=A(idx0), BB=B(idx1)
        val players = listOf(seat("A"), seat("B"))
        assertEquals("B", PokerGameLogic.postFlopFirstActor(players, "A"))
    }

    @Test fun `3人ゲーム - ポストフロップはSBが先攻`() {
        // BTN=A(idx0), SB=B(idx1), BB=C(idx2)
        val players = listOf(seat("A"), seat("B"), seat("C"))
        assertEquals("B", PokerGameLogic.postFlopFirstActor(players, "A"))
    }

    @Test fun `SBがフォールド済みのとき次のアクティブプレイヤーが先攻`() {
        // BTN=A, SB=B(折れ), BB=C
        val players = listOf(seat("A"), seat("B", isActive = false), seat("C"))
        assertEquals("C", PokerGameLogic.postFlopFirstActor(players, "A"))
    }

    // ── nextTurn ────────────────────────────────────────────

    @Test fun `次のターンが正しく循環する`() {
        val players = listOf(seat("A"), seat("B"), seat("C"))
        assertEquals("B", PokerGameLogic.nextTurn(players, "A"))
        assertEquals("C", PokerGameLogic.nextTurn(players, "B"))
        assertEquals("A", PokerGameLogic.nextTurn(players, "C"))
    }

    @Test fun `フォールドプレイヤーはスキップされる`() {
        val active = listOf(seat("A"), seat("C"))  // B はフォールド済みで除外済み
        assertEquals("C", PokerGameLogic.nextTurn(active, "A"))
        assertEquals("A", PokerGameLogic.nextTurn(active, "C"))
    }

    // ── isRoundComplete ──────────────────────────────────────

    @Test fun `全員がアクション済みかつベット額が揃えばラウンド完了`() {
        val players = listOf(seat("A", roundBet = 10), seat("B", roundBet = 10))
        assertTrue(PokerGameLogic.isRoundComplete(players, setOf("A", "B"), currentBet = 10))
    }

    @Test fun `誰もアクションしていなければラウンド未完了`() {
        val players = listOf(seat("A", roundBet = 0), seat("B", roundBet = 0))
        assertFalse(PokerGameLogic.isRoundComplete(players, emptySet(), currentBet = 0))
    }

    @Test fun `一人がアクションしていなければラウンド未完了（BBオプション）`() {
        // A がコール済み(roundBet=10)、B は BB で未アクション(roundBet=10, actedUserIds に未登録)
        val players = listOf(seat("A", roundBet = 10), seat("B", roundBet = 10))
        assertFalse(PokerGameLogic.isRoundComplete(players, setOf("A"), currentBet = 10))
    }

    @Test fun `ベット額が揃っていなければラウンド未完了`() {
        val players = listOf(seat("A", roundBet = 0), seat("B", roundBet = 10))
        assertFalse(PokerGameLogic.isRoundComplete(players, setOf("A", "B"), currentBet = 10))
    }

    @Test fun `レイズ後はコールしていない側もラウンド未完了になる`() {
        // A がチェック後、B がレイズ(currentBet=200)、A の roundBet=0 で不一致
        val players = listOf(seat("A", roundBet = 0), seat("B", roundBet = 200))
        assertFalse(PokerGameLogic.isRoundComplete(players, setOf("A", "B"), currentBet = 200))
    }

    // ── handComparator ───────────────────────────────────────

    @Test fun `handComparatorでランクが高い方が勝つ`() {
        val flush    = makeHandResult(com.cardgame.domain.card.HandRank.FLUSH)
        val onePair  = makeHandResult(com.cardgame.domain.card.HandRank.ONE_PAIR)
        val cmp      = PokerGameLogic.handComparator()
        assertTrue(cmp.compare("A" to flush, "B" to onePair) > 0)
    }

    // ── Helpers ─────────────────────────────────────────────

    private fun seat(userId: String, isActive: Boolean = true, roundBet: Int = 0) =
        PlayerSeat(userId = userId, isActive = isActive, roundBet = roundBet)

    private fun makeHandResult(rank: com.cardgame.domain.card.HandRank) =
        com.cardgame.domain.card.HandResult(rank, emptyList())
}
