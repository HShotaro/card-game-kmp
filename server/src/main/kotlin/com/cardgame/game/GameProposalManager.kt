package com.cardgame.game

import java.util.concurrent.ConcurrentHashMap
import java.util.Collections

/**
 * ルームごとのゲーム開始・再戦提案状態をメモリ上で管理するクラス。
 * 提案は DB に永続化せず、サーバー再起動で消去される（ゲーム中の一時状態のため許容）。
 */
class GameProposalManager {

    /**
     * ゲーム開始・再戦の提案状態。
     *
     * @property proposerUserId 提案したプレイヤーの userId
     * @property smallBlind 提案されたスモールブラインド額
     * @property bigBlind 提案されたビッグブラインド額
     * @property isRestart 再戦（FINISHED フェーズからの提案）の場合 `true`
     * @property readyUserIds 「準備完了」を押したプレイヤーの userId セット
     */
    data class Proposal(
        val proposerUserId: String,
        val smallBlind: Int,
        val bigBlind: Int,
        val isRestart: Boolean,
        val readyUserIds: MutableSet<String> = Collections.synchronizedSet(mutableSetOf()),
    )

    private val proposals = ConcurrentHashMap<String, Proposal>()

    /**
     * 指定ルームに新しい提案を登録する。既存の提案は上書きされる。
     *
     * @param roomId 対象ルームの識別子
     * @param proposerUserId 提案者の userId
     * @param smallBlind スモールブラインド額
     * @param bigBlind ビッグブラインド額
     * @return 登録された [Proposal]
     */
    fun propose(roomId: String, proposerUserId: String, smallBlind: Int, bigBlind: Int, isRestart: Boolean): Proposal {
        val proposal = Proposal(proposerUserId, smallBlind, bigBlind, isRestart)
        proposals[roomId] = proposal
        return proposal
    }

    /**
     * 指定プレイヤーを準備完了としてマークする。
     *
     * @param roomId 対象ルームの識別子
     * @param userId 準備完了にするプレイヤーの userId
     * @return 更新後の [Proposal]。提案が存在しない場合は `null`
     */
    fun markReady(roomId: String, userId: String): Proposal? {
        val proposal = proposals[roomId] ?: return null
        proposal.readyUserIds.add(userId)
        return proposal
    }

    /**
     * 指定ルームの提案を取得する。
     *
     * @param roomId 対象ルームの識別子
     * @return 現在の [Proposal]。存在しない場合は `null`
     */
    fun getProposal(roomId: String): Proposal? = proposals[roomId]

    /**
     * 指定ルームの提案をクリアする。ゲーム開始後または部屋解散時に呼び出す。
     *
     * @param roomId 対象ルームの識別子
     */
    fun clearProposal(roomId: String) {
        proposals.remove(roomId)
    }
}
