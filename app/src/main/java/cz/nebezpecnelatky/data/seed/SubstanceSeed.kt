package cz.nebezpecnelatky.data.seed

import cz.nebezpecnelatky.data.SubstanceEntity
import cz.nebezpecnelatky.data.Verification

/** Verze a datum přibalené datové sady. Při změně dat zvyšte VERSION. */
object DatasetInfo {
    const val VERSION = 2
    const val DATE = "2026-12-09"
}

/**
 * Seznam látek s přiřazením UN čísla, Kemlerova kódu, třídy ADR a výstražných značek
 * (podle tabulky A kapitoly 3.2 ADR).
 *
 * POZOR – STAV OVĚŘENÍ: tato data byla sestavena bez možnosti porovnání s aktuálním
 * vydáním ADR v době vzniku projektu. Před jakýmkoli reálným použitím je nutné každý
 * záznam ověřit proti aktuálnímu ADR (a bezpečnostnímu listu konkrétního produktu).
 *
 * Údaje o požární ochraně (suitable/unsuitable/fireHazards/…) jsou null, dokud nejsou
 * převzaty z dohledatelného zdroje; UI pak zobrazí upozornění o nedostupných údajích.
 * Zatím je takto doplněn pouze aceton (CAMEO Chemicals / ERG 2024, kontrola 2026-12-08).
 *
 * Kemlerův kód 33 odpovídá hořlavým kapalinám skupiny obalu I/II, kód 30 skupině III;
 * u látek, které se vyskytují v obou skupinách, jsou proto uvedeny dva záznamy (nejednoznačnost).
 */
object SubstanceSeed {
    private fun s(
        un: Int, kemler: String, cs: String, en: String, cls: String, labels: String,
        info: String? = null
    ) = SubstanceEntity(
        unNumber = un, kemler = kemler, nameCs = cs, nameEn = en, adrClass = cls,
        labels = labels, info = info
    )

    /** Pilotní ověřený záznam: acetonu odpovídá CAS 67-64-1, UN 1090 (CAMEO Chemicals, chemical/8). */
    private val acetone = s(1090, "33", "Aceton", "Acetone", "3", "3").copy(
        casNumber = "67-64-1",
        info = "Dobře rozpustný ve vodě. Prudce reaguje s kyselinou dusičnou; exotermní reakce s aldehydy. " +
            "Překlad z CAMEO Chemicals (volný).",
        suitableExtinguishers = "Malý požár: suchý hasicí prášek, CO₂, vodní tříšť (mlha) nebo pěna odolná alkoholu.\n" +
            "Velký požár: vodní tříšť, vodní mlha nebo pěna odolná alkoholu.",
        unsuitableExtinguishers = "Plný (kompaktní) proud vody nesměrovat na látku. " +
            "Zdroj uvádí, že u produktů s velmi nízkým bodem vzplanutí může být vodní tříšť málo účinná.",
        fireHazards = "Páry se snadno zapalují teplem, jiskrou nebo plamenem, tvoří se vzduchem výbušné směsi " +
            "a mohou se šířit ke zdroji zapálení. Páry jsou těžší než vzduch a hromadí se v nízko položených " +
            "a uzavřených místech. Při zahřátí mohou nádoby explodovat; odtok do kanalizace může způsobit " +
            "nebezpečí požáru nebo výbuchu.",
        protection = null,
        fireNotes = "Požár cisterny nebo nádrže: hasit z maximální vzdálenosti, nádoby chladit vodou; " +
            "ustoupit, pokud nádrž zvuky odpouští nebo mění barvu. " +
            "Chybí údaje o osobních ochranných prostředcích a o rozdílu mezi požárem látky a požárem v okolí – " +
            "doplnit z bezpečnostního listu (oddíl 5 a 8).",
        sources = "CAMEO Chemicals (NOAA) – Acetone|https://cameochemicals.noaa.gov/chemical/8",
        verification = Verification.INCOMPLETE,
        lastChecked = "2026-12-08"
    )

    private const val PG_NOTE =
        "Látka se v ADR vyskytuje ve více skupinách obalu; Kemlerův kód 33 odpovídá skupině I/II, kód 30 skupině III."

