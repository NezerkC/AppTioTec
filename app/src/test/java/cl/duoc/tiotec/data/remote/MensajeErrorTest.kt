package cl.duoc.tiotec.data.remote

import com.google.gson.JsonParseException
import com.google.gson.JsonSyntaxException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class MensajeErrorTest {

    private fun httpException(code: Int): HttpException =
        HttpException(Response.error<Any>(code, "".toResponseBody(null)))

    @Test
    fun desde_socketTimeoutException_retornaMensajeTimeout() {
        assertEquals(
            "El servidor no respondió a tiempo",
            MensajeError.desde(SocketTimeoutException("timeout"))
        )
    }

    @Test
    fun desde_connectException_retornaMensajeConexion() {
        assertEquals(
            "No se pudo conectar. Revisa que el servidor esté encendido",
            MensajeError.desde(ConnectException("Failed to connect to /10.0.2.2:8080"))
        )
    }

    @Test
    fun desde_unknownHostException_retornaMensajeConexion() {
        assertEquals(
            "No se pudo conectar. Revisa que el servidor esté encendido",
            MensajeError.desde(UnknownHostException("Unable to resolve host"))
        )
    }

    @Test
    fun desde_ioException_retornaMensajeConexion() {
        assertEquals(
            "No se pudo conectar. Revisa que el servidor esté encendido",
            MensajeError.desde(IOException("Network unreachable"))
        )
    }

    @Test
    fun desde_httpException400_retornaMensajeDatosInvalidos() {
        assertEquals(
            "Los datos enviados no son válidos (error 400)",
            MensajeError.desde(httpException(400))
        )
    }

    @Test
    fun desde_httpException404_retornaMensajeRecursoNoExiste() {
        assertEquals(
            "El recurso solicitado no existe en el servidor (error 404)",
            MensajeError.desde(httpException(404))
        )
    }

    @Test
    fun desde_httpException500_retornaMensajeErrorInterno() {
        assertEquals(
            "Error interno del servidor (500). Intenta más tarde",
            MensajeError.desde(httpException(500))
        )
    }

    @Test
    fun desde_httpException503_retornaMensajeErrorInterno() {
        assertEquals(
            "Error interno del servidor (503). Intenta más tarde",
            MensajeError.desde(httpException(503))
        )
    }

    @Test
    fun desde_httpExceptionOtroCodigo_retornaMensajeGenericoHttp() {
        assertEquals(
            "El servidor respondió con error (403)",
            MensajeError.desde(httpException(403))
        )
    }

    @Test
    fun desde_jsonSyntaxException_retornaMensajeRespuestaInesperada() {
        assertEquals(
            "Respuesta inesperada del servidor",
            MensajeError.desde(JsonSyntaxException("Expected BEGIN_OBJECT"))
        )
    }

    @Test
    fun desde_jsonParseException_retornaMensajeRespuestaInesperada() {
        assertEquals(
            "Respuesta inesperada del servidor",
            MensajeError.desde(JsonParseException("Invalid JSON"))
        )
    }

    @Test
    fun desde_illegalArgumentException_retornaMensajeUrlInvalida() {
        assertEquals(
            "La dirección del servidor no es válida",
            MensajeError.desde(IllegalArgumentException("Expected URL scheme"))
        )
    }

    @Test
    fun desde_excepcionDesconocida_retornaMensajeFallback() {
        assertEquals(
            "Ocurrió un error inesperado al comunicarse con el servidor",
            MensajeError.desde(RuntimeException("Fallo interno"))
        )
    }
}
