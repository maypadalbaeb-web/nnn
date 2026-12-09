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
    /** Čárkou oddělené třídy výstražných značek (vzorů bezpečnostních značek), např. "2.3,8". */
    val labels: String,
    /** Doplňující informace – jen ověřené; jinak null. */
    val info: String?,
    /** Ověřený údaj o hašení z bezpečnostního listu / oficiálního pokynu; jinak null = neověřeno. */
    val extinguishing: String?
)
