package cz.nebezpecnelatky.data

import android.content.Context
import androidx.room.withTransaction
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

class Repository(context: Context) {
    private val db = AppDatabase.get(context)
    private val signDao = db.signDao()
    private val substanceDao = db.substanceDao()
    private val seedLock = Mutex()

    /** Naplní/obnoví lokální databázi z přibalených dat. Volá se při startu; je idempotentní. */
    suspend fun ensureSeeded() = seedLock.withLock {
        val signsOk = signDao.count() == SignSeed.all.size
        val substancesOk = substanceDao.count() == SubstanceSeed.all.size
        if (signsOk && substancesOk) return
        db.withTransaction {
            signDao.deleteAll()
            substanceDao.deleteAll()
            signDao.insertAll(SignSeed.all)
            substanceDao.insertAll(SubstanceSeed.all)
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
