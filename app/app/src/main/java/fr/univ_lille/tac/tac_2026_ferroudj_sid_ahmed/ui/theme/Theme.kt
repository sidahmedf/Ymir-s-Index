package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = OnPrimaryBlue,

    secondary = SecondaryBlue,
    onSecondary = OnSecondaryBlue,

    background = AppBackground,
    onBackground = OnBackgroundText,

    surface = SurfaceBlue,
    onSurface = OnSurfaceBlue,

    error = ErrorRed,
    onError = OnErrorRed
)

@Composable
fun TAC_2026_Ferroudj_Sid_AhmedTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
