package com.example.nutrired
import android.app.Application
import com.example.nutrired.data.local.AppDatabase
import com.example.nutrired.data.repository.DonationRepository
import com.example.nutrired.sync.SyncScheduler
class NutriRedApp : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { DonationRepository(database.donationDao()) }

    override fun onCreate() {
        super.onCreate()
        // Al abrir la app, intenta enviar lo que haya quedado pendiente
        SyncScheduler.enqueue(this)
    }
}