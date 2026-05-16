package com.mindmatrix.nammakelsa.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Worker::class, WorkGallery::class, SkillType::class, SearchHistory::class, WorkerRating::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workerDao(): WorkerDao
    abstract fun workGalleryDao(): WorkGalleryDao
    abstract fun skillTypeDao(): SkillTypeDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun workerRatingDao(): WorkerRatingDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "namma_kelsa_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.let { populateSkillTypes(it.skillTypeDao()) }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun populateSkillTypes(skillTypeDao: SkillTypeDao) {
            listOf(
                "AC Technician", "Carpenter", "Cleaner", "Electrician",
                "Mason", "Painter", "Plumber", "Tiler", "Welder"
            ).forEach { skillTypeDao.insertSkill(SkillType(skillName = it)) }
        }
    }
}
