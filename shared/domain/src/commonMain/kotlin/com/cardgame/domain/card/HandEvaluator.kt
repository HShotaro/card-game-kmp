package com.cardgame.domain.card

import kotlinx.serialization.Serializable

/**
 * ポーカーの手役の強さを表す列挙型。
 * ordinal が大きいほど強い役。
 *
 * @property displayName 日本語表示名
 */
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

/**
 * 手役の評価結果を保持するデータクラス。
 *
 * @property rank 判定された手役の種類
 * @property bestCards 手役を構成する最強の 5 枚（比較用に強い順にソート済み）
 */
@Serializable
data class HandResult(val rank: HandRank, val bestCards: List<Card>)

/**
 * ホールカードとコミュニティカードから最強の 5 枚手役を評価するオブジェクト。
 *
 * 7 枚の全組み合わせ（C(7,5) = 21 通り）を評価し、最も強い手役を返す。
 */
object HandEvaluator {

    /**
     * ホールカードとコミュニティカードを合わせた 7 枚から最強の手役を評価する。
     *
     * @param holeCards プレイヤーのホールカード（2 枚）
     * @param communityCards コミュニティカード（3〜5 枚）
     * @return 最強の [HandResult]
     */
    fun evaluate(holeCards: List<Card>, communityCards: List<Card>): HandResult {
        val all = holeCards + communityCards
        return all.combinations(5)
            .map { five -> score(five) }
            .maxWith(compareBy({ it.rank.ordinal }, { it.bestCards.map { c -> c.rank.value }.sum() }))
    }

    /**
     * 5 枚のカードリストに対して手役を判定する。
     *
     * @param cards 評価対象の 5 枚
     * @return 判定結果の [HandResult]
     */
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

    /**
     * 5 枚のカードがストレートを形成するかを判定する。
     * A-2-3-4-5（ホイール）も有効なストレートとして扱う。
     *
     * @param cards 評価対象の 5 枚
     * @return ストレートが成立する場合 `true`
     */
    private fun isStraight(cards: List<Card>): Boolean {
        val values = cards.map { it.rank.value }.distinct().sorted()
        if (values.size < 5) return false
        val isNormal = values.last() - values.first() == 4
        // ホイール: A(14) を 1 として扱う A-2-3-4-5
        val isWheel = values == listOf(2, 3, 4, 5, 14)
        return isNormal || isWheel
    }

    /**
     * リストから指定サイズの全組み合わせを再帰的に生成する。
     *
     * @param size 組み合わせのサイズ
     * @return 全組み合わせのリスト
     */
    private fun <T> List<T>.combinations(size: Int): List<List<T>> {
        if (size == 0) return listOf(emptyList())
        if (isEmpty()) return emptyList()
        val first = first()
        val rest = drop(1)
        return rest.combinations(size - 1).map { listOf(first) + it } + rest.combinations(size)
    }
}
