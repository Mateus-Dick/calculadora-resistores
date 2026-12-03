package com.mateusdick.resistores

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Cores do código de resistores.
 * - digito: valor da cor quando usada como faixa de dígito
 * - expoente: potência de 10 quando usada como faixa multiplicadora
 * - tolerancia: tolerância em % quando usada como última faixa
 */
enum class CorResistor(
    val nome: String,
    val argb: Long,
    val digito: Int?,
    val expoente: Int?,
    val tolerancia: String?,
) {
    PRETO("Preto", 0xFF000000, 0, 0, null),
    MARROM("Marrom", 0xFF795548, 1, 1, "1"),
    VERMELHO("Vermelho", 0xFFE53935, 2, 2, "2"),
    LARANJA("Laranja", 0xFFFB8C00, 3, 3, null),
    AMARELO("Amarelo", 0xFFFDD835, 4, 4, null),
    VERDE("Verde", 0xFF43A047, 5, 5, "0,5"),
    AZUL("Azul", 0xFF1E88E5, 6, 6, "0,25"),
    VIOLETA("Violeta", 0xFF8E24AA, 7, 7, "0,1"),
    CINZA("Cinza", 0xFF9E9E9E, 8, 8, "0,05"),
    BRANCO("Branco", 0xFFFFFFFF, 9, 9, null),
    DOURADO("Dourado", 0xFFC9A227, null, -1, "5"),
    PRATA("Prata", 0xFFC0C0C0, null, -2, "10");

    companion object {
        val coresDigito = entries.filter { it.digito != null }
        val coresMultiplicador = entries.filter { it.expoente != null }
        val coresTolerancia = entries.filter { it.tolerancia != null }
    }
}

object CalculadoraResistor {

    /** Calcula a resistência em ohms a partir das faixas de dígito e do multiplicador. */
    fun calcular(digitos: List<CorResistor>, multiplicador: CorResistor): BigDecimal {
        require(digitos.all { it.digito != null }) { "Cor inválida para dígito" }
        val expoente = requireNotNull(multiplicador.expoente) { "Cor inválida para multiplicador" }
        val numero = digitos.fold(0L) { acc, cor -> acc * 10 + cor.digito!! }
        return BigDecimal.valueOf(numero).scaleByPowerOfTen(expoente)
    }

    /** Formata o valor com o prefixo adequado (Ω, kΩ, MΩ, GΩ), no padrão brasileiro. */
    fun formatar(ohms: BigDecimal): String {
        val mil = BigDecimal(1000)
        val prefixos = listOf("", "k", "M", "G")
        var valor = ohms
        var i = 0
        while (valor >= mil && i < prefixos.lastIndex) {
            valor = valor.divide(mil)
            i++
        }
        val texto = valor.setScale(2, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()
            .replace('.', ',')
        return "$texto ${prefixos[i]}Ω"
    }

    /** Valores mínimo e máximo considerando a tolerância. */
    fun faixa(ohms: BigDecimal, tolerancia: CorResistor): Pair<BigDecimal, BigDecimal> {
        val pct = BigDecimal(requireNotNull(tolerancia.tolerancia).replace(',', '.'))
        val variacao = ohms.multiply(pct).divide(BigDecimal(100))
        return ohms.subtract(variacao) to ohms.add(variacao)
    }
}
