package com.mindmatrix.nammakelsa.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorker(worker: Worker): Long

    @Update
    suspend fun updateWorker(worker: Worker)

    @Delete
    suspend fun deleteWorker(worker: Worker)

    @Query("SELECT * FROM workers WHERE workerId = :id")
    fun observeWorkerById(id: Long): Flow<Worker?>

    @Query("SELECT * FROM workers WHERE workerId = :id")
    suspend fun getWorkerById(id: Long): Worker?

    @Query("SELECT * FROM workers WHERE skillType = :skill ORDER BY lastUpdated DESC")
    fun getWorkersBySkill(skill: String): Flow<List<Worker>>

    @Query("SELECT * FROM workers WHERE isAvailableToday = 1 ORDER BY lastUpdated DESC")
    fun getAvailableWorkers(): Flow<List<Worker>>

    @Query("UPDATE workers SET isAvailableToday = :status, lastUpdated = :updatedAt WHERE workerId = :id")
    suspend fun updateAvailability(id: Long, status: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM workers ORDER BY lastUpdated DESC")
    fun getAllWorkers(): Flow<List<Worker>>
}

@Dao
interface WorkGalleryDao {
    @Insert
    suspend fun insertPhoto(photo: WorkGallery): Long

    @Update
    suspend fun updatePhoto(photo: WorkGallery)

    @Delete
    suspend fun deletePhoto(photo: WorkGallery)

    @Query("SELECT * FROM work_gallery WHERE workerId = :workerId ORDER BY uploadedAt DESC")
    fun getWorkerGallery(workerId: Long): Flow<List<WorkGallery>>

    @Query("SELECT * FROM work_gallery WHERE galleryId = :galleryId")
    suspend fun getPhoto(galleryId: Long): WorkGallery?

    @Query("SELECT COUNT(*) FROM work_gallery WHERE workerId = :workerId")
    suspend fun getPhotoCount(workerId: Long): Int
}

@Dao
interface SkillTypeDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSkill(skill: SkillType): Long

    @Query("SELECT * FROM skill_types WHERE isActive = 1 ORDER BY skillName")
    fun getSkills(): Flow<List<SkillType>>
}

@Dao
interface SearchHistoryDao {
    @Insert
    suspend fun insertSearch(searchHistory: SearchHistory)

    @Query("SELECT * FROM search_history ORDER BY searchedAt DESC LIMIT 20")
    fun getRecentSearches(): Flow<List<SearchHistory>>
}

@Dao
interface WorkerRatingDao {
    @Insert
    suspend fun insertRating(rating: WorkerRating): Long

    @Query("SELECT * FROM worker_ratings WHERE workerId = :workerId ORDER BY ratedAt DESC")
    fun getRatings(workerId: Long): Flow<List<WorkerRating>>
}
