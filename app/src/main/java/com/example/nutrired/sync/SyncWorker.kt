package com.example.nutrired.sync
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.nutrired.NutriRedApp
import com.example.nutrired.data.remote.RetrofitClient
import com.example.nutrired.data.remote.toDto
import java.io.IOException
class SyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val repository = (applicationContext as NutriRedApp).repository
        val pending = repository.getPendingDonations()
        for (item in pending) {
            try {
                val response = RetrofitClient.api.sendDonation(item.toDto())
                if (response.isSuccessful) {
                    repository.markAsSynced(item.id)
                } else if (response.code() >= 500) {
                    return Result.retry()
                } else {
                    return Result.failure()
                }
            } catch (e: IOException) {
                // Sin conexión o servidor inalcanzable
                return Result.retry()
            }
        }
        return Result.success()
    }
}