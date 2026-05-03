package com.cardgame.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * ゲーム画面。Phase 3 で実装する。
 *
 * @param roomId 参加したルームの識別子
 */
@Composable
fun GameScreen(roomId: String) {
    MaterialTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "ゲーム画面（roomId=$roomId、Phase 3 で実装）",
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}
