package cz.nebezpecnelatky.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SignDao {
    @Query("SELECT * FROM signs ORDER BY sortOrder")
    fun observeAll(): Flow<List<SignEntity>>

    @Query("SELECT * FROM signs WHERE code = :code LIMIT 1")
    suspend fun byCode(code: String): SignEntity?

    @Query("SELECT * FROM signs WHERE code IN (:codes)")
    suspend fun byCodes(codes: List<String>): List<SignEntity>

    @Query("SELECT COUNT(*) FROM signs")
    suspend fun count(): Int

    @Query("DELETE FROM signs")
    suspend fun deleteAll()

    @Insert
    suspend fun insertAll(items: List<SignEntity>)
}

@Dao
interface SubstanceDao {
    @Query("SELECT * FROM substances WHERE unNumber = :un ORDER BY kemler")
    suspend fun byUn(un: Int): List<SubstanceEntity>

    @Query("SELECT COUNT(*) FROM substances")
    suspend fun count(): Int

    @Query("DELETE FROM substances")
    suspend fun deleteAll()

    @Query("SELECT * FROM substances WHERE unNumber = :un AND kemler = :kemler LIMIT 1")
    suspend fun byUnAndKemler(un: Int, kemler: String): SubstanceEntity?

    @Insert
    suspend fun insertAll(items: List<SubstanceEntity>)

    @Update
    suspend fun update(item: SubstanceEntity)
}
