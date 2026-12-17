package cl.duoc.tiotec.repository

import cl.duoc.tiotec.data.local.AccionChecklistEntity
import cl.duoc.tiotec.data.local.DiagnosticoHardwareDao
import cl.duoc.tiotec.data.local.DiagnosticoHardwareEntity
import cl.duoc.tiotec.data.local.DispositivoEntity
import cl.duoc.tiotec.data.local.EvaluacionEntity
import cl.duoc.tiotec.data.local.SolicitudAsistenciaEntity
import cl.duoc.tiotec.data.local.TioTecDao
import cl.duoc.tiotec.data.remote.EndOfLifeApiService
import cl.duoc.tiotec.data.remote.EndOfLifeClient
import cl.duoc.tiotec.data.remote.RetrofitClient
import cl.duoc.tiotec.data.remote.TioTecApiService
import cl.duoc.tiotec.data.remote.toDomain
import cl.duoc.tiotec.data.remote.toDto
import cl.duoc.tiotec.data.remote.toRequestDto
import cl.duoc.tiotec.model.AccionChecklist
import cl.duoc.tiotec.model.CategoriaSeguridad
import cl.duoc.tiotec.model.DiagnosticoHardwareRegistro
import cl.duoc.tiotec.model.Dispositivo
import cl.duoc.tiotec.model.EstadoAsistencia
import cl.duoc.tiotec.model.EvaluacionSeguridad
import cl.duoc.tiotec.model.NivelExperiencia
import cl.duoc.tiotec.model.NivelRiesgo
import cl.duoc.tiotec.model.OpcionRespuesta
import cl.duoc.tiotec.model.PreguntaEvaluacion
import cl.duoc.tiotec.model.PrioridadAccion
import cl.duoc.tiotec.model.SolicitudAsistencia
import cl.duoc.tiotec.model.TipoDispositivo
import cl.duoc.tiotec.model.Usuario
import cl.duoc.tiotec.model.SoporteAndroid
import cl.duoc.tiotec.model.VersionAndroid
import com.google.gson.JsonParseException
import com.google.gson.JsonSyntaxException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TioTecRepository(
    private val dao: TioTecDao? = null,
    private val diagnosticoDao: DiagnosticoHardwareDao? = null,
    private val apiService: TioTecApiService? = null,
    private val endOfLifeService: EndOfLifeApiService? = null
) {

    /** true cuando la app tiene Room (en tests sin Room trabaja solo en memoria). */
    val tieneRoom: Boolean get() = dao != null

    /** true cuando se configuró el cliente del backend Spring Boot. */
    val tieneServidor: Boolean get() = apiService != null

    // -------------------------------------------------------------------------
    // Diagnósticos de Hardware (Room + Retrofit Spring Boot)
    // -------------------------------------------------------------------------

    fun observarHistorialDiagnosticos(): Flow<List<DiagnosticoHardwareRegistro>>? {
        return diagnosticoDao?.obtenerHistorialDiagnosticos()?.map { lista ->
            lista.map { it.toDomain() }
        }
    }

    suspend fun guardarDiagnosticoHardware(registro: DiagnosticoHardwareRegistro): Long {
        return diagnosticoDao?.insertarDiagnostico(DiagnosticoHardwareEntity.fromDomain(registro)) ?: 0L
    }

    suspend fun eliminarDiagnosticoHardware(id: String) {
        diagnosticoDao?.eliminarDiagnosticoPorId(id)
    }

    suspend fun marcarDiagnosticoSincronizado(id: String) {
        diagnosticoDao?.marcarSincronizado(id)
    }

    private fun resolverServicio(baseUrl: String?): TioTecApiService {
        val urlLimpia = baseUrl?.trim()
        if (apiService != null && (urlLimpia.isNullOrEmpty() || urlLimpia == RetrofitClient.BASE_URL_DEFECTO)) {
            return apiService
        }
        return if (urlLimpia.isNullOrEmpty()) {
            RetrofitClient.crearServicio()
        } else {
            RetrofitClient.crearServicio(urlLimpia)
        }
    }

    private suspend fun <T> ejecutarLlamadaRemota(bloque: suspend () -> T): Result<T> {
        return try {
            Result.success(bloque())
        } catch (e: SocketTimeoutException) {
            Result.failure(e)
        } catch (e: IOException) {
            Result.failure(e)
        } catch (e: HttpException) {
            Result.failure(e)
        } catch (e: JsonSyntaxException) {
            Result.failure(e)
        } catch (e: JsonParseException) {
            Result.failure(e)
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        }
    }

    suspend fun enviarDiagnosticoRemoto(
        registro: DiagnosticoHardwareRegistro,
        baseUrl: String? = null
    ): Result<DiagnosticoHardwareRegistro> = ejecutarLlamadaRemota {
        val servicio = resolverServicio(baseUrl)
        val responseDto = servicio.enviarDiagnosticoRemoto(registro.toRequestDto())
        diagnosticoDao?.marcarSincronizado(registro.id)
        responseDto.toDomain()
    }

    suspend fun obtenerDiagnosticosRemotos(baseUrl: String? = null): Result<List<DiagnosticoHardwareRegistro>> =
        ejecutarLlamadaRemota {
            val servicio = resolverServicio(baseUrl)
            servicio.obtenerDiagnosticosRemotos().map { it.toDomain() }
        }

    /** DELETE. Un 404 cuenta como éxito: el diagnóstico ya no está en el servidor. */
    suspend fun eliminarDiagnosticoRemoto(id: String, baseUrl: String? = null): Result<Unit> =
        ejecutarLlamadaRemota {
            val respuesta = resolverServicio(baseUrl).eliminarDiagnosticoRemoto(id)
            if (!respuesta.isSuccessful && respuesta.code() != 404) {
                throw HttpException(respuesta)
            }
        }

    // -------------------------------------------------------------------------
    // Dispositivos (RF-02) con persistencia reactiva en Room
    // -------------------------------------------------------------------------

    fun observarDispositivos(): Flow<List<Dispositivo>>? {
        return dao?.obtenerTodosLosDispositivos()?.map { lista ->
            lista.map { it.toDomain() }
        }
    }

    suspend fun guardarDispositivo(dispositivo: Dispositivo) {
        dao?.insertarDispositivo(DispositivoEntity.fromDomain(dispositivo))
    }

    suspend fun eliminarDispositivo(id: String) {
        dao?.eliminarDispositivoPorId(id)
    }

    // -------------------------------------------------------------------------
    // Dispositivos en el microservicio Spring Boot (CRUD remoto con Retrofit)
    // Cada función devuelve Result: success si el servidor respondió bien,
    // failure si no hubo conexión o respondió con error. Nunca lanza excepción.
    // -------------------------------------------------------------------------

    suspend fun crearDispositivoRemoto(dispositivo: Dispositivo, baseUrl: String? = null): Result<Unit> =
        ejecutarLlamadaRemota {
            resolverServicio(baseUrl).crearDispositivo(dispositivo.toDto())
            Unit
        }

    /** PUT. Si el servidor no lo tiene (404, por ejemplo se creó sin conexión) lo crea con POST. */
    suspend fun actualizarDispositivoRemoto(dispositivo: Dispositivo, baseUrl: String? = null): Result<Unit> =
        ejecutarLlamadaRemota {
            val servicio = resolverServicio(baseUrl)
            try {
                servicio.actualizarDispositivo(dispositivo.id, dispositivo.toDto())
            } catch (e: HttpException) {
                if (e.code() == 404) servicio.crearDispositivo(dispositivo.toDto()) else throw e
            }
            Unit
        }

    /** DELETE. Un 404 cuenta como éxito: el dispositivo ya no está en el servidor. */
    suspend fun eliminarDispositivoRemoto(id: String, baseUrl: String? = null): Result<Unit> =
        ejecutarLlamadaRemota {
            val respuesta = resolverServicio(baseUrl).eliminarDispositivo(id)
            if (!respuesta.isSuccessful && respuesta.code() != 404) {
                throw HttpException(respuesta)
            }
        }

    /**
     * GET de todos los dispositivos del servidor y copia en Room.
     * Conserva la foto local (fotoUri) si el dispositivo ya existía en el teléfono.
     */
    suspend fun descargarDispositivosRemotos(baseUrl: String? = null): Result<List<Dispositivo>> =
        ejecutarLlamadaRemota {
            val remotos = resolverServicio(baseUrl).obtenerDispositivos()
            remotos.map { dto ->
                val fotoLocal = dto.id?.let { dao?.obtenerDispositivoPorId(it)?.fotoUri }
                val dispositivo = dto.toDomain(fotoLocal)
                dao?.insertarDispositivo(DispositivoEntity.fromDomain(dispositivo))
                dispositivo
            }
        }

    // -------------------------------------------------------------------------
    // API externa endoflife.date (solo lectura, no se guarda en ningún lado)
    // -------------------------------------------------------------------------

    suspend fun consultarSoporteAndroid(): Result<List<VersionAndroid>> =
        ejecutarLlamadaRemota {
            val servicio = endOfLifeService ?: EndOfLifeClient.crearServicio()
            servicio.obtenerCicloDeVidaAndroid().result.releases.map { SoporteAndroid.desdeDto(it) }
        }

    // -------------------------------------------------------------------------
    // Checklist de Acciones (RF-05 / RN-02) con Room
    // -------------------------------------------------------------------------

    fun observarChecklist(): Flow<List<AccionChecklist>>? {
        return dao?.obtenerChecklist()?.map { lista ->
            lista.map { it.toDomain() }
        }
    }

    suspend fun guardarAccion(accion: AccionChecklist) {
        dao?.insertarAccion(AccionChecklistEntity.fromDomain(accion))
    }

    suspend fun guardarAcciones(acciones: List<AccionChecklist>) {
        dao?.insertarAcciones(acciones.map { AccionChecklistEntity.fromDomain(it) })
    }

    suspend fun alternarAccion(id: String, completada: Boolean) {
        dao?.alternarEstadoAccion(id, completada)
    }

    // -------------------------------------------------------------------------
    // Historial de Evaluaciones (RF-06) con Room
    // -------------------------------------------------------------------------

    fun observarHistorial(): Flow<List<EvaluacionSeguridad>>? {
        return dao?.obtenerHistorialEvaluaciones()?.map { lista ->
            lista.map { it.toDomain() }
        }
    }

    suspend fun guardarEvaluacion(evaluacion: EvaluacionSeguridad) {
        dao?.insertarEvaluacion(EvaluacionEntity.fromDomain(evaluacion))
    }

    // -------------------------------------------------------------------------
    // Solicitudes de Asistencia Simulada (Issue #12 · Caso TíoTec 3.2)
    // -------------------------------------------------------------------------

    fun observarSolicitudesAsistencia(): Flow<List<SolicitudAsistencia>>? {
        return dao?.obtenerSolicitudesAsistencia()?.map { lista ->
            lista.map { it.toDomain() }
        }
    }

    suspend fun guardarSolicitudAsistencia(solicitud: SolicitudAsistencia) {
        dao?.insertarSolicitudAsistencia(SolicitudAsistenciaEntity.fromDomain(solicitud))
    }

    suspend fun alternarEstadoAsistencia(id: String, atendida: Boolean) {
        val nuevoEstado = if (atendida) EstadoAsistencia.ATENDIDA.name else EstadoAsistencia.PENDIENTE.name
        dao?.actualizarEstadoAsistencia(id, nuevoEstado)
    }

    fun obtenerSolicitudesAsistenciaIniciales(): List<SolicitudAsistencia> = listOf(
        SolicitudAsistencia(
            id = "asist_01",
            categoria = CategoriaSeguridad.AUTENTICACION,
            descripcion = "Dudas sobre cómo configurar la app autenticadora en mi cuenta de correo",
            estado = EstadoAsistencia.PENDIENTE,
            fecha = "12/10/2026 14:30"
        )
    )

    // -------------------------------------------------------------------------
    // Semillas / Datos Iniciales
    // -------------------------------------------------------------------------

    fun obtenerPerfilInicial(): Usuario = Usuario(
        id = "usr_001",
        nombre = "Usuario Demo TíoTec",
        nivelExperiencia = NivelExperiencia.BASICO
    )

    fun obtenerDispositivosIniciales(): List<Dispositivo> = listOf(
        Dispositivo(
            id = "disp_01",
            nombre = "Galaxy A54 Personal",
            tipo = TipoDispositivo.SMARTPHONE,
            sistemaOperativo = "Android 14"
        ),
        Dispositivo(
            id = "disp_02",
            nombre = "Notebook Estudio",
            tipo = TipoDispositivo.NOTEBOOK,
            sistemaOperativo = "Windows 11"
        )
    )

    fun obtenerPreguntasEvaluacion(): List<PreguntaEvaluacion> = listOf(
        PreguntaEvaluacion(
            id = 1,
            categoria = CategoriaSeguridad.RESPALDOS,
            enunciado = "¿Con qué frecuencia realizas copias de seguridad de tus fotos y documentos importantes?",
            opciones = listOf(
                OpcionRespuesta("Nunca o no sé cómo hacerlo", 0, "Configurar respaldo automático en la nube o disco externo"),
                OpcionRespuesta("Solo de vez en cuando manualmente", 1, "Programar respaldos automáticos semanales"),
                OpcionRespuesta("Automáticamente cada semana", 2, null)
            )
        ),
        PreguntaEvaluacion(
            id = 2,
            categoria = CategoriaSeguridad.ACTUALIZACIONES,
            enunciado = "¿Cómo gestionas las actualizaciones del sistema operativo y aplicaciones en tu teléfono?",
            opciones = listOf(
                OpcionRespuesta("Las pospongo o desactivo para ahorrar espacio", 0, "Activar actualizaciones automáticas del sistema con Wi-Fi"),
                OpcionRespuesta("Actualizo solo cuando una app deja de funcionar", 1, "Revisar actualizaciones pendientes mensualmente"),
                OpcionRespuesta("Tengo activadas las actualizaciones automáticas", 2, null)
            )
        ),
        PreguntaEvaluacion(
            id = 3,
            categoria = CategoriaSeguridad.AUTENTICACION,
            enunciado = "¿Utilizas verificación en dos pasos (2FA) y contraseñas distintas en tus cuentas principales?",
            opciones = listOf(
                OpcionRespuesta("Uso la misma contraseña en casi todo y sin 2FA", 0, "Activar verificación en dos pasos (2FA) en correo y banco"),
                OpcionRespuesta("Tengo contraseñas distintas pero sin segundo factor", 1, "Habilitar aplicación autenticadora en cuentas críticas"),
                OpcionRespuesta("Uso contraseñas únicas y doble factor (2FA) activo", 2, null)
            )
        ),
        PreguntaEvaluacion(
            id = 4,
            categoria = CategoriaSeguridad.RECUPERACION,
            enunciado = "¿Tienes configurado un correo o teléfono alternativo actualizado para recuperar tu cuenta principal?",
            opciones = listOf(
                OpcionRespuesta("No tengo datos de recuperación o son antiguos", 0, "Actualizar teléfono y correo de recuperación de cuenta"),
                OpcionRespuesta("Tengo uno configurado pero no lo he verificado", 1, "Verificar códigos de rescate de la cuenta principal"),
                OpcionRespuesta("Sí, están actualizados y verificados", 2, null)
            )
        )
    )

    fun obtenerChecklistInicial(): List<AccionChecklist> = listOf(
        AccionChecklist(
            id = "chk_01",
            titulo = "Activar verificación en dos pasos (2FA)",
            descripcion = "Asegura tu correo principal agregando un segundo factor de autenticación.",
            categoria = CategoriaSeguridad.AUTENTICACION,
            prioridad = PrioridadAccion.ALTA,
            completada = false,
            fechaSugerida = "Esta semana"
        ),
        AccionChecklist(
            id = "chk_02",
            titulo = "Revisar copia de seguridad en la nube",
            descripcion = "Verifica que tus contactos y documentos tengan respaldo reciente.",
            categoria = CategoriaSeguridad.RESPALDOS,
            prioridad = PrioridadAccion.MEDIA,
            completada = false,
            fechaSugerida = "Próximos 7 días"
        ),
        AccionChecklist(
            id = "chk_03",
            titulo = "Instalar parches de seguridad de Android",
            descripcion = "Entra a Ajustes > Actualización de software y aplica parches pendientes.",
            categoria = CategoriaSeguridad.ACTUALIZACIONES,
            prioridad = PrioridadAccion.ALTA,
            completada = true,
            fechaSugerida = "Completado"
        )
    )

    fun obtenerHistorialInicial(): List<EvaluacionSeguridad> = listOf(
        EvaluacionSeguridad(
            id = "eval_01",
            fecha = "10/10/2026",
            puntajeTotal = 4,
            puntajeMaximo = 8,
            nivelRiesgo = NivelRiesgo.MEDIO
        )
    )
}
