package cl.duoc.tiotec.data.local

import cl.duoc.tiotec.model.EvaluacionSeguridad
import cl.duoc.tiotec.model.NivelRiesgo
import org.junit.Assert.assertEquals
import org.junit.Test

class EvaluacionEntityTest {

    @Test
    fun fromDomainYToDomain_conservanRespuestasExactasOrdenadas() {
        val respuestas = mapOf(
            4 to 1,
            1 to 2,
            3 to 0,
            2 to 2
        )
        val evaluacion = EvaluacionSeguridad(
            id = "eval_test_1",
            fecha = "17/12/2026 13:30",
            puntajeTotal = 5,
            puntajeMaximo = 8,
            nivelRiesgo = NivelRiesgo.MEDIO,
            respuestas = respuestas
        )

        val entity = EvaluacionEntity.fromDomain(evaluacion)
        assertEquals("1:2,2:2,3:0,4:1", entity.respuestasSerializadas)

        val reconstruida = entity.toDomain()
        assertEquals(evaluacion, reconstruida)
        assertEquals(respuestas, reconstruida.respuestas)
    }

    @Test
    fun fromDomainYToDomain_conMapaVacio_produceCadenaVaciaYReconstruyeEmptyMap() {
        val evaluacion = EvaluacionSeguridad(
            id = "eval_vacia",
            fecha = "17/12/2026 13:35",
            puntajeTotal = 0,
            puntajeMaximo = 8,
            nivelRiesgo = NivelRiesgo.ALTO,
            respuestas = emptyMap()
        )

        val entity = EvaluacionEntity.fromDomain(evaluacion)
        assertEquals("", entity.respuestasSerializadas)

        val reconstruida = entity.toDomain()
        assertEquals(emptyMap<Int, Int>(), reconstruida.respuestas)
    }

    @Test
    fun deserializarRespuestas_toleraCadenaVaciaYEntradasCorruptas() {
        assertEquals(emptyMap<Int, Int>(), EvaluacionEntity.deserializarRespuestas(""))
        assertEquals(emptyMap<Int, Int>(), EvaluacionEntity.deserializarRespuestas("   "))

        val mixta = EvaluacionEntity.deserializarRespuestas("1:2,corrupto,3:,:1,4:abc,5:1:extra, 2 : 0 ")
        assertEquals(mapOf(1 to 2, 2 to 0), mixta)
    }
}
