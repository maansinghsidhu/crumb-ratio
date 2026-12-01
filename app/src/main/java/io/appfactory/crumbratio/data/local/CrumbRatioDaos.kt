package io.appfactory.crumbratio.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FormulaDao {
    @Query("SELECT * FROM formulas ORDER BY isFavorite DESC, isBundled ASC, name ASC")
    fun observeAll(): Flow<List<FormulaEntity>>

    @Query("SELECT * FROM formulas ORDER BY isFavorite DESC, name ASC")
    suspend fun getAllSnapshot(): List<FormulaEntity>

    @Query("SELECT * FROM formulas WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): FormulaEntity?

    @Query("SELECT COUNT(*) FROM formulas")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: FormulaEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(entities: List<FormulaEntity>)

    @Query("UPDATE formulas SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(
        id: String,
        favorite: Boolean,
    )

    @Query("DELETE FROM formulas WHERE id = :id AND isBundled = 0")
    suspend fun deleteCustomById(id: String)
}

@Dao
interface ActiveBakeDao {
    @Query("SELECT * FROM active_bake_sessions ORDER BY startedAtMs DESC LIMIT 1")
    fun observeLatest(): Flow<ActiveBakeEntity?>

    @Query("SELECT * FROM active_bake_sessions ORDER BY startedAtMs DESC LIMIT 1")
    suspend fun getLatestSnapshot(): ActiveBakeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ActiveBakeEntity)

    @Query("DELETE FROM active_bake_sessions")
    suspend fun clearAll()
}

@Dao
interface BakeJournalDao {
    @Query("SELECT * FROM bake_journal_entries ORDER BY bakedAtMs DESC")
    fun observeAll(): Flow<List<BakeJournalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: BakeJournalEntity)

    @Query("DELETE FROM bake_journal_entries WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface StarterFeedDao {
    @Query("SELECT * FROM starter_feed_logs ORDER BY fedAtMs DESC LIMIT 30")
    fun observeRecent(): Flow<List<StarterFeedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: StarterFeedEntity)

    @Query("DELETE FROM starter_feed_logs WHERE id = :id")
    suspend fun deleteById(id: String)
}
