package com.luisfagundes.core.dictionary.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [CachedWordEntity::class, SavedWordEntity::class],
    version = 2,
    exportSchema = false,
)
internal abstract class DictionaryDatabase : RoomDatabase() {
    abstract fun dictionaryDao(): DictionaryDao
    abstract fun savedWordDao(): SavedWordDao

    companion object {
        const val NAME = "dictionary.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `saved_words` (" +
                        "`word` TEXT NOT NULL, " +
                        "`partOfSpeech` TEXT NOT NULL, " +
                        "`definition` TEXT NOT NULL, " +
                        "`savedAtMillis` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`word`))",
                )
            }
        }
    }
}
