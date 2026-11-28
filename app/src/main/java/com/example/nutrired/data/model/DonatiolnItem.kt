package com.example.nutrired.data.model
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID
@Entity(tableName = "donations")
data class DonationItem(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val type: String,
    val isUrgent: Boolean,
    val scheduledTime: String,
    val quantity: Int = 1,
    val expirationDate: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)