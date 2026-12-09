package cz.nebezpecnelatky.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object SignCategory {
    const val GHS = "GHS piktogramy"
    const val ADR_CLASS = "ADR – třídy nebezpečnosti"
    const val ADR_OTHER = "ADR – ostatní značení"
    const val OTHER = "Další označení"
    val all = listOf(GHS, ADR_CLASS, ADR_OTHER, OTHER)
}

/** Stav ověření záznamu o látce. */
object Verification {
    const val VERIFIED = "VERIFIED"      // porovnáno s ≥ 1 oficiálním zdrojem a zkontrolováno
    const val INCOMPLETE = "INCOMPLETE"  // přejato z jednoho zdroje, neúplné nebo bez porovnání s SDS
    const val NEEDS_CHECK = "NEEDS_CHECK" // neověřeno, vyžaduje kontrolu

    fun rank(status: String): Int = when (status) {
        VERIFIED -> 2
        INCOMPLETE -> 1
        else -> 0
    }

    fun label(status: String): String = when (status) {
        VERIFIED -> "Ověřeno"
        INCOMPLETE -> "Neúplné – vyžaduje porovnání s bezpečnostním listem"
        else -> "Neověřeno – vyžaduje kontrolu"
    }
}

@Entity(tableName = "signs")
data class SignEntity(
    @PrimaryKey val code: String,
    val category: String,
    val nameCs: String,
    val international: String,
    val meaning: String,
    val hazard: String,
    val whereFound: String,
    val precautions: String,
    val sortOrder: Int
)

@Entity(tableName = "substances", indices = [Index("unNumber")])
data class SubstanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val unNumber: Int,
    /** Kemlerův kód včetně případného úvodního X, např. "33", "X423". */
    val kemler: String,
    val nameCs: String,
    val nameEn: String,
    /** Třída ADR, např. "2", "3", "5.1", "8". */
    val adrClass: String,
    /** Čárkou oddělené třídy výstražných značek ADR, např. "2.3,8". */
    val labels: String,
    val casNumber: String? = null,
    /** Čárkou oddělené kódy GHS piktogramů (GHS01…GHS09); null = klasifikace není v databázi. */
    val ghsCodes: String? = null,
    val info: String? = null,
    // --- Požární ochrana (null = informace nejsou dostupné nebo vyžadují ověření) ---
    val suitableExtinguishers: String? = null,
    val unsuitableExtinguishers: String? = null,
    val fireHazards: String? = null,
    val protection: String? = null,
    val fireNotes: String? = null,
    /** Zdroje: jeden na řádek ve tvaru "Název|URL". */
    val sources: String? = null,
    val verification: String = Verification.NEEDS_CHECK,
    /** Datum poslední kontroly údajů (ISO yyyy-MM-dd). */
    val lastChecked: String? = null,
    // --- Fotografie (jen z přibalených assets; vyžaduje autora a licenci) ---
    val photoAsset: String? = null,
    val photoCredit: String? = null,
    val photoLicense: String? = null,
    val photoSourceUrl: String? = null
)