    val all: List<SubstanceEntity> = listOf(
        s(1001, "239", "Acetylen rozpuštěný", "Acetylene, dissolved", "2", "2.1"),
        s(1002, "20", "Vzduch stlačený", "Air, compressed", "2", "2.2"),
        s(1005, "268", "Amoniak bezvodý", "Ammonia, anhydrous", "2", "2.3,8"),
        s(1006, "20", "Argon stlačený", "Argon, compressed", "2", "2.2"),
        s(1011, "23", "Butan", "Butane", "2", "2.1"),
        s(1013, "20", "Oxid uhličitý", "Carbon dioxide", "2", "2.2"),
        s(1016, "263", "Oxid uhelnatý stlačený", "Carbon monoxide, compressed", "2", "2.3,2.1"),
        s(1017, "268", "Chlor", "Chlorine", "2", "2.3,5.1,8"),
        s(1038, "223", "Ethylen, chlazený kapalný", "Ethylene, refrigerated liquid", "2", "2.1"),
        s(1046, "20", "Helium stlačené", "Helium, compressed", "2", "2.2"),
        s(1049, "23", "Vodík stlačený", "Hydrogen, compressed", "2", "2.1"),
        s(1050, "268", "Chlorovodík bezvodý", "Hydrogen chloride, anhydrous", "2", "2.3,8"),
        s(1051, "663", "Kyanovodík stabilizovaný", "Hydrogen cyanide, stabilized", "6.1", "6.1,3"),
        s(1052, "886", "Fluorovodík bezvodý", "Hydrogen fluoride, anhydrous", "8", "8,6.1"),
        s(1053, "236", "Sulfan (sirovodík)", "Hydrogen sulphide", "2", "2.3,2.1"),
        s(1062, "26", "Methylbromid", "Methyl bromide", "2", "2.3"),
        s(1066, "20", "Dusík stlačený", "Nitrogen, compressed", "2", "2.2"),
        s(1072, "25", "Kyslík stlačený", "Oxygen, compressed", "2", "2.2,5.1"),
        s(1073, "225", "Kyslík, chlazený kapalný", "Oxygen, refrigerated liquid", "2", "2.2,5.1"),
        s(1076, "268", "Fosgen", "Phosgene", "2", "2.3,8"),
        s(1079, "268", "Oxid siřičitý", "Sulphur dioxide", "2", "2.3,8"),
        s(1086, "239", "Vinylchlorid stabilizovaný", "Vinyl chloride, stabilized", "2", "2.1"),
        acetone,
        s(1114, "33", "Benzen", "Benzene", "3", "3"),
        s(1170, "33", "Ethanol (ethylalkohol)", "Ethanol", "3", "3", PG_NOTE),
        s(1170, "30", "Ethanol (ethylalkohol)", "Ethanol", "3", "3", PG_NOTE),
        s(1202, "30", "Motorová nafta", "Diesel fuel", "3", "3"),
        s(1203, "33", "Benzin", "Petrol (gasoline)", "3", "3"),
        s(1219, "33", "Isopropanol", "Isopropanol", "3", "3"),
        s(1223, "30", "Petrolej", "Kerosene", "3", "3"),
        s(1230, "336", "Methanol", "Methanol", "3", "3,6.1"),
        s(1294, "33", "Toluen", "Toluene", "3", "3"),
        s(1307, "33", "Xyleny", "Xylenes", "3", "3", PG_NOTE),
        s(1307, "30", "Xyleny", "Xylenes", "3", "3", PG_NOTE),
        s(1402, "X423", "Karbid vápníku", "Calcium carbide", "4.3", "4.3"),
        s(1428, "X423", "Sodík", "Sodium", "4.3", "4.3"),
        s(1486, "50", "Dusičnan draselný", "Potassium nitrate", "5.1", "5.1"),
        s(1493, "50", "Dusičnan stříbrný", "Silver nitrate", "5.1", "5.1"),
        s(1498, "50", "Dusičnan sodný", "Sodium nitrate", "5.1", "5.1"),
        s(1779, "83", "Kyselina mravenčí (s více než 85 % kyseliny)", "Formic acid", "8", "8,3"),
        s(1789, "80", "Kyselina chlorovodíková", "Hydrochloric acid", "8", "8"),
        s(1791, "80", "Chlornan, roztok", "Hypochlorite solution", "8", "8"),
        s(1805, "80", "Kyselina fosforečná, roztok", "Phosphoric acid solution", "8", "8"),
        s(1813, "80", "Hydroxid draselný, pevný", "Potassium hydroxide, solid", "8", "8"),
        s(1814, "80", "Hydroxid draselný, roztok", "Potassium hydroxide solution", "8", "8"),
        s(1823, "80", "Hydroxid sodný, pevný", "Sodium hydroxide, solid", "8", "8"),
        s(1824, "80", "Hydroxid sodný, roztok", "Sodium hydroxide solution", "8", "8"),
        s(1830, "80", "Kyselina sírová (s více než 51 % kyseliny)", "Sulphuric acid", "8", "8"),
        s(1942, "50", "Dusičnan amonný (s nejvýše 0,2 % hořlavých látek)", "Ammonium nitrate", "5.1", "5.1"),
        s(1951, "22", "Argon, chlazený kapalný", "Argon, refrigerated liquid", "2", "2.2"),
        s(1962, "23", "Ethylen stlačený", "Ethylene, compressed", "2", "2.1"),
        s(1965, "23", "Směs uhlovodíkových plynů zkapalněná, j. n.", "Hydrocarbon gas mixture, liquefied, n.o.s.", "2", "2.1"),
        s(1969, "23", "Isobutan", "Isobutane", "2", "2.1"),
        s(1971, "23", "Methan stlačený (zemní plyn)", "Methane, compressed", "2", "2.1"),
        s(1977, "22", "Dusík, chlazený kapalný", "Nitrogen, refrigerated liquid", "2", "2.2"),
        s(1978, "23", "Propan", "Propane", "2", "2.1"),
        s(2014, "58", "Peroxid vodíku, vodný roztok (20–60 %)", "Hydrogen peroxide, aqueous solution", "5.1", "5.1,8"),
        s(2067, "50", "Dusičnanové hnojivo na bázi dusičnanu amonného", "Ammonium nitrate based fertiliser", "5.1", "5.1"),
        s(2187, "22", "Oxid uhličitý, chlazený kapalný", "Carbon dioxide, refrigerated liquid", "2", "2.2"),
        s(2672, "80", "Amoniak, vodný roztok (10–35 %)", "Ammonia solution", "8", "8"),
        s(2789, "83", "Kyselina octová ledová", "Acetic acid, glacial", "8", "8,3")
    )
}
