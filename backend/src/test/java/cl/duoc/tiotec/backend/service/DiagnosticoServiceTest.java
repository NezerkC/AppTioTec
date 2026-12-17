package cl.duoc.tiotec.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.tiotec.backend.exception.RecursoNoEncontradoException;
import cl.duoc.tiotec.backend.model.Diagnostico;
import cl.duoc.tiotec.backend.repository.DiagnosticoRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DiagnosticoServiceTest {

    private DiagnosticoRepository repository;
    private DiagnosticoService service;

    @BeforeEach
    void setUp() {
        repository = mock(DiagnosticoRepository.class);
        service = new DiagnosticoService(repository);
        when(repository.save(any(Diagnostico.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private Diagnostico nuevo(String id) {
        Diagnostico d = new Diagnostico();
        d.setId(id);
        d.setFechaRegistro("27-11-2026 18:00");
        d.setTimestampMs(1000L);
        d.setNivelBateria(80);
        d.setEstaCargando(false);
        d.setTemperaturaBateria(30.0f);
        d.setVoltajeBateria(4000);
        d.setSaludBateria("Buena");
        d.setFuenteEnergia("Batería");
        d.setAlmacenamientoTotalGb(64.0);
        d.setAlmacenamientoLibreGb(20.0);
        d.setPorcentajeAlmacenamientoUsado(68);
        d.setRamTotalMb(4096L);
        d.setRamDisponibleMb(1024L);
        d.setTotalSensores(10);
        d.setConsumoSensoresMa(12.0);
        d.setNivelRiesgo("BAJO");
        d.setRecomendacion("Todo en orden");
        return d;
    }

    @Test
    void listar_devuelveLoDelRepositorioOrdenado() {
        when(repository.findAllByOrderByTimestampMsDesc()).thenReturn(List.of(nuevo("diag-1")));
        List<Diagnostico> lista = service.listar();
        assertEquals(1, lista.size());
        assertEquals("diag-1", lista.get(0).getId());
    }

    @Test
    void guardar_persisteYRetornaDiagnostico() {
        Diagnostico d = nuevo("diag-1");
        Diagnostico guardado = service.guardar(d);
        assertNotNull(guardado);
        assertEquals("diag-1", guardado.getId());
        verify(repository).save(d);
    }

    @Test
    void buscarPorId_existente_devuelveDiagnostico() {
        Diagnostico d = nuevo("diag-1");
        when(repository.findById("diag-1")).thenReturn(Optional.of(d));
        Diagnostico resultado = service.buscarPorId("diag-1");
        assertEquals("diag-1", resultado.getId());
    }

    @Test
    void buscarPorId_inexistente_lanzaNoEncontrado() {
        when(repository.findById("no-existe")).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.buscarPorId("no-existe"));
    }

    @Test
    void actualizar_existente_actualizaCamposYGuarda() {
        Diagnostico existente = nuevo("diag-1");
        Diagnostico datos = nuevo("otro-id-ignorado");
        datos.setFechaRegistro("17-12-2026 10:00");
        datos.setTimestampMs(2000L);
        datos.setNivelBateria(45);
        datos.setEstaCargando(true);
        datos.setTemperaturaBateria(36.5f);
        datos.setVoltajeBateria(4200);
        datos.setSaludBateria("Regular");
        datos.setFuenteEnergia("AC");
        datos.setAlmacenamientoTotalGb(128.0);
        datos.setAlmacenamientoLibreGb(32.0);
        datos.setPorcentajeAlmacenamientoUsado(75);
        datos.setRamTotalMb(8192L);
        datos.setRamDisponibleMb(2048L);
        datos.setTotalSensores(14);
        datos.setConsumoSensoresMa(15.5);
        datos.setNivelRiesgo("MEDIO");
        datos.setRecomendacion("Cerrar aplicaciones pesadas");

        when(repository.findById("diag-1")).thenReturn(Optional.of(existente));

        Diagnostico actualizado = service.actualizar("diag-1", datos);

        assertEquals("diag-1", actualizado.getId());
        assertEquals("17-12-2026 10:00", actualizado.getFechaRegistro());
        assertEquals(2000L, actualizado.getTimestampMs());
        assertEquals(45, actualizado.getNivelBateria());
        assertEquals(true, actualizado.isEstaCargando());
        assertEquals(36.5f, actualizado.getTemperaturaBateria());
        assertEquals(4200, actualizado.getVoltajeBateria());
        assertEquals("Regular", actualizado.getSaludBateria());
        assertEquals("AC", actualizado.getFuenteEnergia());
        assertEquals(128.0, actualizado.getAlmacenamientoTotalGb());
        assertEquals(32.0, actualizado.getAlmacenamientoLibreGb());
        assertEquals(75, actualizado.getPorcentajeAlmacenamientoUsado());
        assertEquals(8192L, actualizado.getRamTotalMb());
        assertEquals(2048L, actualizado.getRamDisponibleMb());
        assertEquals(14, actualizado.getTotalSensores());
        assertEquals(15.5, actualizado.getConsumoSensoresMa());
        assertEquals("MEDIO", actualizado.getNivelRiesgo());
        assertEquals("Cerrar aplicaciones pesadas", actualizado.getRecomendacion());
        verify(repository).save(existente);
    }

    @Test
    void actualizar_inexistente_lanzaNoEncontrado() {
        when(repository.findById("no-existe")).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.actualizar("no-existe", nuevo("no-existe")));
        verify(repository, never()).save(any());
    }

    @Test
    void eliminar_existente_borra() {
        when(repository.existsById("diag-1")).thenReturn(true);
        service.eliminar("diag-1");
        verify(repository).deleteById("diag-1");
    }

    @Test
    void eliminar_inexistente_noBorraYLanzaNoEncontrado() {
        when(repository.existsById("no-existe")).thenReturn(false);
        assertThrows(RecursoNoEncontradoException.class, () -> service.eliminar("no-existe"));
        verify(repository, never()).deleteById("no-existe");
    }
}
