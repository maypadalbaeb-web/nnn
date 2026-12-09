package cz.nebezpecnelatky.domain

/**
 * Dekódování identifikačního čísla nebezpečnosti (Kemlerova kódu) podle pravidel ADR (kap. 5.3.2.3).
 * Význam číslic je pevně dán předpisem – nejde o odhad.
 */
data class KemlerMeaning(
    val code: String,
    val lines: List<String>,
    val reactsWithWater: Boolean
)

object Kemler {
    private val digitMeaning = mapOf(
        '2' to "emise plynu v důsledku tlaku nebo chemické reakce",
        '3' to "hořlavost kapalin (par) a plynů nebo samozahřívající se kapalina",
        '4' to "hořlavost pevných látek nebo samozahřívající se pevná látka",
        '5' to "oxidační (podporující hoření) účinek",
        '6' to "toxicita nebo nebezpečí infekce",
        '7' to "radioaktivita",
        '8' to "žíravost",
        '9' to "nebezpečí samovolné prudké reakce"
    )

    fun decode(rawCode: String): KemlerMeaning {
        val code = rawCode.trim().uppercase()
        val water = code.startsWith("X")
        val digits = code.removePrefix("X")
        val lines = mutableListOf<String>()

        var i = 0
        while (i < digits.length) {
            val c = digits[i]
            val doubled = i + 1 < digits.length && digits[i + 1] == c
            when {
                c == '0' && i > 0 -> lines += "Číslice 0: bez významu pro doplňkové nebezpečí."
                else -> {
                    val text = digitMeaning[c]
                    if (text != null) {
                        val prefix = if (i == 0 && !doubled) "Hlavní nebezpečí: " else if (i == 0) "Hlavní nebezpečí (zvýšené): " else if (doubled) "Další nebezpečí (zvýšené): " else "Další nebezpečí: "
                        lines += prefix + text
                    } else {
                        lines += "Číslice $c: význam není v aplikaci uveden."
                    }
                }
            }
            i += if (doubled) 2 else 1
        }
        if (water) lines += "Písmeno X: látka nebezpečně reaguje s vodou – vodu použít jen se souhlasem odborníka."
        return KemlerMeaning(code, lines, water)
    }
}

/** Obecné významy tříd ADR (pevně dané předpisem). */
object AdrClasses {
    data class Info(val name: String, val mainHazard: String)

    private val map = mapOf(
        "1" to Info("Třída 1 – Výbušné látky a předměty", "Nebezpečí výbuchu."),
        "2" to Info("Třída 2 – Plyny", "Plyn pod tlakem; podle značek hořlavý, toxický, žíravý nebo oxidující."),
        "3" to Info("Třída 3 – Hořlavé kapaliny", "Hořlavá kapalina; její páry mohou se vzduchem tvořit výbušnou směs."),
        "4.1" to Info("Třída 4.1 – Hořlavé tuhé látky", "Hořlavá pevná látka."),
        "4.2" to Info("Třída 4.2 – Samozápalné látky", "Samovznícení při styku se vzduchem nebo samozahřívání."),
        "4.3" to Info("Třída 4.3 – Látky vyvíjející hořlavé plyny při styku s vodou", "Při styku s vodou uvolňuje hořlavé plyny."),
        "5.1" to Info("Třída 5.1 – Látky podporující hoření", "Oxidující látka – podporuje hoření a zvyšuje jeho intenzitu."),
        "5.2" to Info("Třída 5.2 – Organické peroxidy", "Tepelně nestabilní, hořlavé, může se rozkládat."),
        "6.1" to Info("Třída 6.1 – Toxické látky", "Toxická látka – nebezpečí při vdechnutí, požití nebo styku s kůží."),
        "6.2" to Info("Třída 6.2 – Infekční látky", "Nebezpečí infekce."),
        "7" to Info("Třída 7 – Radioaktivní látky", "Ionizující záření."),
        "8" to Info("Třída 8 – Žíravé látky", "Žíravá látka – poškozuje kůži, oči a materiály."),
        "9" to Info("Třída 9 – Jiné nebezpečné látky a předměty", "Jiné nebezpečí, které nespadá do tříd 1–8.")
    )

    fun info(adrClass: String): Info =
        map[adrClass] ?: Info("Třída $adrClass", "Informace o třídě nejsou v aplikaci uvedeny.")
}
