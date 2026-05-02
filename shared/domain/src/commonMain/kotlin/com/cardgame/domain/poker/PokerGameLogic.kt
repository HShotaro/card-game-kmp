package com.cardgame.domain.poker

import com.cardgame.domain.card.HandResult

/**
 * ゲームロジック計算に必要な最小限のプレイヤー情報。
 * サーバー・クライアント双方の純粋関数で使用する。
 *
 * @property userId プレイヤーの識別子
 * @property isActive フォールドしていない場合 `true`
 * @property roundBet 現在のベッティングラウンドで支払ったチップ合計
 */
data class PlayerSeat(
    val userId: String,
    val isActive: Boolean,
    val roundBet: Int,
)

/**
 * テキサスホールデムのゲームロジックを提供する純粋関数集合。
 * プラットフォーム・フレームワーク非依存であり、サーバーとクライアントで共有される。
 */
object PokerGameLogic {

    /**
     * プレイヤーのシート位置からポジション名を解決する。最大 10 人に対応。
     *
     * @param playerIdx プレイヤーのシートインデックス（参加順）
     * @param btnIdx BTN プレイヤーのシートインデックス
     * @param n 総プレイヤー数
     * @return ポジション名（"BTN" / "SB" / "BB" / "UTG" / "CO" など）
     */
    fun resolvePosition(playerIdx: Int, btnIdx: Int, n: Int): String {
        val rel = (playerIdx - btnIdx + n) % n
        return when (n) {
            2 -> if (rel == 0) "BTN" else "BB"
            else -> when (rel) {
                0 -> "BTN"
                1 -> "SB"
                2 -> "BB"
                3 -> "UTG"    // n=4: rel=3==n-1 でも UTG を優先（CO は存在しない）
                n - 1 -> "CO" // n=5: rel=4==n-1 → CO。n≥6 は rel=3 と重ならない
                4 -> "UTG+1"
                5 -> "MP"
                6 -> "MP+1"
                7 -> "HJ"
                else -> "P$rel"
            }
        }
    }

    /**
     * ポストフロップの最初のアクタを決定する。
     * BTN の左隣（SB 方向）から開始し、最初のアクティブプレイヤーを返す。
     *
     * @param players 全プレイヤーのリスト（参加順）
     * @param btnUserId BTN プレイヤーの userId
     * @return 最初にアクションすべきプレイヤーの userId。アクティブプレイヤーがいない場合は `null`
     */
    fun postFlopFirstActor(players: List<PlayerSeat>, btnUserId: String?): String? {
        val n = players.size
        val btnIdx = players.indexOfFirst { it.userId == btnUserId }.let { if (it < 0) 0 else it }
        val activeIds = players.filter { it.isActive }.map { it.userId }.toSet()
        for (offset in 1..n) {
            val candidate = players[(btnIdx + offset) % n]
            if (candidate.userId in activeIds) return candidate.userId
        }
        return null
    }

    /**
     * 現在のプレイヤーから次のアクティブプレイヤーへターンを進める。
     *
     * @param activePlayers アクティブプレイヤーのリスト（参加順）
     * @param currentUserId 現在アクション中のプレイヤーの userId
     * @return 次のプレイヤーの userId
     */
    fun nextTurn(activePlayers: List<PlayerSeat>, currentUserId: String): String {
        val idx = activePlayers.indexOfFirst { it.userId == currentUserId }
        return if (idx < 0) activePlayers.first().userId
        else activePlayers[(idx + 1) % activePlayers.size].userId
    }

    /**
     * 現在のベッティングラウンドが完了しているかを判定する。
     *
     * 完了条件:
     * - アクティブプレイヤー全員がこのフェーズで少なくとも1回アクションした（actedUserIds に含まれる）
     * - かつ、全員の roundBet が currentBet と一致している
     *
     * @param activePlayers アクティブプレイヤーのリスト
     * @param actedUserIds 現在のフェーズでアクション済みのプレイヤー userId の集合
     * @param currentBet 現在の最高ベット額
     * @return ラウンドが完了している場合 `true`
     */
    fun isRoundComplete(
        activePlayers: List<PlayerSeat>,
        actedUserIds: Set<String>,
        currentBet: Int,
    ): Boolean = activePlayers.isNotEmpty() &&
        activePlayers.all { it.userId in actedUserIds && it.roundBet == currentBet }

    /**
     * ハンドランクとカード強度で2つのハンドを比較する Comparator を返す。
     *
     * 比較ロジック:
     * 1. HandRank の ordinal（大きいほど強い）で比較
     * 2. 同役の場合は bestCards を先頭から1枚ずつランク値で比較（タイブレーカー）
     *
     * @return `Pair<String, HandResult>` の Comparator（first は userId）
     */
    fun handComparator(): Comparator<Pair<String, HandResult>> =
        Comparator { a, b ->
            val rankCmp = a.second.rank.ordinal.compareTo(b.second.rank.ordinal)
            if (rankCmp != 0) return@Comparator rankCmp
            for (i in a.second.bestCards.indices) {
                val cardCmp = (a.second.bestCards.getOrNull(i)?.rank?.value ?: 0)
                    .compareTo(b.second.bestCards.getOrNull(i)?.rank?.value ?: 0)
                if (cardCmp != 0) return@Comparator cardCmp
            }
            0
        }
}
