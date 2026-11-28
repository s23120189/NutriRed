package com.example.nutrired.data.local
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.nutrired.data.model.DonationItem
@Database(entities = [DonationItem::class], version = 1, exportSchema =
    false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun donationDao(): DonationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nutrired.db"
                ).build().also { INSTANCE = it }
            }
    }
}