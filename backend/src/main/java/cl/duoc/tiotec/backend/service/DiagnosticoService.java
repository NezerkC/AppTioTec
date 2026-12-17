package cl.duoc.tiotec.backend.service;

import cl.duoc.tiotec.backend.exception.RecursoNoEncontradoException;
import cl.duoc.tiotec.backend.model.Diagnostico;
import cl.duoc.tiotec.backend.repository.DiagnosticoRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DiagnosticoService {

    private final DiagnosticoRepository repository;

    public DiagnosticoService(DiagnosticoRepository repository) {
        this.repository = repository;
    }

    /** Los más recientes primero. */
    public List<Diagnostico> listar() {
        return repository.findAllByOrderByTimestampMsDesc();
    }

    public Diagnostico buscarPorId(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el diagnóstico con id " + id));
    }

    /** Si el mismo diagnóstico se sube dos veces, se sobrescribe (mismo id) y no se duplica. */
    public Diagnostico guardar(Diagnostico diagnostico) {
        return repository.save(diagnostico);
    }

    public Diagnostico actualizar(String id, Diagnostico datos) {
        Diagnostico existente = buscarPorId(id);
        existente.setFechaRegistro(datos.getFechaRegistro());
        existente.setTimestampMs(datos.getTimestampMs());
        existente.setNivelBateria(datos.getNivelBateria());
        existente.setEstaCargando(datos.isEstaCargando());
        existente.setTemperaturaBateria(datos.getTemperaturaBateria());
        existente.setVoltajeBateria(datos.getVoltajeBateria());
        existente.setSaludBateria(datos.getSaludBateria());
        existente.setFuenteEnergia(datos.getFuenteEnergia());
        existente.setAlmacenamientoTotalGb(datos.getAlmacenamientoTotalGb());
        existente.setAlmacenamientoLibreGb(datos.getAlmacenamientoLibreGb());
        existente.setPorcentajeAlmacenamientoUsado(datos.getPorcentajeAlmacenamientoUsado());
        existente.setRamTotalMb(datos.getRamTotalMb());
        existente.setRamDisponibleMb(datos.getRamDisponibleMb());
        existente.setTotalSensores(datos.getTotalSensores());
        existente.setConsumoSensoresMa(datos.getConsumoSensoresMa());
        existente.setNivelRiesgo(datos.getNivelRiesgo());
        existente.setRecomendacion(datos.getRecomendacion());
        return repository.save(existente);
    }

    public void eliminar(String id) {
        if (!repository.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe el diagnóstico con id " + id);
        }
        repository.deleteById(id);
    }
}
