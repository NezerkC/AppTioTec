package cl.duoc.tiotec.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = TioTecBlue80,
    onPrimary = TioTecBlue20,
    primaryContainer = TioTecBlue30,
    onPrimaryContainer = TioTecBlue90,
    secondary = TioTecTeal80,
    onSecondary = TioTecTeal20,
    secondaryContainer = TioTecTeal30,
    onSecondaryContainer = TioTecTeal90,
    tertiary = TioTecAmber80,
    onTertiary = TioTecAmber20,
    tertiaryContainer = TioTecAmber30,
    onTertiaryContainer = TioTecAmber90,
    error = TioTecRed80,
    onError = TioTecRed20,
    errorContainer = TioTecRed30,
    onErrorContainer = TioTecRed90,
    background = TioTecNeutralDarkSurface,
    onBackground = TioTecNeutral90,
    surface = TioTecNeutralDarkSurface,
    onSurface = TioTecNeutral90,
    surfaceVariant = TioTecNeutralVariant30,
    onSurfaceVariant = TioTecNeutralVariant80,
    outline = TioTecNeutralVariant60
)

private val LightColorScheme = lightColorScheme(
    primary = TioTecBlue40,
    onPrimary = Color.White,
    primaryContainer = TioTecBlue90,
    onPrimaryContainer = TioTecBlue10,
    secondary = TioTecTeal40,
    onSecondary = Color.White,
    secondaryContainer = TioTecTeal90,
    onSecondaryContainer = TioTecTeal10,
    tertiary = TioTecAmber40,
    onTertiary = Color.White,
    tertiaryContainer = TioTecAmber90,
    onTertiaryContainer = TioTecAmber10,
    error = TioTecRed40,
    onError = Color.White,
    errorContainer = TioTecRed90,
    onErrorContainer = TioTecRed10,
    background = TioTecNeutral99,
    onBackground = TioTecNeutral10,
    surface = TioTecNeutral99,
    onSurface = TioTecNeutral10,
    surfaceVariant = TioTecNeutralVariant90,
    onSurfaceVariant = TioTecNeutralVariant30,
    outline = TioTecNeutralVariant50
)

/**
 * Tema Material Design 3 propio de TíoTec Preventivo.
 *
 * @param dynamicColor Desactivado por defecto (`false`) porque TíoTec utiliza una identidad
 * visual propia (azul ciber-confianza, teal preventivo y ámbar alerta) en lugar de heredar
 * colores del fondo de pantalla del sistema, preservando contraste WCAG AA y jerarquía MD3
 * consistente en todos los dispositivos.
 */
@Composable
fun AppTioTecTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
