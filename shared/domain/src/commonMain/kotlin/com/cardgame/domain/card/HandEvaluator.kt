package com.cardgame.domain.card

import kotlinx.serialization.Serializable

@Serializable
enum class HandRank(val displayName: String) {
    HIGH_CARD("ハイカード"),
    ONE_PAIR("ワンペア"),
    TWO_PAIR("ツーペア"),
    THREE_OF_A_KIND("スリーカード"),
    STRAIGHT("ストレート"),
    FLUSH("フラッシュ"),
    FULL_HOUSE("フルハウス"),
    FOUR_OF_A_KIND("フォーカード"),
    STRAIGHT_FLUSH("ストレートフラッシュ"),
    ROYAL_FLUSH("ロイヤルフラッシュ"),
}

@Serializable
data class HandResult(val rank: HandRank, val bestCards: List<Card>)

object HandEvaluator {

    fun evaluate(holeCards: List<Card>, communityCards: List<Card>): HandResult {
        val all = holeCards + communityCards
        return all.combinations(5)
            .map { five -> score(five) }
            .maxWith(compareBy({ it.rank.ordinal }, { it.bestCards.map { c -> c.rank.value }.sum() }))
    }

    private fun score(cards: List<Card>): HandResult {
        val flush = cards.groupBy { it.suit }.values.any { it.size == 5 }
        val straight = isStraight(cards)
        val groups = cards.groupBy { it.rank }.values.sortedByDescending { it.size }
        val sorted = cards.sortedByDescending { it.rank.value }

        return when {
            flush && straight && sorted.first().rank == Rank.ACE -> HandResult(HandRank.ROYAL_FLUSH, sorted)
            flush && straight -> HandResult(HandRank.STRAIGHT_FLUSH, sorted)
            groups[0].size == 4 -> HandResult(HandRank.FOUR_OF_A_KIND, groups.flatten())
            groups[0].size == 3 && groups[1].size == 2 -> HandResult(HandRank.FULL_HOUSE, groups.flatten())
            flush -> HandResult(HandRank.FLUSH, sorted)
            straight -> HandResult(HandRank.STRAIGHT, sorted)
            groups[0].size == 3 -> HandResult(HandRank.THREE_OF_A_KIND, groups.flatten())
            groups[0].size == 2 && groups[1].size == 2 -> HandResult(HandRank.TWO_PAIR, groups.flatten())
            groups[0].size == 2 -> HandResult(HandRank.ONE_PAIR, groups.flatten())
            else -> HandResult(HandRank.HIGH_CARD, sorted)
        }
    }

    private fun isStraight(cards: List<Card>): Boolean {
        val values = cards.map { it.rank.value }.distinct().sorted()
        if (values.size < 5) return false
        val isNormal = values.last() - values.first() == 4
        // ホイール: A-2-3-4-5
        val isWheel = values == listOf(2, 3, 4, 5, 14)
        return isNormal || isWheel
    }

    private fun <T> List<T>.combinations(size: Int): List<List<T>> {
        if (size == 0) return listOf(emptyList())
        if (isEmpty()) return emptyList()
        val first = first()
        val rest = drop(1)
        return rest.combinations(size - 1).map { listOf(first) + it } + rest.combinations(size)
    }
}
