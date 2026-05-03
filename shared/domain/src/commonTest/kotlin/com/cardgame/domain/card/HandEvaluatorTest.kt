package com.cardgame.domain.card

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * [HandEvaluator] のユニットテスト。
 *
 * **テスト観点:**
 * - 全手役の判定（ロイヤルフラッシュ〜ハイカード）
 * - ホイールストレート（A-2-3-4-5）
 * - タイブレーカー比較（同役時のキッカー比較）
 */
class HandEvaluatorTest {

    // ── 手役判定 ────────────────────────────────────────────

    @Test fun `ロイヤルフラッシュを正しく判定する`() {
        val hole = listOf(Card(Suit.SPADE, Rank.ACE), Card(Suit.SPADE, Rank.KING))
        val com  = listOf(Card(Suit.SPADE, Rank.QUEEN), Card(Suit.SPADE, Rank.JACK),
                          Card(Suit.SPADE, Rank.TEN), Card(Suit.HEART, Rank.TWO), Card(Suit.HEART, Rank.THREE))
        assertEquals(HandRank.ROYAL_FLUSH, HandEvaluator.evaluate(hole, com).rank)
    }

    @Test fun `ストレートフラッシュを正しく判定する`() {
        val hole = listOf(Card(Suit.HEART, Rank.NINE), Card(Suit.HEART, Rank.EIGHT))
        val com  = listOf(Card(Suit.HEART, Rank.SEVEN), Card(Suit.HEART, Rank.SIX),
                          Card(Suit.HEART, Rank.FIVE), Card(Suit.SPADE, Rank.TWO), Card(Suit.CLUB, Rank.THREE))
        assertEquals(HandRank.STRAIGHT_FLUSH, HandEvaluator.evaluate(hole, com).rank)
    }

    @Test fun `フォーカードを正しく判定する`() {
        val hole = listOf(Card(Suit.SPADE, Rank.ACE), Card(Suit.HEART, Rank.ACE))
        val com  = listOf(Card(Suit.DIAMOND, Rank.ACE), Card(Suit.CLUB, Rank.ACE),
                          Card(Suit.SPADE, Rank.KING), Card(Suit.HEART, Rank.TWO), Card(Suit.CLUB, Rank.THREE))
        assertEquals(HandRank.FOUR_OF_A_KIND, HandEvaluator.evaluate(hole, com).rank)
    }

    @Test fun `フルハウスを正しく判定する`() {
        val hole = listOf(Card(Suit.SPADE, Rank.ACE), Card(Suit.HEART, Rank.ACE))
        val com  = listOf(Card(Suit.DIAMOND, Rank.ACE), Card(Suit.SPADE, Rank.KING),
                          Card(Suit.HEART, Rank.KING), Card(Suit.CLUB, Rank.TWO), Card(Suit.DIAMOND, Rank.THREE))
        assertEquals(HandRank.FULL_HOUSE, HandEvaluator.evaluate(hole, com).rank)
    }

    @Test fun `フラッシュを正しく判定する`() {
        val hole = listOf(Card(Suit.SPADE, Rank.ACE), Card(Suit.SPADE, Rank.JACK))
        val com  = listOf(Card(Suit.SPADE, Rank.EIGHT), Card(Suit.SPADE, Rank.FIVE),
                          Card(Suit.SPADE, Rank.TWO), Card(Suit.HEART, Rank.THREE), Card(Suit.CLUB, Rank.FOUR))
        assertEquals(HandRank.FLUSH, HandEvaluator.evaluate(hole, com).rank)
    }

    @Test fun `ストレートを正しく判定する`() {
        val hole = listOf(Card(Suit.SPADE, Rank.NINE), Card(Suit.HEART, Rank.EIGHT))
        val com  = listOf(Card(Suit.DIAMOND, Rank.SEVEN), Card(Suit.CLUB, Rank.SIX),
                          Card(Suit.SPADE, Rank.FIVE), Card(Suit.HEART, Rank.TWO), Card(Suit.CLUB, Rank.THREE))
        assertEquals(HandRank.STRAIGHT, HandEvaluator.evaluate(hole, com).rank)
    }

