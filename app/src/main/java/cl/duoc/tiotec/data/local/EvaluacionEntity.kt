package cl.duoc.tiotec.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cl.duoc.tiotec.model.EvaluacionSeguridad
import cl.duoc.tiotec.model.NivelRiesgo

/**
 * Entidad Room para persistir evaluaciones preventivas (IE 2.3.1).
 * Almacena las respuestas individuales en [respuestasSerializadas] con formato `"preguntaId:puntaje,..."`
 * para reconstruir fielmente cada diagnóstico al restaurar desde SQLite.
 */
@Entity(tableName = "evaluaciones")
data class EvaluacionEntity(
    @PrimaryKey
    val id: String,
    val fecha: String,
    val puntajeTotal: Int,
    val puntajeMaximo: Int,
    val nivelRiesgo: String,
    val respuestasSerializadas: String = ""
) {
    fun toDomain(): EvaluacionSeguridad {
        val nivelEnum = runCatching { NivelRiesgo.valueOf(nivelRiesgo) }.getOrDefault(NivelRiesgo.MEDIO)
        return EvaluacionSeguridad(
            id = id,
            fecha = fecha,
            puntajeTotal = puntajeTotal,
            puntajeMaximo = puntajeMaximo,
            nivelRiesgo = nivelEnum,
            respuestas = deserializarRespuestas(respuestasSerializadas)
        )
    }

    companion object {
        /**
         * Serializa el mapa de respuestas ordenado por clave ascendente en formato `"preguntaId:puntaje,..."`.
         */
        fun serializarRespuestas(respuestas: Map<Int, Int>): String =
            respuestas.entries
                .sortedBy { it.key }
                .joinToString(",") { (id, puntaje) -> "$id:$puntaje" }

        /**
         * Deserializa una cadena `"preguntaId:puntaje,..."` tolerando cadenas vacías o entradas malformadas.
         */
        fun deserializarRespuestas(raw: String): Map<Int, Int> {
            if (raw.isBlank()) return emptyMap()
            return buildMap {
                raw.split(",").forEach { entrada ->
                    val partes = entrada.split(":")
                    if (partes.size == 2) {
                        val id = partes[0].trim().toIntOrNull()
                        val puntaje = partes[1].trim().toIntOrNull()
                        if (id != null && puntaje != null) {
                            put(id, puntaje)
                        }
                    }
                }
            }
        }

        fun fromDomain(e: EvaluacionSeguridad): EvaluacionEntity = EvaluacionEntity(
            id = e.id,
            fecha = e.fecha,
            puntajeTotal = e.puntajeTotal,
            puntajeMaximo = e.puntajeMaximo,
            nivelRiesgo = e.nivelRiesgo.name,
            respuestasSerializadas = serializarRespuestas(e.respuestas)
        )
    }
}
