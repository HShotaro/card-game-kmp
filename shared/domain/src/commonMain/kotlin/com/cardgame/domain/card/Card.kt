package com.cardgame.domain.card

import kotlinx.serialization.Serializable

@Serializable
enum class Suit(val symbol: String) {
    SPADE("♠"), HEART("♥"), DIAMOND("♦"), CLUB("♣")
}

@Serializable
enum class Rank(val value: Int, val symbol: String) {
    TWO(2, "2"), THREE(3, "3"), FOUR(4, "4"), FIVE(5, "5"),
    SIX(6, "6"), SEVEN(7, "7"), EIGHT(8, "8"), NINE(9, "9"),
    TEN(10, "10"), JACK(11, "J"), QUEEN(12, "Q"), KING(13, "K"), ACE(14, "A")
}

@Serializable
data class Card(val suit: Suit, val rank: Rank) {
    override fun toString(): String = "${suit.symbol}${rank.symbol}"
}

fun createDeck(): List<Card> = Suit.entries.flatMap { suit ->
    Rank.entries.map { rank -> Card(suit, rank) }
}