    @Test fun `ホイール A-2-3-4-5 をストレートとして判定する`() {
        val hole = listOf(Card(Suit.SPADE, Rank.ACE), Card(Suit.HEART, Rank.TWO))
        val com  = listOf(Card(Suit.DIAMOND, Rank.THREE), Card(Suit.CLUB, Rank.FOUR),
                          Card(Suit.SPADE, Rank.FIVE), Card(Suit.HEART, Rank.NINE), Card(Suit.CLUB, Rank.KING))
        assertEquals(HandRank.STRAIGHT, HandEvaluator.evaluate(hole, com).rank)
    }

    @Test fun `スリーカードを正しく判定する`() {
        val hole = listOf(Card(Suit.SPADE, Rank.ACE), Card(Suit.HEART, Rank.ACE))
        val com  = listOf(Card(Suit.DIAMOND, Rank.ACE), Card(Suit.SPADE, Rank.KING),
                          Card(Suit.HEART, Rank.QUEEN), Card(Suit.CLUB, Rank.TWO), Card(Suit.DIAMOND, Rank.THREE))
        assertEquals(HandRank.THREE_OF_A_KIND, HandEvaluator.evaluate(hole, com).rank)
    }

    @Test fun `ツーペアを正しく判定する`() {
        val hole = listOf(Card(Suit.SPADE, Rank.ACE), Card(Suit.HEART, Rank.KING))
        val com  = listOf(Card(Suit.DIAMOND, Rank.ACE), Card(Suit.CLUB, Rank.KING),
                          Card(Suit.SPADE, Rank.QUEEN), Card(Suit.HEART, Rank.TWO), Card(Suit.CLUB, Rank.THREE))
        assertEquals(HandRank.TWO_PAIR, HandEvaluator.evaluate(hole, com).rank)
    }

    @Test fun `ワンペアを正しく判定する`() {
        val hole = listOf(Card(Suit.SPADE, Rank.ACE), Card(Suit.HEART, Rank.ACE))
        val com  = listOf(Card(Suit.DIAMOND, Rank.TWO), Card(Suit.CLUB, Rank.FIVE),
                          Card(Suit.SPADE, Rank.NINE), Card(Suit.HEART, Rank.JACK), Card(Suit.CLUB, Rank.KING))
        assertEquals(HandRank.ONE_PAIR, HandEvaluator.evaluate(hole, com).rank)
    }

    // ── タイブレーカー比較 ───────────────────────────────────

    @Test fun `高いストレートが低いストレートに勝つ（バグ再現ケース）`() {
        // コミュニティ: 6-7-8-9-10
        // A(7,4) → 6-7-8-9-10（10高）  B(J,Q) → 8-9-10-J-Q（Q高）← 勝つべき
        val com = listOf(Card(Suit.SPADE, Rank.SIX), Card(Suit.HEART, Rank.SEVEN),
                         Card(Suit.DIAMOND, Rank.EIGHT), Card(Suit.CLUB, Rank.NINE), Card(Suit.SPADE, Rank.TEN))
        val handA = HandEvaluator.evaluate(
            listOf(Card(Suit.HEART, Rank.SEVEN), Card(Suit.DIAMOND, Rank.FOUR)), com)
        val handB = HandEvaluator.evaluate(
            listOf(Card(Suit.CLUB, Rank.JACK), Card(Suit.HEART, Rank.QUEEN)), com)
        assertEquals(HandRank.STRAIGHT, handA.rank)
        assertEquals(HandRank.STRAIGHT, handB.rank)
        assertTrue(handB.bestCards.first().rank.value > handA.bestCards.first().rank.value,
            "B の Q 高ストレートは A の 10 高ストレートより強いはず")
    }

