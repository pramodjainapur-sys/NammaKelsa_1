package com.mindmatrix.nammakelsa

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.nammakelsa.data.NammaKelsaRepository
import com.mindmatrix.nammakelsa.data.SearchFilters
import com.mindmatrix.nammakelsa.data.SkillType
import com.mindmatrix.nammakelsa.data.SortBy
import com.mindmatrix.nammakelsa.data.SortDirection
import com.mindmatrix.nammakelsa.data.WorkGallery
import com.mindmatrix.nammakelsa.data.Worker
import com.mindmatrix.nammakelsa.data.WorkerRating
import com.mindmatrix.nammakelsa.data.WorkerWithDistance
import com.mindmatrix.nammakelsa.utils.ImageHelper
import com.mindmatrix.nammakelsa.utils.LocationHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WorkerForm(
    val workerId: Long = 0,
    val name: String = "",
    val phoneNumber: String = "",
    val profilePhotoUri: String = "",
    val skillType: String = "Plumber",
    val dailyRate: String = "",
    val experience: String = "",
    val address: String = "",
    val latitude: Double = 12.9716,
    val longitude: Double = 77.5946,
    val description: String = "",
    val isAvailableToday: Boolean = true
) {
    fun toWorker(existing: Worker? = null): Worker = Worker(
        workerId = workerId,
        name = name.trim(),
        phoneNumber = phoneNumber.filter(Char::isDigit).takeLast(10),
        profilePhotoUri = profilePhotoUri,
        skillType = skillType,
        dailyRate = dailyRate.toDoubleOrNull() ?: 0.0,
        latitude = latitude,
        longitude = longitude,
        address = address.ifBlank { "Bengaluru, Karnataka" },
        isAvailableToday = existing?.isAvailableToday ?: isAvailableToday,
        rating = existing?.rating ?: 0f,
        totalRatings = existing?.totalRatings ?: 0,
        createdAt = existing?.createdAt ?: System.currentTimeMillis(),
        experience = experience.ifBlank { "1 Year" },
        description = description.trim()
    )
}

data class UiMessage(val text: String = "")

class NammaKelsaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NammaKelsaRepository = (application as NammaKelsaApplication).repository
    private val locationHelper = LocationHelper(application)
    private val prefs = application.getSharedPreferences("namma_kelsa_user", android.content.Context.MODE_PRIVATE)

    val skills: StateFlow<List<SkillType>> = repository.skills.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    private val workers = repository.workers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val form = MutableStateFlow(WorkerForm())
    val activeWorkerId = MutableStateFlow(prefs.getLong("active_worker_id", 0L))
    val selectedWorkerId = MutableStateFlow(0L)
    val galleryIndex = MutableStateFlow(0)
    val query = MutableStateFlow("")
    val filters = MutableStateFlow(SearchFilters())
    val message = MutableStateFlow(UiMessage())
    private val currentLocation = MutableStateFlow<Location?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeWorker: StateFlow<Worker?> = activeWorkerId.flatMapLatest { id ->
        if (id == 0L) flowOf(null) else repository.observeWorker(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedWorker: StateFlow<Worker?> = selectedWorkerId.flatMapLatest { id ->
        if (id == 0L) flowOf(null) else repository.observeWorker(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeGallery: StateFlow<List<WorkGallery>> = activeWorkerId.flatMapLatest { id ->
        if (id == 0L) flowOf(emptyList()) else repository.observeGallery(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedGallery: StateFlow<List<WorkGallery>> = selectedWorkerId.flatMapLatest { id ->
        if (id == 0L) flowOf(emptyList()) else repository.observeGallery(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val ratings: StateFlow<List<WorkerRating>> = selectedWorkerId.flatMapLatest { id ->
        if (id == 0L) flowOf(emptyList()) else repository.observeRatings(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val searchResults: StateFlow<List<WorkerWithDistance>> = combine(workers, query, filters, currentLocation) { list, q, f, location ->
        val normalized = q.trim().lowercase()
        list.map { worker ->
            val distance = location?.let {
                locationHelper.calculateDistance(it.latitude, it.longitude, worker.latitude, worker.longitude)
            } ?: locationHelper.calculateDistance(12.9716, 77.5946, worker.latitude, worker.longitude)
            WorkerWithDistance(worker, distance)
        }.filter { item ->
            val worker = item.worker
            val matchesQuery = normalized.isBlank() ||
                worker.name.lowercase().contains(normalized) ||
                worker.skillType.lowercase().contains(normalized) ||
                worker.address.lowercase().contains(normalized)
            val matchesSkill = f.skillType == "All" || worker.skillType == f.skillType
            matchesQuery &&
                matchesSkill &&
                (!f.availableOnly || worker.isAvailableToday) &&
                (f.maxDistanceKm <= 0.0 || item.distanceKm <= f.maxDistanceKm) &&
                (f.minRate <= 0.0 || worker.dailyRate >= f.minRate) &&
                (f.maxRate <= 0.0 || worker.dailyRate <= f.maxRate) &&
                (f.minRating <= 0f || worker.rating >= f.minRating)
        }.let { filtered ->
            when (f.sortBy) {
                SortBy.Distance -> if (f.distanceAsc) filtered.sortedBy { it.distanceKm } else filtered.sortedByDescending { it.distanceKm }
                SortBy.Rating -> if (f.ratingAsc) filtered.sortedBy { it.worker.rating } else filtered.sortedByDescending { it.worker.rating }
                SortBy.Price -> if (f.priceAsc) filtered.sortedBy { it.worker.dailyRate } else filtered.sortedByDescending { it.worker.dailyRate }
                SortBy.Newest -> filtered.sortedByDescending { it.worker.createdAt }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        getCurrentLocation()
        // Refresh to ensure workers are loaded from database
        viewModelScope.launch {
            // Small delay to ensure database is ready
            kotlinx.coroutines.delay(500)
        }
    }

    fun refreshSearch() {
        // Trigger search refresh by updating query (empty update forces recalculation)
        query.value = query.value
    }

    fun updateForm(update: (WorkerForm) -> WorkerForm) {
        form.value = update(form.value)
    }

    fun editWorker(worker: Worker) {
        form.value = WorkerForm(
            workerId = worker.workerId,
            name = worker.name,
            phoneNumber = worker.phoneNumber,
            profilePhotoUri = worker.profilePhotoUri,
            skillType = worker.skillType,
            dailyRate = worker.dailyRate.toInt().toString(),
            experience = worker.experience,
            address = worker.address,
            latitude = worker.latitude,
            longitude = worker.longitude,
            description = worker.description,
            isAvailableToday = worker.isAvailableToday
        )
    }

    fun validateForm(): String? {
        val value = form.value
        val phone = value.phoneNumber.filter(Char::isDigit).takeLast(10)
        return when {
            value.profilePhotoUri.isBlank() -> "Please add a profile photo."
            value.name.trim().length < 3 -> "Name must be at least 3 characters."
            phone.length != 10 -> "Phone number must have 10 digits."
            value.skillType.isBlank() -> "Please select a skill."
            (value.dailyRate.toDoubleOrNull() ?: 0.0) <= 0.0 -> "Daily rate must be greater than 0."
            value.address.isBlank() -> "Please set your location or enter an address."
            else -> null
        }
    }

    fun saveWorker(onSaved: (Long) -> Unit) {
        val error = validateForm()
        if (error != null) {
            message.value = UiMessage(error)
            return
        }
        viewModelScope.launch {
            val existing = if (form.value.workerId == 0L) null else activeWorker.value
            val id = repository.upsertWorker(form.value.toWorker(existing))
            activeWorkerId.value = id
            // Persist the active worker ID
            prefs.edit().putLong("active_worker_id", id).apply()
            message.value = UiMessage("Profile saved.")
            onSaved(id)
        }
    }

    fun setAvailability(workerId: Long, available: Boolean) {
        viewModelScope.launch {
            repository.setAvailability(workerId, available)
            message.value = UiMessage(if (available) "Available for work today." else "Marked unavailable today.")
        }
    }

    fun addGalleryImage(workerId: Long, imagePath: String) {
        viewModelScope.launch {
            repository.addGalleryPhoto(WorkGallery(workerId = workerId, photoUri = imagePath))
        }
    }

    fun updateGalleryDescription(photo: WorkGallery, description: String) {
        viewModelScope.launch {
            repository.updateGalleryDescription(photo.copy(description = description))
        }
    }

    fun deleteGalleryPhoto(photo: WorkGallery) {
        viewModelScope.launch {
            repository.deleteGalleryPhoto(photo)
            ImageHelper.deleteImage(photo.photoUri)
            message.value = UiMessage("Photo removed.")
        }
    }

    fun getCurrentLocation() {
        locationHelper.getCurrentLocation { location ->
            if (location != null) currentLocation.value = location
        }
    }

    fun applyCurrentLocationToForm() {
        locationHelper.getCurrentLocation { location ->
            if (location == null) {
                message.value = UiMessage("Location permission is needed. Using Bengaluru as fallback.")
                updateForm { it.copy(address = it.address.ifBlank { "Bengaluru, Karnataka" }) }
            } else {
                val address = locationHelper.getAddressFromLocation(location.latitude, location.longitude)
                updateForm { it.copy(latitude = location.latitude, longitude = location.longitude, address = address) }
                currentLocation.value = location
            }
        }
    }

    fun selectWorker(workerId: Long) {
        selectedWorkerId.value = workerId
    }

    fun setFilter(update: (SearchFilters) -> SearchFilters) {
        filters.value = update(filters.value)
        viewModelScope.launch { repository.addSearchHistory(filters.value) }
    }

    fun toggleRatingSort() {
        setFilter { f ->
            f.copy(sortBy = SortBy.Rating, ratingAsc = !f.ratingAsc)
        }
    }

    fun toggleDistanceSort() {
        setFilter { f ->
            f.copy(sortBy = SortBy.Distance, distanceAsc = !f.distanceAsc)
        }
    }

    fun togglePriceSort() {
        setFilter { f ->
            f.copy(sortBy = SortBy.Price, priceAsc = !f.priceAsc)
        }
    }

    fun deleteWorker(workerId: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            val current = activeWorker.value
            if (current != null && current.workerId == workerId) {
                repository.deleteWorker(current)
                activeWorkerId.value = 0L
                // Clear persisted worker ID
                prefs.edit().remove("active_worker_id").apply()
                message.value = UiMessage("Account deleted.")
                onDeleted()
            } else {
                message.value = UiMessage("Unable to delete account.")
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit = {}) {
        activeWorkerId.value = 0L
        form.value = WorkerForm()
        selectedWorkerId.value = 0L
        // Clear persisted worker ID
        prefs.edit().remove("active_worker_id").apply()
        message.value = UiMessage("Logged out.")
        onLoggedOut()
    }

    fun clearMessage() {
        message.value = UiMessage()
    }
}
