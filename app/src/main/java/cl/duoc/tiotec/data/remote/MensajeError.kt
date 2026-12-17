package cl.duoc.tiotec.data.remote

import com.google.gson.JsonParseException
import com.google.gson.JsonSyntaxException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Traduce excepciones técnicas de red, HTTP o parseo a mensajes claros para la UI.
 */
object MensajeError {

    fun desde(e: Throwable): String = when (e) {
        // SocketTimeoutException hereda de InterruptedIOException -> IOException; debe evaluarse antes.
        is SocketTimeoutException -> "El servidor no respondió a tiempo"
        is IOException -> "No se pudo conectar. Revisa que el servidor esté encendido"
        is HttpException -> when (e.code()) {
            400 -> "Los datos enviados no son válidos (error 400)"
            404 -> "El recurso solicitado no existe en el servidor (error 404)"
            in 500..599 -> "Error interno del servidor (${e.code()}). Intenta más tarde"
            else -> "El servidor respondió con error (${e.code()})"
        }
        is JsonSyntaxException, is JsonParseException -> "Respuesta inesperada del servidor"
        is IllegalArgumentException -> "La dirección del servidor no es válida"
        else -> "Ocurrió un error inesperado al comunicarse con el servidor"
    }
}
