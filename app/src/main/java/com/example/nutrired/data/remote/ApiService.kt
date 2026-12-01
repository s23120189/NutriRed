package com.example.nutrired.data.remote
import com.example.nutrired.data.model.DonationItem
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
data class DonationDto(
    val id: String,
    val name: String,
    val type: String,
    val isUrgent: Boolean,
    val scheduledTime: String,
    val quantity: Int,
    val expirationDate: String,
    val createdAt: Long
)
fun DonationItem.toDto() = DonationDto(
    id = id,
    name = name,
    type = type,
    isUrgent = isUrgent,
    scheduledTime = scheduledTime,
    quantity = quantity,
    expirationDate = expirationDate,
    createdAt = createdAt
)

interface ApiService {
    @POST("api/donations")
    suspend fun sendDonation(@Body donation: DonationDto): Response<Unit>
}