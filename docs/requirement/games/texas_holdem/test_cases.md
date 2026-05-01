# Texas Hold'em テストケース

## HandEvaluator — 手役判定

| テスト名 | ホールカード | コミュニティカード | 期待する役 |
|---|---|---|---|
| ロイヤルフラッシュ | ♠A ♠K | ♠Q ♠J ♠10 ♥2 ♥3 | ROYAL_FLUSH |
| ストレートフラッシュ | ♥9 ♥8 | ♥7 ♥6 ♥5 ♠2 ♣3 | STRAIGHT_FLUSH |
| フォーカード | ♠A ♥A | ♦A ♣A ♠K ♥2 ♣3 | FOUR_OF_A_KIND |
| フルハウス | ♠A ♥A | ♦A ♠K ♥K ♣2 ♦3 | FULL_HOUSE |
| フラッシュ | ♠A ♠J | ♠8 ♠5 ♠2 ♥3 ♣4 | FLUSH |
| ストレート（通常） | ♠9 ♥8 | ♦7 ♣6 ♠5 ♥2 ♣3 | STRAIGHT |
| ストレート（ホイール A-2-3-4-5） | ♠A ♥2 | ♦3 ♣4 ♠5 ♥9 ♣K | STRAIGHT |
| スリーカード | ♠A ♥A | ♦A ♠K ♥Q ♣2 ♦3 | THREE_OF_A_KIND |
| ツーペア | ♠A ♥K | ♦A ♣K ♠Q ♥2 ♣3 | TWO_PAIR |
| ワンペア | ♠A ♥A | ♦2 ♣5 ♠9 ♥J ♣K | ONE_PAIR |
| ハイカード | ♠A ♥J | ♦8 ♣5 ♠2 ♥7 ♣3 | HIGH_CARD |

## HandEvaluator — タイブレーカー比較

| テスト名 | 内容 | 期待結果 |
|---|---|---|
| ストレート高低比較 | 8-9-10-J-Q vs 6-7-8-9-10 | Q 高ストレートが勝つ |
| フラッシュ高低比較 | A ハイフラッシュ vs K ハイフラッシュ | A ハイが勝つ |
| 同ペア・キッカー比較 | A ペア + Q キッカー vs A ペア + J キッカー | Q キッカーが勝つ |
| ワンペア vs ツーペア | 同じコミュニティカード | ツーペアが勝つ |

---

## ポジション割り当て

| テスト名 | 人数 | BTN | 期待するポジション |
|---|---|---|---|
| 2人・初回 | 2 | null（index 0） | [BTN, BB] |
| 2人・BTN 指定 | 2 | "B" | B=BTN, A=BB |
| 3人・初回 | 3 | null | [BTN, SB, BB] |
| 3人・BTN 末尾でローテーション | 3 | "C" | C=BTN, A=SB, B=BB |
| 2人・ブラインド支払い | 2 | "A" | A: chips-SB, B: chips-BB |
| 3人・ブラインド支払い | 3 | "A" | A: chips 変化なし, B: chips-SB, C: chips-BB |

---

## ベッティングアクション

| テスト名 | 状況 | アクション | 期待結果 |
|---|---|---|---|
| 自分のターンでない | currentTurn ≠ userId | CHECK | BadRequest |
| FOLD — 非アクティブ化 | 通常 | FOLD | isActive=false |
| FOLD — 1人残り自動終了 | 2人で A が FOLD | FOLD | phase=FINISHED, B がポット受取 |
| CHECK 成功 | currentBet=0 | CHECK | ターンが次プレイヤーへ |
| CHECK 失敗 | currentBet > roundBet | CHECK | BadRequest |
| CALL | currentBet=100, roundBet=0 | CALL | chips-100, pot+100 |
| BET 成功 | currentBet=0 | BET(200) | currentBet=200, pot+200 |
| BET 失敗 | currentBet > 0 | BET(50) | BadRequest |
| RAISE 成功 | currentBet=100 | RAISE(300) | currentBet=300 |
| RAISE 失敗 | currentBet=100 | RAISE(100) | BadRequest（同額以下） |

---

## ラウンド完了・自動フェーズ進行

| テスト名 | 状況 | 期待結果 |
|---|---|---|
| 全員チェック → フロップ | PREFLOP, 2人, 全員 CHECK | phase=FLOP へ自動進行 |
| BB オプション未行動 | A が CALL 後, B は BB で未行動 | ラウンド未完了, B のターン |
| フォールドで1人残り | 3人 → 2人フォールド | 即時 FINISHED |
| RIVER 全員アクション → ショーダウン | RIVER, 全員アクション済み | FINISHED, winner 算出 |

---

## 再戦

| テスト名 | 状況 | 期待結果 |
|---|---|---|
| BTN ローテーション 2人 | BTN=A | 次の BTN=B |
| BTN ローテーション 3人・末尾 | BTN=C | 次の BTN=A（循環） |
| player_actions 削除 | 再戦後 | deleteByGameId が呼ばれる |
| チップ引き継ぎ | A=1500, B=500 | 再戦後もそのまま |
| プレイヤー状態リセット | holeCards に値あり, isActive=false | holeCards="", isActive=true, position=null |
| FINISHED 以外で restart | phase=RIVER | BadRequest |

---

## WebSocket

| テスト名 | 内容 | 期待結果 |
|---|---|---|
| 接続時 STATE_UPDATE | JOIN 後 | 現在のゲーム状態を受信 |
| アクション後 STATE_UPDATE | ACTION 送信後 | 全接続クライアントへブロードキャスト |
| 自分の holeCards のみ | STATE_UPDATE 受信 | 相手の holeCards は空配列 |
| ショーダウン時 | GAME_END 受信 | 全員の holeCards が含まれる |
| 不正トークン | WS 接続時 | 接続拒否（401）|
| 切断・再接続 | クライアント切断後に再接続 | 最新状態を再送 |
