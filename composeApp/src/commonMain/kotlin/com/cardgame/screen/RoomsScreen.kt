package com.cardgame.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * ルーム一覧画面。Phase 2-2 rooms フェーズで実装する。
 */
@Composable
fun RoomsScreen() {
    MaterialTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "ルーム一覧（実装予定）",
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}
