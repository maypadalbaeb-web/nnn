package cz.nebezpecnelatky.data

import android.content.Context
import androidx.room.withTransaction
import cz.nebezpecnelatky.data.seed.DatasetInfo
import cz.nebezpecnelatky.data.seed.SignSeed
import cz.nebezpecnelatky.data.seed.SubstanceSeed
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface LookupResult {
    /** Přesná shoda (UN + Kemler), případně jen UN, pokud Kemler nebyl zadán. */
    data class Found(val items: List<SubstanceEntity>, val kemlerWasChecked: Boolean) : LookupResult
    /** UN číslo v databázi existuje, ale s jiným Kemlerovým kódem. */
    data class KemlerMismatch(val un: Int, val knownKemlers: List<String>) : LookupResult
    data class UnknownUn(val un: Int) : LookupResult
}

/**
 * Pravidlo slučování: příchozí záznam nikdy nepřepíše existující záznam s vyšším stavem ověření.
 * Při shodném stavu vyhrává záznam s novějším datem kontroly. Identitu látky určuje dvojice UN + Kemler.
 */
internal fun mergePolicy(existing: SubstanceEntity, incoming: SubstanceEntity): SubstanceEntity? {
    val re = Verification.rank(existing.verification)
    val ri = Verification.rank(incoming.verification)
    val take = when {
        ri > re -> true
        ri < re -> false
        else -> (incoming.lastChecked ?: "") > (existing.lastChecked ?: "")
    }
    return if (take) incoming.copy(id = existing.id) else null
}

class Repository(context: Context) {
    private val appContext = context.applicationContext
    private val db = AppDatabase.get(context)
    private val signDao = db.signDao()
    private val substanceDao = db.substanceDao()
    private val seedLock = Mutex()
    private val prefs = appContext.getSharedPreferences("dataset", Context.MODE_PRIVATE)

    /** Datum poslední aktualizace lokální databáze (ISO). */
    val datasetDate: String get() = prefs.getString("date", null) ?: DatasetInfo.DATE

    /** Naplní/obnoví lokální databázi z přibalených dat. Idempotentní; nepřepisuje ověřenější záznamy. */
    suspend fun ensureSeeded() {
        seedLock.withLock {
            val upToDate = prefs.getInt("seedVersion", -1) == DatasetInfo.VERSION &&
                signDao.count() == SignSeed.all.size &&
                substanceDao.count() >= SubstanceSeed.all.size
            if (!upToDate) {
                db.withTransaction {
                    signDao.deleteAll()
                    signDao.insertAll(SignSeed.all)
                    applyUpdateInternal(SubstanceSeed.all)
                }
                prefs.edit().putInt("seedVersion", DatasetInfo.VERSION).putString("date", DatasetInfo.DATE).apply()
            }
        }
    }

    /**
     * Připravený vstupní bod pro aktualizaci databáze (např. po stažení datové sady).
     * Aktualizace běží v jedné transakci – selže-li, zůstává poslední funkční databáze.
     * Síťová část zatím není implementována (není definovaný ověřený zdroj dat).
     */
    suspend fun applyUpdate(incoming: List<SubstanceEntity>, date: String) {
        db.withTransaction { applyUpdateInternal(incoming) }
        prefs.edit().putString("date", date).apply()
    }

    private suspend fun applyUpdateInternal(incoming: List<SubstanceEntity>) {
        for (item in incoming) {
            val existing = substanceDao.byUnAndKemler(item.unNumber, item.kemler)
            if (existing == null) {
                substanceDao.insertAll(listOf(item))
            } else {
                mergePolicy(existing, item)?.let { substanceDao.update(it) }
            }
        }
    }

    val signs: Flow<List<SignEntity>> = signDao.observeAll()

    suspend fun sign(code: String): SignEntity? = signDao.byCode(code)

    suspend fun signsByCodes(codes: List<String>): List<SignEntity> =
        if (codes.isEmpty()) emptyList() else signDao.byCodes(codes)

    suspend fun lookup(un: Int, kemler: String?): LookupResult {
        ensureSeeded()
        val byUn = substanceDao.byUn(un)
        if (byUn.isEmpty()) return LookupResult.UnknownUn(un)
        if (kemler.isNullOrBlank()) return LookupResult.Found(byUn, kemlerWasChecked = false)
        val exact = byUn.filter { it.kemler.equals(kemler, ignoreCase = true) }
        return if (exact.isEmpty()) {
            LookupResult.KemlerMismatch(un, byUn.map { it.kemler }.distinct())
        } else {
            LookupResult.Found(exact, kemlerWasChecked = true)
        }
    }
}
