package com.example.nutrired
import android.app.Application
import com.example.nutrired.data.local.AppDatabase
import com.example.nutrired.data.repository.DonationRepository
class NutriRedApp : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { DonationRepository(database.donationDao()) }
}