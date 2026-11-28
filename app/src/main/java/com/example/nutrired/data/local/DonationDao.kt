package com.example.nutrired.data.local
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nutrired.data.model.DonationItem
import kotlinx.coroutines.flow.Flow
@Dao
interface DonationDao {
    @Query("SELECT * FROM donations ORDER BY isUrgent DESC, createdAt DESC")
    fun observeAll(): Flow<List<DonationItem>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: DonationItem)
    // Registros que aún no se han enviado a la nube (los usa Persona C)
    @Query("SELECT * FROM donations WHERE isSynced = 0")
    suspend fun getPending(): List<DonationItem>
    @Query("UPDATE donations SET isSynced = 1 WHERE id = :id")
    suspend fun markSynced(id: String)
}
