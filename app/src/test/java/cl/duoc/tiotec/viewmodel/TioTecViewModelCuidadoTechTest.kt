package cl.duoc.tiotec.viewmodel

import cl.duoc.tiotec.model.AlmacenamientoInfo
import cl.duoc.tiotec.model.AppUsoInfo
import cl.duoc.tiotec.model.BateriaInfo
import cl.duoc.tiotec.model.DiagnosticoHardware
import cl.duoc.tiotec.model.DiagnosticoSistema
import cl.duoc.tiotec.model.EstadoGlobalHardware
import cl.duoc.tiotec.model.FlujoEnergeticoDispositivo
import cl.duoc.tiotec.model.MetricasBienestarDigital
import cl.duoc.tiotec.model.NivelRiesgo
import cl.duoc.tiotec.model.RamInfo
import cl.duoc.tiotec.model.TelemetriaSistema
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TioTecViewModelCuidadoTechTest {

    @Test
    fun diagnosticoHardware_temperaturaNormal_noAlerta() {
        val hardware = DiagnosticoHardware(
            nivelBateria = 85,
            temperaturaBateria = 32.5f,
            almacenamientoTotalGb = 128.0,
            almacenamientoLibreGb = 64.0,
            porcentajeAlmacenamientoUsado = 50
        )

        assertFalse(hardware.temperaturaAlerta)
        assertFalse(hardware.almacenamientoAlerta)
        assertEquals(64.0, hardware.almacenamientoUsadoGb, 0.1)
    }

    @Test
    fun diagnosticoHardware_temperaturaElevada_activaAlerta() {
        val hardwareCritico = DiagnosticoHardware(
            nivelBateria = 90,
            temperaturaBateria = 43.5f,
            porcentajeAlmacenamientoUsado = 94,
            nivelRiesgo = NivelRiesgo.ALTO
        )

        assertTrue(hardwareCritico.temperaturaAlerta)
        assertTrue(hardwareCritico.almacenamientoAlerta)
        assertEquals(NivelRiesgo.ALTO, hardwareCritico.nivelRiesgo)
    }

    @Test
    fun bienestarDigital_calculaHorasYMinutosCorrectamente() {
        val metricas = MetricasBienestarDigital(
            permisoConcedido = true,
            tiempoTotalPantallaMinutos = 185,
            appsMasUsadas = listOf(
                AppUsoInfo("Navegador Web", "com.android.chrome", 95),
                AppUsoInfo("YouTube", "com.google.android.youtube", 90)
            )
        )

        assertEquals(3L, metricas.horasTotales)
        assertEquals(5L, metricas.minutosRestantes)
        assertEquals("3h 5m hoy", metricas.tiempoTotalFormateado)
        assertFalse(metricas.alertaUsoExcesivo)
    }

    @Test
    fun bienestarDigital_usoMayorA5Horas_activaAlertaExcesiva() {
        val metricas = MetricasBienestarDigital(
            permisoConcedido = true,
            tiempoTotalPantallaMinutos = 320,
            nivelRiesgo = NivelRiesgo.ALTO
        )

        assertTrue(metricas.alertaUsoExcesivo)
        assertEquals(NivelRiesgo.ALTO, metricas.nivelRiesgo)
    }

    @Test
    fun generarAccionesCuidado_agregaTareasAlChecklist() {
        val vm = TioTecViewModel()
        val totalAntes = vm.uiState.value.checklist.size

        vm.generarAccionesCuidadoEnChecklist()

        val totalDespues = vm.uiState.value.checklist.size
        assertTrue("El checklist debió incrementarse con las tareas de cuidado", totalDespues > totalAntes)
        assertTrue(vm.uiState.value.mensajeExito?.contains("Checklist") == true)
    }

    @Test
    fun viewModel_guardaDiagnosticoEnRoom_actualizaMensajeExito() {
        val vm = TioTecViewModel()
        vm.guardarDiagnosticoEnRoom()
        assertTrue(vm.uiState.value.mensajeExito?.contains("Room (SQLite)") == true)
    }

    @Test
    fun viewModel_actualizaUrlServidorSpring() {
        val vm = TioTecViewModel()
        assertEquals("http://10.0.2.2:8080/", vm.uiState.value.urlServidorSpring)

        vm.onUrlServidorSpringChange("http://192.168.3.150:8080/")
        assertEquals("http://192.168.3.150:8080/", vm.uiState.value.urlServidorSpring)
    }

    @Test
    fun aplicarLecturaHardware_actualizaTelemetriaSistemaEHistoriales() {
        val vm = TioTecViewModel()
        val hardware = DiagnosticoHardware(
            nivelBateria = 68,
            temperaturaBateria = 36.5f,
            almacenamientoTotalGb = 128.0,
            almacenamientoLibreGb = 32.0,
            porcentajeAlmacenamientoUsado = 75,
            nivelRiesgo = NivelRiesgo.MEDIO
        )
        val diagnostico = DiagnosticoSistema(
            timestampMs = 1700000001000L,
            fechaFormateada = "17/12/2026 10:00:00",
            bateria = BateriaInfo(nivelPorcentaje = 68, temperaturaCelsius = 36.5f, voltajeMv = 4000),
            ram = RamInfo(totalMb = 8000L, disponibleMb = 2000L),
            almacenamiento = AlmacenamientoInfo(totalGb = 128.0, libreGb = 32.0),
            nivelRiesgo = NivelRiesgo.MEDIO
        )
        val telemetria = TelemetriaSistema(
            estadoGlobal = EstadoGlobalHardware(
                ramTotalMb = 8000L,
                ramDisponibleMb = 2000L,
                estadoTermicoCodigo = 2,
                estadoTermicoEtiqueta = "Moderado (Posible throttling)",
                alertaThrottling = true,
                almacenamientoTotalGb = 128.0,
                almacenamientoLibreGb = 32.0,
                porcentajeAlmacenamientoUsado = 75
            ),
            flujoEnergetico = FlujoEnergeticoDispositivo(
                nivelBateria = 68,
                corrienteInstantaneaMa = -900,
                corrientePromedioMa = -750,
                voltajeMv = 4000,
                temperaturaCelsius = 36.5f,
                estaCargando = false
            ),
            nivelRiesgo = NivelRiesgo.MEDIO,
            timestampMs = 1700000001000L
        )
        val bienestar = MetricasBienestarDigital(
            permisoConcedido = true,
            tiempoTotalPantallaMinutos = 140
        )

        vm.aplicarLecturaHardware(
            hardware = hardware,
            diagnostico = diagnostico,
            telemetria = telemetria,
            bienestar = bienestar
        )

        val state = vm.uiState.value
        assertEquals(75, state.telemetriaSistema.estadoGlobal.porcentajeRamUsado)
        assertEquals(3.6, state.telemetriaSistema.flujoEnergetico.potenciaWatts, 0.01)
        assertTrue(state.telemetriaSistema.estadoGlobal.alertaThrottling)
        assertEquals("Moderado (Posible throttling)", state.telemetriaSistema.estadoGlobal.estadoTermicoEtiqueta)
        assertEquals(hardware, state.diagnosticoHardware)
        assertEquals(diagnostico, state.diagnosticoSistema)
        assertEquals(bienestar, state.metricasBienestar)
        assertEquals(listOf(75f), state.historialRamPorcentaje)
        assertEquals(listOf(75f), state.historialAlmacenamientoPorcentaje)
        assertEquals(listOf(3.6f), state.historialPotenciaWatts)
        assertEquals(null, state.mensajeExito)
    }

    @Test
    fun alternarMonitoreoEnVivo_cambiaEstadoCorrectamente() {
        val vm = TioTecViewModel()
        assertTrue(vm.uiState.value.monitoreoEnVivoActivo)

        vm.alternarMonitoreoEnVivo()
        assertFalse(vm.uiState.value.monitoreoEnVivoActivo)

        vm.alternarMonitoreoEnVivo()
        assertTrue(vm.uiState.value.monitoreoEnVivoActivo)
    }

    @Test
    fun aplicarLecturaHardware_respetaLimiteDe24MuestrasEnHistoriales() {
        val vm = TioTecViewModel()
        val hardware = DiagnosticoHardware()

        repeat(30) { idx ->
            val porcentaje = 40 + (idx % 50)
            val diagnostico = DiagnosticoSistema(
                ram = RamInfo(totalMb = 1000L, disponibleMb = (1000L - porcentaje * 10L)),
                almacenamiento = AlmacenamientoInfo(totalGb = 100.0, libreGb = (100 - porcentaje).toDouble())
            )
            val telemetria = TelemetriaSistema(
                flujoEnergetico = FlujoEnergeticoDispositivo(
                    corrienteInstantaneaMa = -((idx + 1) * 100),
                    voltajeMv = 4000
                )
            )
            vm.aplicarLecturaHardware(
                hardware = hardware,
                diagnostico = diagnostico,
                telemetria = telemetria
            )
        }

        val state = vm.uiState.value
        assertEquals(24, state.historialRamPorcentaje.size)
        assertEquals(24, state.historialAlmacenamientoPorcentaje.size)
        assertEquals(24, state.historialPotenciaWatts.size)
        // Las primeras 6 muestras (indices 0..5) deben haberse descartado; la primera restante es idx = 6
        assertEquals(46f, state.historialRamPorcentaje.first(), 0.01f)
        assertEquals(46f, state.historialAlmacenamientoPorcentaje.first(), 0.01f)
        // idx = 6 -> -700 mA * 4000 mV = 2.8 W; idx = 29 -> -3000 mA * 4000 mV = 12.0 W
        assertEquals(2.8f, state.historialPotenciaWatts.first(), 0.01f)
        assertEquals(12.0f, state.historialPotenciaWatts.last(), 0.01f)
    }
}
