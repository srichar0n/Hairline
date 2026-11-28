package com.hairline.tracker.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hairline.tracker.HairlineApp
import com.hairline.tracker.analysis.PhotoAnalysisResult
import com.hairline.tracker.analysis.ScalpPhotoAnalyzer
import com.hairline.tracker.data.DailyLog
import com.hairline.tracker.data.DateUtils
import com.hairline.tracker.data.HairLossScales
import com.hairline.tracker.data.PhotoAngle
import com.hairline.tracker.data.PhotoEntry
import com.hairline.tracker.data.ScaleRecord
import com.hairline.tracker.data.ScaleStageInfo
import com.hairline.tracker.data.ScaleType
import com.hairline.tracker.data.TreatmentItem
import com.hairline.tracker.notifications.ScanReminderWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.DayOfWeek

data class HairlineUiState(
    val photos: List<PhotoEntry> = emptyList(),
    val treatments: List<TreatmentItem> = emptyList(),
    val dailyLogs: List<DailyLog> = emptyList(),
    val todayLog: DailyLog? = null,
    val todayKey: String = DateUtils.todayKey(),
    val preferredScanDays: Set<DayOfWeek> = setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY),
    val weeklyGoal: Int = 2,
    val onboardingCompleted: Boolean = false,
    val focusArea: String = "Front Hairline",
    val remindersEnabled: Boolean = false,
    val userName: String = "",
    val currentScaleId: String? = null,
    val scaleHistory: List<ScaleRecord> = emptyList(),
    val analysisResult: PhotoAnalysisResult? = null,
    val isAnalyzing: Boolean = false
) {
    val currentScaleInfo: ScaleStageInfo?
        get() = HairLossScales.findById(currentScaleId)
    val totalDaysTracked: Int
        get() = (photos.map { it.dateKey } + dailyLogs.filter { it.completedIds().isNotEmpty() || it.notes.isNotBlank() }.map { it.dateKey })
            .distinct()
            .size

    val firstPhotoDateKey: String?
        get() = photos.minByOrNull { it.timestamp }?.dateKey

    val journeyDays: Long
        get() = firstPhotoDateKey?.let { DateUtils.daysBetween(it, todayKey) + 1 } ?: 0L

    val scansThisWeek: Int
        get() = photos
            .filter { DateUtils.isDateInWeek(it.dateKey, weeksAgo = 0) }
            .map { it.dateKey }
            .distinct()
            .size

    val todayHasPhoto: Boolean
        get() = photos.any { it.dateKey == todayKey }

    val nextScanStatus: String
        get() = DateUtils.nextScanStatus(
            preferredDays = preferredScanDays,
            scansThisWeek = scansThisWeek,
            todayHasPhoto = todayHasPhoto,
            weeklyGoal = weeklyGoal
        )

    val weeklyScanHistory: List<Pair<String, Float>>
        get() = (5 downTo 0).map { weeksAgo ->
            val count = photos
                .filter { DateUtils.isDateInWeek(it.dateKey, weeksAgo) }
                .map { it.dateKey }
                .distinct()
                .size
            val label = if (weeksAgo == 0) "This wk" else "-${weeksAgo}w"
            label to (count.toFloat() / weeklyGoal).coerceIn(0f, 1f)
        }

    fun photosForAngle(angle: PhotoAngle): List<PhotoEntry> =
        photos.filter { it.photoAngle == angle }.sortedBy { it.timestamp }

    fun baselinePhotoForAngle(angle: PhotoAngle): PhotoEntry? =
        photosForAngle(angle).firstOrNull()

    fun latestPhotoForAngle(angle: PhotoAngle): PhotoEntry? =
        photosForAngle(angle).lastOrNull()
}

private data class UserPrefsState(
    val preferredDays: Set<DayOfWeek>,
    val onboardingCompleted: Boolean,
    val focusArea: String,
    val remindersEnabled: Boolean,
    val userName: String,
    val currentScaleId: String?,
    val scaleHistory: List<ScaleRecord>
)

class HairlineViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val repository = (application as HairlineApp).repository
    private val prefs = application.getSharedPreferences("hairline_prefs", Context.MODE_PRIVATE)
    private val todayKey = DateUtils.todayKey()

    private val userPrefsFlow = MutableStateFlow(
        UserPrefsState(
            preferredDays = loadPreferredDays(),
            onboardingCompleted = prefs.getBoolean("onboarding_completed", false),
            focusArea = prefs.getString("focus_area", "Front Hairline") ?: "Front Hairline",
            remindersEnabled = prefs.getBoolean("reminders_enabled", false),
            userName = prefs.getString("user_name", "") ?: "",
            currentScaleId = prefs.getString("current_scale_id", null),
            scaleHistory = loadScaleHistory()
        )
    )

    private val analysisResultFlow = MutableStateFlow<PhotoAnalysisResult?>(null)
    private val isAnalyzingFlow = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.ensureDefaultTreatments()
            if (userPrefsFlow.value.remindersEnabled) {
                ScanReminderWorker.syncSchedule(appContext, true)
            }
        }
    }

    val uiState: StateFlow<HairlineUiState> = combine(
        repository.allPhotos,
        repository.activeTreatments,
        repository.allDailyLogs,
        repository.observeDailyLog(todayKey),
        userPrefsFlow
    ) { photos, treatments, logs, todayLog, userPrefs ->
        HairlineUiState(
            photos = photos,
            treatments = treatments,
            dailyLogs = logs,
            todayLog = todayLog,
            todayKey = todayKey,
            preferredScanDays = userPrefs.preferredDays,
            onboardingCompleted = userPrefs.onboardingCompleted,
            focusArea = userPrefs.focusArea,
            remindersEnabled = userPrefs.remindersEnabled,
            userName = userPrefs.userName,
            currentScaleId = userPrefs.currentScaleId,
            scaleHistory = userPrefs.scaleHistory
        )
    }.combine(analysisResultFlow) { state, analysis ->
        state.copy(analysisResult = analysis)
    }.combine(isAnalyzingFlow) { state, analyzing ->
        state.copy(isAnalyzing = analyzing)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HairlineUiState(
            todayKey = todayKey,
            preferredScanDays = userPrefsFlow.value.preferredDays,
            onboardingCompleted = userPrefsFlow.value.onboardingCompleted,
            focusArea = userPrefsFlow.value.focusArea,
            remindersEnabled = userPrefsFlow.value.remindersEnabled,
            userName = userPrefsFlow.value.userName,
            currentScaleId = userPrefsFlow.value.currentScaleId,
            scaleHistory = userPrefsFlow.value.scaleHistory
        )
    )

    private fun loadPreferredDays(): Set<DayOfWeek> {
        val saved = prefs.getString("preferred_scan_days", null)
        if (saved.isNullOrBlank()) {
            return setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)
        }
        val parsed = saved.split(",")
            .mapNotNull { runCatching { DayOfWeek.valueOf(it.trim()) }.getOrNull() }
            .toSet()
        return if (parsed.size == 2) parsed else setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)
    }

    fun togglePreferredScanDay(day: DayOfWeek) {
        val current = userPrefsFlow.value.preferredDays.toMutableList()
        if (day in current) {
            if (current.size > 1) {
                current.remove(day)
            }
        } else {
            if (current.size >= 2) {
                current.removeAt(0)
            }
            current.add(day)
        }
        val updated = current.toSet()
        userPrefsFlow.value = userPrefsFlow.value.copy(preferredDays = updated)
        prefs.edit().putString("preferred_scan_days", updated.joinToString(",") { it.name }).apply()
    }

    fun completeOnboarding(focusArea: String, remindersEnabled: Boolean) {
        prefs.edit()
            .putBoolean("onboarding_completed", true)
            .putString("focus_area", focusArea)
            .putBoolean("reminders_enabled", remindersEnabled)
            .apply()
        userPrefsFlow.value = userPrefsFlow.value.copy(
            onboardingCompleted = true,
            focusArea = focusArea,
            remindersEnabled = remindersEnabled
        )
        ScanReminderWorker.syncSchedule(appContext, remindersEnabled)
    }

    fun setRemindersEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("reminders_enabled", enabled).apply()
        userPrefsFlow.value = userPrefsFlow.value.copy(remindersEnabled = enabled)
        ScanReminderWorker.syncSchedule(appContext, enabled)
    }

    fun updateUserName(name: String) {
        val cleaned = name.trim()
        prefs.edit().putString("user_name", cleaned).apply()
        userPrefsFlow.value = userPrefsFlow.value.copy(userName = cleaned)
    }

    private fun loadScaleHistory(): List<ScaleRecord> {
        val raw = prefs.getString("scale_history", null) ?: return emptyList()
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size >= 2) ScaleRecord(stageId = parts[0], dateKey = parts[1]) else null
        }
    }

    fun saveScaleStage(stageId: String) {
        val newRecord = ScaleRecord(stageId = stageId, dateKey = todayKey)
        val updatedHistory = (listOf(newRecord) + userPrefsFlow.value.scaleHistory
            .filterNot { it.dateKey == todayKey && it.stageId == stageId })
            .take(12)
        val serialized = updatedHistory.joinToString(";") { "${it.stageId}|${it.dateKey}" }
        prefs.edit()
            .putString("current_scale_id", stageId)
            .putString("scale_history", serialized)
            .apply()
        userPrefsFlow.value = userPrefsFlow.value.copy(
            currentScaleId = stageId,
            scaleHistory = updatedHistory
        )
    }

    fun analyzeLatestPhotos(scaleType: ScaleType) {
        if (isAnalyzingFlow.value) return
        val latestMap = PhotoAngle.entries.mapNotNull { angle ->
            uiState.value.latestPhotoForAngle(angle)?.let { angle to it }
        }.toMap()
        if (latestMap.isEmpty()) return

        viewModelScope.launch {
            isAnalyzingFlow.value = true
            val result = withContext(Dispatchers.Default) {
                ScalpPhotoAnalyzer.analyzeLatestPhotos(scaleType, latestMap)
            }
            analysisResultFlow.value = result
            isAnalyzingFlow.value = false
        }
    }

    fun createPhotoOutputFile(angle: PhotoAngle, timestamp: Long = System.currentTimeMillis()): File =
        repository.createPhotoOutputFile(angle, timestamp)

    fun saveCapturedPhoto(angle: PhotoAngle, file: File, note: String = "", timestamp: Long = System.currentTimeMillis()) {
        viewModelScope.launch {
            repository.saveCapturedPhoto(angle, file, note, timestamp)
        }
    }

    fun deletePhoto(entry: PhotoEntry) {
        viewModelScope.launch {
            repository.deletePhoto(entry)
        }
    }

    fun toggleTreatment(treatmentId: Long, dateKey: String = todayKey) {
        viewModelScope.launch {
            repository.toggleTreatmentForDate(dateKey, treatmentId)
        }
    }

    fun addTreatment(name: String, dosageOrNote: String, frequency: String) {
        viewModelScope.launch {
            repository.addTreatment(name, dosageOrNote, frequency)
        }
    }

    fun archiveTreatment(item: TreatmentItem) {
        viewModelScope.launch {
            repository.archiveTreatment(item)
        }
    }

    fun updateDailyMetrics(
        sheddingLevel: Int,
        scalpComfort: Int,
        notes: String,
        dateKey: String = todayKey
    ) {
        viewModelScope.launch {
            repository.updateDailyMetrics(dateKey, sheddingLevel, scalpComfort, notes)
        }
    }
}
