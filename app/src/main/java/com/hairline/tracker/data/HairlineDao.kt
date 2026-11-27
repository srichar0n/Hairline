package com.hairline.tracker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HairlineDao {

    @Query("SELECT * FROM photo_entries ORDER BY timestamp DESC")
    fun observeAllPhotos(): Flow<List<PhotoEntry>>

    @Query("SELECT * FROM photo_entries WHERE angle = :angle ORDER BY timestamp ASC")
    fun observePhotosByAngle(angle: String): Flow<List<PhotoEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(entry: PhotoEntry): Long

    @Delete
    suspend fun deletePhoto(entry: PhotoEntry)

    @Query("SELECT * FROM treatment_items WHERE isActive = 1 ORDER BY createdAt ASC")
    fun observeActiveTreatments(): Flow<List<TreatmentItem>>

    @Query("SELECT COUNT(*) FROM treatment_items")
    suspend fun countTreatments(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTreatment(item: TreatmentItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTreatments(items: List<TreatmentItem>)

    @Update
    suspend fun updateTreatment(item: TreatmentItem)

    @Query("SELECT * FROM daily_logs ORDER BY dateKey DESC")
    fun observeAllDailyLogs(): Flow<List<DailyLog>>

    @Query("SELECT * FROM daily_logs WHERE dateKey = :dateKey LIMIT 1")
    fun observeDailyLog(dateKey: String): Flow<DailyLog?>

    @Query("SELECT * FROM daily_logs WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyLog(dateKey: String): DailyLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLog(log: DailyLog)
}
