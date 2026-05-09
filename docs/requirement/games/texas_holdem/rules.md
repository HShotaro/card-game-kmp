# Texas Hold'em ルール仕様

## ゲームの流れ

```
WAITING → PREFLOP → FLOP → TURN → RIVER → FINISHED
```

各フェーズ間にベッティングラウンドがある。全アクティブプレイヤーのアクションが揃い、かつベット額が一致した時点で自動的に次のフェーズへ進む。

---

## ポジション

| 人数 | ポジション（左から順） |
|---|---|
| 2人 | BTN(=SB), BB |
| 3人 | BTN, SB, BB |
| 4人 | BTN, SB, BB, UTG |
| 5人 | BTN, SB, BB, UTG, CO |
| 6人以上 | BTN, SB, BB, UTG, UTG+1, MP..., HJ, CO |

- ゲーム終了後、BTN が1席左（時計回り）へローテーション
- 最大10人まで対応

---

## ブラインド

| | デフォルト | タイミング |
|---|---|---|
| スモールブラインド (SB) | 5チップ | プリフロップ開始時に自動支払い |
| ビッグブラインド (BB) | 10チップ | プリフロップ開始時に自動支払い |

- ゲーム開始前に変更可能（BB ≥ SB の制約あり）
- 2人ゲームでは BTN = SB として扱い BTN が SB を支払う

---

## アクション

| アクション | 条件 | 効果 |
|---|---|---|
| FOLD | いつでも可 | 手札放棄、ポット権利喪失 |
| CHECK | currentBet ≤ 自分の roundBet | パス |
| CALL | currentBet > 自分の roundBet | 差額を支払いベット額に合わせる |
| BET | currentBet = 0 | 新たにベット額を設定 |
| RAISE | currentBet > 0 かつ amount > currentBet | ベット額を引き上げる |

---

## 行動順

**プリフロップ:**
- 2人: BTN → BB（BB オプション）
- 3人以上: UTG → … → BTN → SB → BB（BB オプション）

**ポストフロップ（フロップ・ターン・リバー）:**
- SB（BTN の左隣）から開始、BTN が最後

**BB オプション（ライブブラインド）:**
プリフロップでレイズがなかった場合、BB は最後にチェックまたはレイズを選択できる。BB が未行動の間はラウンド完了としない。

---

## 手役（強い順）

| 順位 | 役名 | 説明 |
|---|---|---|
| 1 | ロイヤルフラッシュ | 同スートの A-K-Q-J-10 |
| 2 | ストレートフラッシュ | 同スートの連続5枚 |
| 3 | フォーカード | 同ランク4枚 |
| 4 | フルハウス | スリーカード + ワンペア |
| 5 | フラッシュ | 同スート5枚 |
| 6 | ストレート | 連続5枚（A-2-3-4-5 ホイール含む） |
| 7 | スリーカード | 同ランク3枚 |
| 8 | ツーペア | ペア × 2 |
| 9 | ワンペア | ペア × 1 |
| 10 | ハイカード | 上記に該当なし |

**タイブレーカー:** 同役時はカードを強い順に1枚ずつ比較。キッカーも対象。

**ホイール:** A-2-3-4-5 のストレート。エースを1として扱う。6高のストレートに負ける。

---

## チップ管理

- 初期チップ: 1000
- ポット: ブラインドとベットで積み上がる
- ショーダウン勝者またはフォールドで最後の1人がポットを獲得
- チップは再戦時も引き継がれる（リセットなし）

---

## 自動終了

アクティブプレイヤーが1人だけ残った場合、ショーダウンなしで即時終了。最後の1人がポットを獲得。

---

## 再戦ルール

- チップを引き継いだ状態で WAITING フェーズに戻る
- BTN が次のプレイヤーへローテーション
- アクション履歴をリセット（旧アクションによる誤判定を防ぐ）
- ブラインド額は再設定可能

