package com.cardgame.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cardgame.domain.room.RoomSummary

/**
 * ルーム一覧の1行アイテム。
 *
 * @param room 表示するルーム情報
 * @param currentUsername ログイン中のユーザー名。作成者と一致する場合に削除ボタンを表示する
 * @param onJoin 参加ボタン押下時のコールバック
 * @param onDelete 削除ボタン押下時のコールバック
 */
@Composable
fun RoomItem(
    room: RoomSummary,
    currentUsername: String,
    onJoin: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = room.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "作成者: ${room.createdBy}　${room.playerCount}/${room.maxPlayers}人　${room.status}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Row {
                    Button(onClick = onJoin) { Text("参加") }
                    if (room.createdBy == currentUsername) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onDelete,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                            ),
                        ) { Text("削除") }
                    }
                }
            }
        }
    }
}