    @Test fun `A ハイフラッシュが K ハイフラッシュに勝つ`() {
        val com = listOf(Card(Suit.HEART, Rank.TWO), Card(Suit.HEART, Rank.FIVE),
                         Card(Suit.HEART, Rank.EIGHT), Card(Suit.SPADE, Rank.THREE), Card(Suit.CLUB, Rank.FOUR))
        val aceHigh  = HandEvaluator.evaluate(listOf(Card(Suit.HEART, Rank.ACE),  Card(Suit.HEART, Rank.JACK)), com)
        val kingHigh = HandEvaluator.evaluate(listOf(Card(Suit.HEART, Rank.KING), Card(Suit.HEART, Rank.NINE)), com)
        assertEquals(HandRank.FLUSH, aceHigh.rank)
        assertEquals(HandRank.FLUSH, kingHigh.rank)
        assertTrue(aceHigh.bestCards.first().rank.value > kingHigh.bestCards.first().rank.value)
    }

    @Test fun `A ペアが K ペアに勝つ`() {
        val com = listOf(Card(Suit.SPADE, Rank.TWO), Card(Suit.HEART, Rank.FIVE),
                         Card(Suit.DIAMOND, Rank.NINE), Card(Suit.CLUB, Rank.JACK), Card(Suit.SPADE, Rank.THREE))
        val acePair  = HandEvaluator.evaluate(listOf(Card(Suit.HEART, Rank.ACE),  Card(Suit.DIAMOND, Rank.ACE)),  com)
        val kingPair = HandEvaluator.evaluate(listOf(Card(Suit.HEART, Rank.KING), Card(Suit.DIAMOND, Rank.KING)), com)
        assertEquals(HandRank.ONE_PAIR, acePair.rank)
        assertEquals(HandRank.ONE_PAIR, kingPair.rank)
        assertTrue(acePair.bestCards.first().rank.value > kingPair.bestCards.first().rank.value)
    }

    @Test fun `同ペアでキッカーが大きい方が勝つ`() {
        val com = listOf(Card(Suit.SPADE, Rank.ACE), Card(Suit.HEART, Rank.KING),
                         Card(Suit.DIAMOND, Rank.TWO), Card(Suit.CLUB, Rank.THREE), Card(Suit.SPADE, Rank.FOUR))
        val strong = HandEvaluator.evaluate(listOf(Card(Suit.HEART, Rank.ACE), Card(Suit.DIAMOND, Rank.QUEEN)), com)
        val weak   = HandEvaluator.evaluate(listOf(Card(Suit.CLUB,  Rank.ACE), Card(Suit.DIAMOND, Rank.JACK)),  com)
        assertEquals(HandRank.ONE_PAIR, strong.rank)
        assertEquals(HandRank.ONE_PAIR, weak.rank)
        assertTrue(strong.bestCards.sumOf { it.rank.value } > weak.bestCards.sumOf { it.rank.value },
            "Q キッカー > J キッカー")
    }

    @Test fun `ツーペアがワンペアに勝つ`() {
        val com = listOf(Card(Suit.SPADE, Rank.ACE), Card(Suit.HEART, Rank.KING),
                         Card(Suit.DIAMOND, Rank.TWO), Card(Suit.CLUB, Rank.THREE), Card(Suit.SPADE, Rank.FOUR))
        val twoPair = HandEvaluator.evaluate(listOf(Card(Suit.HEART, Rank.ACE),  Card(Suit.DIAMOND, Rank.KING)), com)
        val onePair = HandEvaluator.evaluate(listOf(Card(Suit.CLUB,  Rank.ACE),  Card(Suit.DIAMOND, Rank.JACK)), com)
        assertEquals(HandRank.TWO_PAIR, twoPair.rank)
        assertEquals(HandRank.ONE_PAIR, onePair.rank)
        assertTrue(twoPair.rank.ordinal > onePair.rank.ordinal)
    }
}