---

## 拡張設計

新しいカードゲームは以下のインターフェースを実装する:

```kotlin
interface CardGame<S : GameState, A : GameAction> {
    fun initialize(playerIds: List<String>, settings: GameSettings): S
    fun applyAction(state: S, userId: String, action: A): ActionResult<S>
    fun isTerminal(state: S): Boolean
    fun getWinner(state: S): WinResult
}
```

---

## 画面仕様

Texas Hold'em ポーカーのゲーム画面。WebSocket でリアルタイムにゲーム状態を受信し、アクションを送信する。

### UI 要件
| コンポーネント | 説明 |
|---|---|
| フェーズヘッダー | フェーズ名・ポット額・現在ベット額 |
| コミュニティカード | 0〜5枚（未公開は裏向き） |
| ホールカード | 自分の手札（相手は裏向き、ショーダウン時のみ全員公開） |
| プレイヤー一覧 | ポジション・チップ数・ターン表示 |
| アクションパネル | FOLD / CHECK / CALL / BET / RAISE（自分のターン時のみ） |
| ベット額入力 | BET / RAISE 時のチップ額入力 |
| ショーダウン結果 | 勝者・手役・ベストカード |
| ブラインド設定 | WAITING フェーズ時の SB / BB 設定 |

### WebSocket ライフサイクル
```
画面表示 → connect(roomId) / 画面非表示 → disconnect()
```

### 画面遷移
```
ロビーに戻る → ルーム一覧
再戦         → WAITING フェーズに戻る（同画面内）
```

### プラットフォーム固有
- **Android / Web**: `GameScreen.kt`（commonMain）で共有。`LaunchedEffect` で接続、`DisposableEffect` で切断
- **iOS**: `PokerGameViewModelInterface` を `@KmpObservableViewModel` + `@KmpForwardAll` で Swift に公開。`onAppear` / `onDisappear` でライフサイクル管理
- **Web**: URL `/rooms/{id}`（ブックマーク可能）。タブクローズ時に WebSocket を切断

### アクション可否ルール（フェーズ PREFLOP〜RIVER、自分のターン時のみ）

| アクション | 表示条件 |
|---|---|
| FOLD | 常に表示 |
| CHECK | `currentBet <= myPlayer.roundBet` |
| CALL | `currentBet > myPlayer.roundBet` |
| BET | `currentBet == 0` |
| RAISE | `currentBet > 0` |

### ゲーム開始・再戦の同意フロー（Plan A）

1人がブラインドを設定して「提案」し、全員が「準備完了」を押してから5秒後に自動でゲームが始まる。

```
提案者: SB / BB を設定して「ゲーム開始を提案」ボタンを押す
    ↓
全員に提案内容（SB / BB）と「準備完了」ボタンが表示される
    ↓
各プレイヤーが「準備完了」を押す（提案者を含む）
    ↓
全員が押した瞬間 → 5秒カウントダウン開始（全員に表示）
    ↓
カウントダウン終了 → サーバーが自動でゲーム開始
```

**ビジネスルール:**
- 提案できるのは接続プレイヤーが 2 人以上のとき（WAITING / FINISHED フェーズ両方で有効）
- 提案は1人だけが行う（複数の同時提案は最後のものが有効）
- 提案者は提案と同時に自動で「準備完了」状態になる
- 提案中はキャンセル可能（提案前の状態に戻る）
- カウントダウン中はキャンセル不可（UI 上でキャンセルボタンを非表示）
- カウントダウン中は「ロビーへ戻る」ボタンも非表示
- 再戦（FINISHED フェーズ）でも同じ同意フローを経る

**再戦フロー:**
- ゲーム結果画面で提案者がブラインドを設定して「再戦を提案」を押す
- 全員の準備完了後に GAME_RESET を経て5秒後にゲーム開始

### フェーズ別 UI 動作

