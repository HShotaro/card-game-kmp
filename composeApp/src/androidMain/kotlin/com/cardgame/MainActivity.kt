package com.cardgame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.cardgame.di.androidModules
import org.koin.compose.KoinApplication

/**
 * Android のエントリポイント。Koin を初期化し [CardGameApp] を表示する。
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KoinApplication(application = { modules(androidModules()) }) {
                CardGameApp()
            }
        }
    }
}
