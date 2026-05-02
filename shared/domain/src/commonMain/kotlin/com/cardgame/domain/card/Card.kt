package com.cardgame.domain.card

import kotlinx.serialization.Serializable

/**
 * トランプのスートを表す列挙型。
 *
 * @property symbol 画面表示用のシンボル文字（♠ / ♥ / ♦ / ♣）
 */
@Serializable
enum class Suit(val symbol: String) {
    SPADE("♠"), HEART("♥"), DIAMOND("♦"), CLUB("♣")
}

/**
 * トランプのランク（数字・絵札）を表す列挙型。
 *
 * @property value 手役比較に使用する数値。TWO=2 〜 ACE=14。
 * @property symbol 画面表示用の文字列
 */
@Serializable
enum class Rank(val value: Int, val symbol: String) {
    TWO(2, "2"), THREE(3, "3"), FOUR(4, "4"), FIVE(5, "5"),
    SIX(6, "6"), SEVEN(7, "7"), EIGHT(8, "8"), NINE(9, "9"),
    TEN(10, "10"), JACK(11, "J"), QUEEN(12, "Q"), KING(13, "K"), ACE(14, "A")
}

/**
 * 1枚のトランプカードを表すデータクラス。
 *
 * @property suit カードのスート
 * @property rank カードのランク
 */
@Serializable
data class Card(val suit: Suit, val rank: Rank) {
    /** 表示用文字列（例: ♠A, ♥K）を返す。 */
    override fun toString(): String = "${suit.symbol}${rank.symbol}"
}

/**
 * シャッフル前の標準 52 枚デッキを生成する。
 *
 * @return 全スート × 全ランクの組み合わせ 52 枚のリスト
 */
fun createDeck(): List<Card> = Suit.entries.flatMap { suit ->
    Rank.entries.map { rank -> Card(suit, rank) }
}
