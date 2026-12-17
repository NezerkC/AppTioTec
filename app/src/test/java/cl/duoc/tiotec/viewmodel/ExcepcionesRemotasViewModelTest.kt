package cl.duoc.tiotec.viewmodel

import cl.duoc.tiotec.data.remote.DiagnosticoHardwareRequestDto
import cl.duoc.tiotec.data.remote.DiagnosticoHardwareResponseDto
import cl.duoc.tiotec.data.remote.DispositivoDto
import cl.duoc.tiotec.data.remote.EndOfLifeApiService
import cl.duoc.tiotec.data.remote.EndOfLifeRespuestaDto
import cl.duoc.tiotec.data.remote.TioTecApiService
import cl.duoc.tiotec.model.DiagnosticoHardwareRegistro
import cl.duoc.tiotec.model.Dispositivo
import cl.duoc.tiotec.model.NivelRiesgo
import cl.duoc.tiotec.model.TipoDispositivo
import cl.duoc.tiotec.repository.TioTecRepository
import com.google.gson.JsonParseException
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException

@OptIn(ExperimentalCoroutinesApi::class)
class ExcepcionesRemotasViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class ApiConError(
        private val proveedorError: () -> Throwable,
        private val respuestaDelete: Response<Unit>? = null
    ) : TioTecApiService {
        override suspend fun obtenerDiagnosticosRemotos(): List<DiagnosticoHardwareResponseDto> = throw proveedorError()
        override suspend fun enviarDiagnosticoRemoto(request: DiagnosticoHardwareRequestDto): DiagnosticoHardwareResponseDto =
            throw proveedorError()
        override suspend fun eliminarDiagnosticoRemoto(id: String): Response<Unit> =
            respuestaDelete ?: throw proveedorError()
        override suspend fun obtenerDispositivos(): List<DispositivoDto> = throw proveedorError()
        override suspend fun crearDispositivo(dispositivo: DispositivoDto): DispositivoDto = throw proveedorError()
        override suspend fun actualizarDispositivo(id: String, dispositivo: DispositivoDto): DispositivoDto =
            throw proveedorError()
        override suspend fun eliminarDispositivo(id: String): Response<Unit> =
            respuestaDelete ?: throw proveedorError()
    }

    private class EndOfLifeConError(private val proveedorError: () -> Throwable) : EndOfLifeApiService {
        override suspend fun obtenerCicloDeVidaAndroid(): EndOfLifeRespuestaDto = throw proveedorError()
    }

    private fun dispositivoPrueba() = Dispositivo(
        id = "disp_test",
        nombre = "Moto G",
        tipo = TipoDispositivo.SMARTPHONE,
        sistemaOperativo = "Android 14"
    )

    private fun diagnosticoPrueba() = DiagnosticoHardwareRegistro(
        id = "diag_test",
        fechaRegistro = "17/12/2026 10:00",
        timestampMs = 1000L,
        nivelBateria = 85,
        estaCargando = false,
        temperaturaBateria = 29.0f,
        voltajeBateria = 4000,
        saludBateria = "Buena",
        fuenteEnergia = "Batería",
        almacenamientoTotalGb = 128.0,
        almacenamientoLibreGb = 64.0,
        porcentajeAlmacenamientoUsado = 50,
        ramTotalMb = 4096L,
        ramDisponibleMb = 2048L,
        totalSensores = 8,
        consumoSensoresMa = 4.0,
        nivelRiesgo = NivelRiesgo.BAJO,
        recomendacion = "Ok",
        sincronizadoRemoto = false
    )

    private fun httpException(code: Int): HttpException =
        HttpException(Response.error<Any>(code, "".toResponseBody(null)))

    @Test
    fun repository_capturaExcepcionesEspecificasEnResultFailure() = runTest(testDispatcher) {
        val excepciones = listOf(
            SocketTimeoutException("timeout"),
            ConnectException("Failed to connect to /10.0.2.2:8080"),
            IOException("network error"),
            httpException(400),
            httpException(404),
            httpException(500),
            JsonSyntaxException("bad json"),
            JsonParseException("parse error"),
            IllegalArgumentException("bad url")
        )

        excepciones.forEach { esperada ->
            val repo = TioTecRepository(
                apiService = ApiConError({ esperada }),
                endOfLifeService = EndOfLifeConError({ esperada })
            )
            assertTrue(repo.enviarDiagnosticoRemoto(diagnosticoPrueba()).exceptionOrNull() === esperada)
            assertTrue(repo.obtenerDiagnosticosRemotos().exceptionOrNull() === esperada)
            assertTrue(repo.eliminarDiagnosticoRemoto("diag_test").exceptionOrNull() === esperada)
            assertTrue(repo.crearDispositivoRemoto(dispositivoPrueba()).exceptionOrNull() === esperada)
            assertTrue(repo.descargarDispositivosRemotos().exceptionOrNull() === esperada)
            assertTrue(repo.eliminarDispositivoRemoto("disp_test").exceptionOrNull() === esperada)
            assertTrue(repo.consultarSoporteAndroid().exceptionOrNull() === esperada)
        }
    }

    @Test
    fun repository_actualizarDispositivo_capturaHttpNo404SinFallback() = runTest(testDispatcher) {
        val error500 = httpException(500)
        val repo = TioTecRepository(apiService = ApiConError({ error500 }))

        val resultado = repo.actualizarDispositivoRemoto(dispositivoPrueba())
        assertTrue(resultado.isFailure)
        assertTrue(resultado.exceptionOrNull() is HttpException)
        assertEquals(500, (resultado.exceptionOrNull() as HttpException).code())
    }

    @Test
    fun repository_eliminarDispositivo_conRespuesta500_devuelveHttpException() = runTest(testDispatcher) {
        val repo = TioTecRepository(
            apiService = ApiConError(
                proveedorError = { IllegalStateException("no debe usarse") },
                respuestaDelete = Response.error(500, "".toResponseBody(null))
            )
        )

        val resultado = repo.eliminarDispositivoRemoto("disp_test")
        assertTrue(resultado.isFailure)
        val error = resultado.exceptionOrNull()
        assertTrue(error is HttpException)
        assertEquals(500, (error as HttpException).code())
    }

    @Test
    fun repository_eliminarDispositivo_con404_esExito() = runTest(testDispatcher) {
        val repo = TioTecRepository(
            apiService = ApiConError(
                proveedorError = { IllegalStateException("no debe usarse") },
                respuestaDelete = Response.error(404, "".toResponseBody(null))
            )
        )

        val resultado = repo.eliminarDispositivoRemoto("disp_test")
        assertTrue(resultado.isSuccess)
    }

    @Test(expected = CancellationException::class)
    fun repository_noTragaCancellationException() = runTest(testDispatcher) {
        val repo = TioTecRepository(
            apiService = ApiConError({ CancellationException("cancelado") })
        )
        repo.obtenerDiagnosticosRemotos()
    }

    @Test
    fun viewModel_servidorCaido_muestraMensajeClaroSinTextoCrudo() = runTest(testDispatcher) {
        val dao = FakeTioTecDao()
        val repo = TioTecRepository(
            dao = dao,
            apiService = ApiConError({ ConnectException("failed to connect to /10.0.2.2 (port 8080)") }),
            endOfLifeService = EndOfLifeConError({ SocketTimeoutException("Read timed out") })
        )
        val vm = TioTecViewModel(repository = repo)
        advanceUntilIdle()

        assertEquals(false, vm.uiState.value.servidorDispositivosOk)
        val estadoServidor = vm.uiState.value.estadoServidorDispositivos!!
        assertEquals(
            "Guardado solo en el teléfono: No se pudo conectar. Revisa que el servidor esté encendido",
            estadoServidor
        )
        assertFalse(estadoServidor.contains("10.0.2.2"))
        assertFalse(estadoServidor.contains("failed to connect"))

        vm.consultarSoporteAndroid()
        advanceUntilIdle()
        assertEquals(
            "No se pudo consultar endoflife.date: El servidor no respondió a tiempo",
            vm.uiState.value.errorSoporteAndroid
        )
    }

    @Test
    fun viewModel_sincronizarYConsultarDiagnosticos_muestranMensajesTraducidos() = runTest(testDispatcher) {
        val repo = TioTecRepository(
            apiService = ApiConError({ httpException(503) })
        )
        val vm = TioTecViewModel(repository = repo)
        advanceUntilIdle()

        vm.sincronizarDiagnosticoConBackend()
        advanceUntilIdle()
        assertEquals(
            "No se pudo sincronizar con Spring Boot: Error interno del servidor (503). Intenta más tarde",
            vm.uiState.value.errorFormulario
        )

        vm.consultarDiagnosticosRemotos()
        advanceUntilIdle()
        assertEquals(
            "Error al consultar Spring Boot: Error interno del servidor (503). Intenta más tarde",
            vm.uiState.value.errorFormulario
        )
    }

    @Test
    fun viewModel_sincronizarConJsonInvalido_muestraMensajeClaro() = runTest(testDispatcher) {
        val repo = TioTecRepository(
            apiService = ApiConError({ JsonSyntaxException("Malformed JSON at line 1") })
        )
        val vm = TioTecViewModel(repository = repo)
        advanceUntilIdle()

        vm.sincronizarDiagnosticoConBackend()
        advanceUntilIdle()

        val error = vm.uiState.value.errorFormulario
        assertNotNull(error)
        assertEquals("No se pudo sincronizar con Spring Boot: Respuesta inesperada del servidor", error)
    }
}
