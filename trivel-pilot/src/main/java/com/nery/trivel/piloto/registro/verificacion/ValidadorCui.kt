package com.nery.trivel.piloto.registro.verificacion

// =====================================================================
//  CUI (Código Único de Identificación) del DPI de Guatemala: 13 dígitos.
//    NNNNNNNN  V  DD  MM
//    número    |  |   └ municipio
//              |  └ departamento (01–22)
//              └ dígito verificador
//  La licencia de conducir usa el mismo número.
// =====================================================================

object ValidadorCui {

    // Cuántos municipios tiene cada departamento (01 = Guatemala … 22 = Jutiapa).
    private val municipiosPorDepto = intArrayOf(17, 8, 16, 16, 13, 14, 19, 8, 24, 21, 9, 30, 32, 21, 8, 17, 14, 5, 11, 11, 7, 17)

    private val patron = Regex("""(?<!\d)(\d{4})\s?(\d{5})\s?(\d{4})(?!\d)""")

    /** true si el CUI pasa el dígito verificador y el departamento/municipio existen. */
    fun esValido(cui: String): Boolean {
        if (cui.length != 13 || !cui.all { it.isDigit() }) return false
        val depto = cui.substring(9, 11).toInt()
        val muni = cui.substring(11, 13).toInt()
        if (depto !in 1..municipiosPorDepto.size) return false
        if (muni !in 1..municipiosPorDepto[depto - 1]) return false
        val total = (0 until 8).sumOf { i -> (cui[i] - '0') * (i + 2) }
        return total % 11 == cui[8] - '0'
    }

    /** Busca en un texto (leído por ML Kit) el primer CUI válido. */
    fun buscar(texto: String): String? =
        patron.findAll(texto)
            .map { it.groupValues.drop(1).joinToString("") }
            .firstOrNull { esValido(it) }
}
