package ph.edu.auf.emman.yalung.yalungactivity4rpggame.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = RoyalBlue,
    secondary = Gold,
    tertiary = ForestGreen,
    background = JetBlack,
    surface = DarkBlue,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = LightGray,
    onSurface = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = RoyalBlue,
    secondary = Gold,
    tertiary = ForestGreen,
    background = Color(0xFFF2F2F2),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = JetBlack,
    onSurface = Color.Black
)

@Composable
fun BattleGameTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
