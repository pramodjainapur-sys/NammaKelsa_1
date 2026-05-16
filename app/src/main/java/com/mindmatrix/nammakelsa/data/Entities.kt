package com.mindmatrix.nammakelsa.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "workers", indices = [Index("skillType"), Index("isAvailableToday")])
data class Worker(
    @PrimaryKey(autoGenerate = true) val workerId: Long = 0,
    val name: String,
    val phoneNumber: String,
    val profilePhotoUri: String,
    val skillType: String,
    val dailyRate: Double,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val isAvailableToday: Boolean = true,
    val rating: Float = 0f,
    val totalRatings: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val lastUpdated: Long = System.currentTimeMillis(),
    val experience: String,
    val description: String
)

@Entity(
    tableName = "work_gallery",
    foreignKeys = [
        ForeignKey(
            entity = Worker::class,
            parentColumns = ["workerId"],
            childColumns = ["workerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("workerId")]
)
data class WorkGallery(
    @PrimaryKey(autoGenerate = true) val galleryId: Long = 0,
    val workerId: Long,
    val photoUri: String,
    val description: String = "",
    val uploadedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "skill_types", indices = [Index(value = ["skillName"], unique = true)])
data class SkillType(
    @PrimaryKey(autoGenerate = true) val skillId: Long = 0,
    val skillName: String,
    val iconResource: Int = 0,
    val isActive: Boolean = true
)

@Entity(tableName = "search_history")
data class SearchHistory(
    @PrimaryKey(autoGenerate = true) val searchId: Long = 0,
    val skillType: String,
    val location: String,
    val maxDistance: Double,
    val searchedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "worker_ratings",
    foreignKeys = [
        ForeignKey(
            entity = Worker::class,
            parentColumns = ["workerId"],
            childColumns = ["workerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("workerId")]
)
data class WorkerRating(
    @PrimaryKey(autoGenerate = true) val ratingId: Long = 0,
    val workerId: Long,
    val customerName: String,
    val rating: Float,
    val review: String,
    val ratedAt: Long = System.currentTimeMillis()
)

data class WorkerWithDistance(
    val worker: Worker,
    val distanceKm: Double
)

data class SearchFilters(
    val skillType: String = "All",
    val maxDistanceKm: Double = 0.0,  // 0.0 means unlimited distance
    val minRate: Double = 0.0,
    val maxRate: Double = 0.0,
    val minRating: Float = 0f,
    val availableOnly: Boolean = true,
    val sortBy: SortBy = SortBy.Distance,
    val sortDirection: SortDirection = SortDirection.Asc,
    val ratingAsc: Boolean = false,  // false = high to low (descending), true = low to high (ascending)
    val distanceAsc: Boolean = true, // true = low to high (nearby first), false = high to low (farthest first)
    val priceAsc: Boolean = true     // true = low to high, false = high to low
)

enum class SortBy(val label: String) {
    Distance("Distance"),
    Rating("Rating"),
    Price("Price"),
    Newest("Newest")
}

enum class SortDirection {
    Asc,
    Desc
}

