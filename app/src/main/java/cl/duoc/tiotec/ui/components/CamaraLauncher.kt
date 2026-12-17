package cl.duoc.tiotec.ui.components

import androidx.compose.runtime.Composable
import cl.duoc.tiotec.nativo.BotonTomarFoto

/**
 * Componente UI para integración de cámara declarativa en Compose.
 * Delega directamente en [cl.duoc.tiotec.nativo.BotonTomarFoto], donde vive el flujo real
 * con solicitud de permisos en tiempo de ejecución y almacenamiento interno de la fotografía.
 */
@Composable
fun CamaraLauncherBoton(
    onFotoTomada: (String) -> Unit
) {
    BotonTomarFoto(onFotoTomada = onFotoTomada)
}
