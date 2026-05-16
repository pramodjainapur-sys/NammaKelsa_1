package com.mindmatrix.nammakelsa.data

import kotlinx.coroutines.flow.Flow

class NammaKelsaRepository(private val database: AppDatabase) {
    val workers: Flow<List<Worker>> = database.workerDao().getAllWorkers()
    val skills: Flow<List<SkillType>> = database.skillTypeDao().getSkills()

    fun observeWorker(workerId: Long): Flow<Worker?> = database.workerDao().observeWorkerById(workerId)
    fun observeGallery(workerId: Long): Flow<List<WorkGallery>> = database.workGalleryDao().getWorkerGallery(workerId)
    fun observeRatings(workerId: Long): Flow<List<WorkerRating>> = database.workerRatingDao().getRatings(workerId)

    suspend fun upsertWorker(worker: Worker): Long {
        return if (worker.workerId == 0L) {
            database.workerDao().insertWorker(worker)
        } else {
            database.workerDao().updateWorker(worker.copy(lastUpdated = System.currentTimeMillis()))
            worker.workerId
        }
    }

    suspend fun setAvailability(workerId: Long, available: Boolean) {
        database.workerDao().updateAvailability(workerId, available)
    }

    suspend fun addGalleryPhoto(photo: WorkGallery): Long = database.workGalleryDao().insertPhoto(photo)

    suspend fun updateGalleryDescription(photo: WorkGallery) {
        database.workGalleryDao().updatePhoto(photo)
    }

    suspend fun deleteGalleryPhoto(photo: WorkGallery) {
        database.workGalleryDao().deletePhoto(photo)
    }

    suspend fun deleteWorker(worker: Worker) {
        database.workerDao().deleteWorker(worker)
    }

    suspend fun addSearchHistory(filters: SearchFilters) {
        database.searchHistoryDao().insertSearch(
            SearchHistory(
                skillType = filters.skillType,
                location = "Current location",
                maxDistance = filters.maxDistanceKm
            )
        )
    }
}