| フェーズ / 状態 | 表示すべきコンポーネント |
|---|---|
| WAITING（提案前） | ブラインド設定（SB / BB 入力）と「ゲーム開始を提案」ボタン（接続 ≥ 2 のみ活性） |
| WAITING（提案中） | 提案内容（SB / BB）・準備済みプレイヤー数・「準備完了」ボタン |
| WAITING（カウントダウン中） | 5秒カウントダウン表示（操作不可） |
| PREFLOP〜RIVER | コミュニティカード・ホールカード・アクションパネル（自分のターンのみ活性） |
| FINISHED | ショーダウン結果（勝者・手役・ベストカード）とブラインド設定・「再戦を提案」ボタン |

### 自分のターン判定
- `GameState.currentTurnUserId == myUserId` のとき、アクションパネルを活性化する
- `myUserId` は `TokenStorage.getUserId()` から取得する

---

## spec-review チェックリスト

- [ ] WebSocket メッセージ型（`STATE_UPDATE` / `GAME_END` / `GAME_RESET` / `PROPOSAL` / `PROPOSAL_CANCELLED` / `COUNTDOWN` / `ACTION` 等）が実装と一致している
  - `PROPOSAL` は提案登録・準備完了更新の両方に使用する（`readyUserIds` を毎回更新して再ブロードキャスト）
  - `PROPOSAL_CANCELLED` はキャンセル時にブロードキャストされ、クライアントが `proposal`・`readyUserIds` をクリアする
- [ ] `GAME_RESET` が再戦処理の直前にサーバーからブロードキャストされ、クライアントが受信時に `gameResult` をクリアしている
- [ ] 提案は接続プレイヤーが 2 人以上のときのみ可能である
- [ ] 提案者が提案と同時に自動で準備完了状態になっている
- [ ] `PROPOSAL` 受信時に全員に提案内容（SB / BB）・準備済み人数・「準備完了」ボタン・「キャンセル」ボタンが表示される
- [ ] 全員が「準備完了」を押した後、5秒カウントダウンが表示されてからゲームが自動開始される
- [ ] カウントダウン中はキャンセルボタンと「ロビーへ戻る」ボタンが非表示になっている
- [ ] 再戦時も同じ同意フロー（提案 → 全員準備完了 → カウントダウン → 開始）を経る
- [ ] `PokerGameService.getState` が自分以外の holeCards を空リストで返している（ショーダウン前）
- [ ] ラウンド完了判定・次フェーズ移行が rules と一致している
- [ ] `WsClient.connect` の再接続が指数バックオフ・最大5回で行われている
- [ ] 全フェーズ遷移（WAITING→PREFLOP→FLOP→TURN→RIVER→FINISHED）が実装されている
- [ ] `PokerGameViewModel` が `roomId` をコンストラクタで受け取り、`TokenStorage.getUserId()` で myUserId を取得している
- [ ] `GameState.currentTurnUserId == myUserId` のときのみアクションパネルが活性化されている
- [ ] アクション可否ルール（CHECK / CALL / BET / RAISE の表示条件）が仕様と一致している
- [ ] フェーズ別 UI（WAITING / PREFLOP〜RIVER / FINISHED）が仕様と一致している
- [ ] 画面表示時に WebSocket 接続、画面非表示時に切断されている

## code-review チェックリスト

- [ ] `WsServerMessage` / `WsClientMessage` が `classDiscriminator = "type"` でシリアライズされている
- [ ] `AppJson` が `shared:network` に定義され、サーバーは独自 `ServerJson` を使用している
- [ ] `GameRepositoryImpl`（server）が `newSuspendedTransaction` 内で DB 操作を行っている
- [ ] `PokerGameViewModel` が `viewModelScope` / `onCleared` で WebSocket を切断している
- [ ] `PokerGameViewModel` が Koin `parametersOf(roomId)` で注入されている
- [ ] KDoc が全公開 API に付与されている
