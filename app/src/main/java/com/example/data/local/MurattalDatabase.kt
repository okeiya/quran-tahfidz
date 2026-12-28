package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        AyahEntity::class,
        BookmarkEntity::class,
        HafalanTargetEntity::class,
        RecitationEvaluationEntity::class,
        DownloadedSurahEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class MurattalDatabase : RoomDatabase() {
    abstract fun ayahDao(): AyahDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun hafalanDao(): HafalanDao
    abstract fun evaluationDao(): EvaluationDao
    abstract fun downloadDao(): DownloadDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE ayahs ADD COLUMN textTajweed TEXT NOT NULL DEFAULT ''")
            }
        }

        @Volatile
        private var INSTANCE: MurattalDatabase? = null

        fun getInstance(context: Context): MurattalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MurattalDatabase::class.java,
                    "murattal_local.db"
                ).addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
