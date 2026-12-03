package com.mateusdick.resistores

import org.junit.Assert.assertEquals
import org.junit.Test

class CalculadoraResistorTest {

    @Test
    fun amarelo_violeta_vermelho_da_4k7() {
        val ohms = CalculadoraResistor.calcular(
            listOf(CorResistor.AMARELO, CorResistor.VIOLETA),
            CorResistor.VERMELHO,
        )
        assertEquals("4,7 kΩ", CalculadoraResistor.formatar(ohms))
    }

    @Test
    fun marrom_preto_preto_da_10_ohms() {
        val ohms = CalculadoraResistor.calcular(
            listOf(CorResistor.MARROM, CorResistor.PRETO),
            CorResistor.PRETO,
        )
        assertEquals("10 Ω", CalculadoraResistor.formatar(ohms))
    }

    @Test
    fun multiplicador_dourado_divide_por_10() {
        val ohms = CalculadoraResistor.calcular(
            listOf(CorResistor.AMARELO, CorResistor.VIOLETA),
            CorResistor.DOURADO,
        )
        assertEquals("4,7 Ω", CalculadoraResistor.formatar(ohms))
    }

    @Test
    fun cinco_faixas_marrom_preto_preto_vermelho_da_10k() {
        val ohms = CalculadoraResistor.calcular(
            listOf(CorResistor.MARROM, CorResistor.PRETO, CorResistor.PRETO),
            CorResistor.VERMELHO,
        )
        assertEquals("10 kΩ", CalculadoraResistor.formatar(ohms))
    }

    @Test
    fun tolerancia_de_5_por_cento() {
        val ohms = CalculadoraResistor.calcular(
            listOf(CorResistor.MARROM, CorResistor.PRETO),
            CorResistor.VERMELHO,
        )
        val (min, max) = CalculadoraResistor.faixa(ohms, CorResistor.DOURADO)
        assertEquals("950 Ω", CalculadoraResistor.formatar(min))
        assertEquals("1,05 kΩ", CalculadoraResistor.formatar(max))
    }

    @Test
    fun megaohms() {
        val ohms = CalculadoraResistor.calcular(
            listOf(CorResistor.VERMELHO, CorResistor.VERMELHO),
            CorResistor.VERDE,
        )
        assertEquals("2,2 MΩ", CalculadoraResistor.formatar(ohms))
    }
}
