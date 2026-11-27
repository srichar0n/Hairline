package com.hairline.tracker.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import java.io.File

class HairlineRepository(
    private val context: Context,
    private val dao: HairlineDao
) {
    val allPhotos: Flow<List<PhotoEntry>> = dao.observeAllPhotos()
    val activeTreatments: Flow<List<TreatmentItem>> = dao.observeActiveTreatments()
    val allDailyLogs: Flow<List<DailyLog>> = dao.observeAllDailyLogs()

    fun observeDailyLog(dateKey: String): Flow<DailyLog?> = dao.observeDailyLog(dateKey)

    suspend fun ensureDefaultTreatments() {
        if (dao.countTreatments() == 0) {
            dao.insertTreatments(
                listOf(
                    TreatmentItem(name = "Topical Minoxidil + Finasteride", dosageOrNote = "1 ml (5% / 0.1%)", frequency = "Daily"),
                    TreatmentItem(name = "Topical Minoxidil", dosageOrNote = "1 ml / foam", frequency = "Twice daily"),
                    TreatmentItem(name = "Oral Finasteride", dosageOrNote = "1 mg", frequency = "Daily"),
                    TreatmentItem(name = "Ketoconazole Shampoo", dosageOrNote = "Leave 3-5 min", frequency = "2-3x / week"),
                    TreatmentItem(name = "Microneedling / Dermaroller", dosageOrNote = "1.0 - 1.5 mm", frequency = "Weekly")
                )
            )
        }
    }

    fun createPhotoOutputFile(angle: PhotoAngle, timestamp: Long = System.currentTimeMillis()): File {
        val dir = File(context.filesDir, "photos/${angle.name.lowercase()}")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return File(dir, "hairline_${angle.name.lowercase()}_$timestamp.jpg")
    }

    suspend fun saveCapturedPhoto(angle: PhotoAngle, file: File, note: String = "", timestamp: Long = System.currentTimeMillis()): Long {
        val entry = PhotoEntry(
            timestamp = timestamp,
            dateKey = DateUtils.keyFromTimestamp(timestamp),
            angle = angle.name,
            filePath = file.absolutePath,
            note = note
        )
        return dao.insertPhoto(entry)
    }

    suspend fun deletePhoto(entry: PhotoEntry) {
        runCatching { File(entry.filePath).delete() }
        dao.deletePhoto(entry)
    }

    suspend fun addTreatment(name: String, dosageOrNote: String, frequency: String) {
        if (name.isBlank()) return
        dao.insertTreatment(
            TreatmentItem(
                name = name.trim(),
                dosageOrNote = dosageOrNote.trim(),
                frequency = frequency.trim().ifBlank { "Daily" }
            )
        )
    }

    suspend fun archiveTreatment(item: TreatmentItem) {
        dao.updateTreatment(item.copy(isActive = false))
    }

    suspend fun toggleTreatmentForDate(dateKey: String, treatmentId: Long) {
        val current = dao.getDailyLog(dateKey) ?: DailyLog(dateKey = dateKey)
        val updatedIds = current.completedIds().toMutableSet()
        if (!updatedIds.add(treatmentId)) {
            updatedIds.remove(treatmentId)
        }
        dao.upsertDailyLog(
            current.copy(
                completedTreatmentIdsCsv = updatedIds.sorted().joinToString(","),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateDailyMetrics(
        dateKey: String,
        sheddingLevel: Int,
        scalpComfort: Int,
        notes: String
    ) {
        val current = dao.getDailyLog(dateKey) ?: DailyLog(dateKey = dateKey)
        dao.upsertDailyLog(
            current.copy(
                sheddingLevel = sheddingLevel.coerceIn(1, 5),
                scalpComfort = scalpComfort.coerceIn(1, 5),
                notes = notes,
                updatedAt = System.currentTimeMillis()
            )
        )
    }
}
