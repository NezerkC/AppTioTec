package cl.duoc.tiotec.ui.components

import androidx.compose.ui.graphics.Color
import cl.duoc.tiotec.model.NivelRiesgo
import cl.duoc.tiotec.theme.TioTecAmber20
import cl.duoc.tiotec.theme.TioTecAmber40
import cl.duoc.tiotec.theme.TioTecAmber80
import cl.duoc.tiotec.theme.TioTecBlue20
import cl.duoc.tiotec.theme.TioTecBlue40
import cl.duoc.tiotec.theme.TioTecBlue80
import cl.duoc.tiotec.theme.TioTecNeutral10
import cl.duoc.tiotec.theme.TioTecNeutral90
import cl.duoc.tiotec.theme.TioTecNeutral99
import cl.duoc.tiotec.theme.TioTecNeutralDarkSurface
import cl.duoc.tiotec.theme.TioTecTeal20
import cl.duoc.tiotec.theme.TioTecTeal40
import cl.duoc.tiotec.theme.TioTecTeal80
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class ColoresRiesgoContrasteTest {

    private fun canalLineal(valor: Float): Double {
        val c = valor.toDouble()
        return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }

    private fun luminanciaRelativa(color: Color): Double {
        val r = canalLineal(color.red)
        val g = canalLineal(color.green)
        val b = canalLineal(color.blue)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun razonContraste(a: Color, b: Color): Double {
        val l1 = luminanciaRelativa(a)
        val l2 = luminanciaRelativa(b)
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }

    @Test
    fun semaforoRiesgo_cumpleContrasteWcagAa() {
        NivelRiesgo.entries.forEach { nivel ->
            val colores = coloresDe(nivel)
            val contraste = razonContraste(colores.texto, colores.fondo)
            assertTrue(
                "El nivel $nivel debe tener contraste >= 4.5:1 (actual: $contraste)",
                contraste >= 4.5
            )
        }
    }

    @Test
    fun semaforoRiesgoMedio_cumpleContrasteWcagAaYNoUsaNaranjaInsuficiente() {
        val coloresMedio = coloresDe(NivelRiesgo.MEDIO)
        val contraste = razonContraste(coloresMedio.texto, coloresMedio.fondo)
        assertTrue(
            "El nivel MEDIO debe tener contraste >= 4.5:1 sobre fondo (actual: $contraste)",
            contraste >= 4.5
        )
        assertNotEquals(Color(0xFFE65100), coloresMedio.texto)
    }

    @Test
    fun paletaLight_paresPrincipalesCumplenContrasteWcagAa() {
        val pares = listOf(
            "primary Light" to (TioTecBlue40 to Color.White),
            "secondary Light" to (TioTecTeal40 to Color.White),
            "tertiary Light" to (TioTecAmber40 to Color.White),
            "onBackground/background Light" to (TioTecNeutral10 to TioTecNeutral99)
        )
        pares.forEach { (nombre, par) ->
            val contraste = razonContraste(par.first, par.second)
            assertTrue(
                "El par $nombre debe tener contraste >= 4.5:1 (actual: $contraste)",
                contraste >= 4.5
            )
        }
    }

    @Test
    fun paletaDark_paresPrincipalesCumplenContrasteWcagAa() {
        val pares = listOf(
            "primary Dark" to (TioTecBlue80 to TioTecBlue20),
            "secondary Dark" to (TioTecTeal80 to TioTecTeal20),
            "tertiary Dark" to (TioTecAmber80 to TioTecAmber20),
            "onBackground/background Dark" to (TioTecNeutral90 to TioTecNeutralDarkSurface)
        )
        pares.forEach { (nombre, par) ->
            val contraste = razonContraste(par.first, par.second)
            assertTrue(
                "El par $nombre debe tener contraste >= 4.5:1 (actual: $contraste)",
                contraste >= 4.5
            )
        }
    }
}
