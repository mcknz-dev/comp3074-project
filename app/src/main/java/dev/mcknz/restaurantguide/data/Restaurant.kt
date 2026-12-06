package dev.mcknz.restaurantguide.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// One restaurant
// Tags are saved as one string with commas, like "Italian, vegetarian"
// Rating is 1 to 5
@Entity(tableName = "restaurants")
data class Restaurant(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val address: String,
    val phone: String,
    val description: String,
    val tags: String,
    val rating: Int
)
