package com.cardgame.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import cardgamekmp.composeapp.generated.resources.NotoSansJP_Regular
import cardgamekmp.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.Font

/**
 * アプリ全体で使用する MaterialTheme ラッパー。
 * Noto Sans JP を読み込み、日本語を正しく表示する。
 */
@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val notoSansJp = FontFamily(
        Font(Res.font.NotoSansJP_Regular, weight = FontWeight.Normal),
    )
    val typography = Typography().run {
        copy(
            displayLarge = displayLarge.copy(fontFamily = notoSansJp),
            displayMedium = displayMedium.copy(fontFamily = notoSansJp),
            displaySmall = displaySmall.copy(fontFamily = notoSansJp),
            headlineLarge = headlineLarge.copy(fontFamily = notoSansJp),
            headlineMedium = headlineMedium.copy(fontFamily = notoSansJp),
            headlineSmall = headlineSmall.copy(fontFamily = notoSansJp),
            titleLarge = titleLarge.copy(fontFamily = notoSansJp),
            titleMedium = titleMedium.copy(fontFamily = notoSansJp),
            titleSmall = titleSmall.copy(fontFamily = notoSansJp),
            bodyLarge = bodyLarge.copy(fontFamily = notoSansJp),
            bodyMedium = bodyMedium.copy(fontFamily = notoSansJp),
            bodySmall = bodySmall.copy(fontFamily = notoSansJp),
            labelLarge = labelLarge.copy(fontFamily = notoSansJp),
            labelMedium = labelMedium.copy(fontFamily = notoSansJp),
            labelSmall = labelSmall.copy(fontFamily = notoSansJp),
        )
    }
    MaterialTheme(typography = typography, content = content)
}
