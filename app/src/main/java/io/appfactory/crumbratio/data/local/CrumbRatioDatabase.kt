package io.appfactory.crumbratio.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FormulaEntity::class,
        ActiveBakeEntity::class,
        BakeJournalEntity::class,
        StarterFeedEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class CrumbRatioDatabase : RoomDatabase() {
    abstract fun formulaDao(): FormulaDao

    abstract fun activeBakeDao(): ActiveBakeDao

    abstract fun bakeJournalDao(): BakeJournalDao

    abstract fun starterFeedDao(): StarterFeedDao

    companion object {
        @Volatile
        private var instance: CrumbRatioDatabase? = null

        fun getInstance(context: Context): CrumbRatioDatabase =
            instance ?: synchronized(this) {
                instance ?: Room
                    .databaseBuilder(
                        context.applicationContext,
                        CrumbRatioDatabase::class.java,
                        "crumb_ratio.db",
                    ).build()
                    .also { instance = it }
            }
    }
}
