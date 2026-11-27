package com.hairline.tracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

enum class PhotoAngle(val displayName: String, val shortName: String, val guideHint: String) {
    FRONT_HAIRLINE(
        displayName = "Front Hairline",
        shortName = "Front",
        guideHint = "Look straight ahead, tilt slightly down so your hairline is centered."
    ),
    LEFT_TEMPLE(
        displayName = "Left Temple",
        shortName = "L Temple",
        guideHint = "Turn head 45° right to frame your left temple clearly."
    ),
    RIGHT_TEMPLE(
        displayName = "Right Temple",
        shortName = "R Temple",
        guideHint = "Turn head 45° left to frame your right temple clearly."
    ),
    CROWN(
        displayName = "Crown",
        shortName = "Crown",
        guideHint = "Hold phone above the back of your head facing the crown."
    ),
    TOP(
        displayName = "Top View",
        shortName = "Top",
        guideHint = "Hold phone directly overhead looking down at the part/mid-scalp."
    )
}

@Entity(tableName = "photo_entries")
data class PhotoEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val dateKey: String,
    val angle: String,
    val filePath: String,
    val note: String = ""
) {
    val photoAngle: PhotoAngle
        get() = PhotoAngle.entries.firstOrNull { it.name == angle } ?: PhotoAngle.FRONT_HAIRLINE
}

@Entity(tableName = "treatment_items")
data class TreatmentItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dosageOrNote: String = "",
    val frequency: String = "Daily",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_logs")
data class DailyLog(
    @PrimaryKey val dateKey: String,
    val completedTreatmentIdsCsv: String = "",
    val sheddingLevel: Int = 3,
    val scalpComfort: Int = 4,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun completedIds(): Set<Long> =
        completedTreatmentIdsCsv
            .split(",")
            .mapNotNull { it.trim().toLongOrNull() }
            .toSet()
}

object DateUtils {
    private val keyFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val displayFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")
    private val shortFormatter = DateTimeFormatter.ofPattern("MMM d")

    fun todayKey(): String = LocalDate.now().format(keyFormatter)

    fun keyFromTimestamp(timestamp: Long): String =
        Instant.ofEpochMilli(timestamp)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .format(keyFormatter)

    fun formatDisplayDate(dateKey: String): String =
        runCatching { LocalDate.parse(dateKey, keyFormatter).format(displayFormatter) }
            .getOrDefault(dateKey)

    fun formatShortDate(dateKey: String): String =
        runCatching { LocalDate.parse(dateKey, keyFormatter).format(shortFormatter) }
            .getOrDefault(dateKey)

    fun daysBetween(startDateKey: String, endDateKey: String = todayKey()): Long =
        runCatching {
            val start = LocalDate.parse(startDateKey, keyFormatter)
            val end = LocalDate.parse(endDateKey, keyFormatter)
            java.time.temporal.ChronoUnit.DAYS.between(start, end)
        }.getOrDefault(0L)

    fun startOfWeek(date: LocalDate = LocalDate.now()): LocalDate =
        date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    fun weekKeyRange(weeksAgo: Int): Pair<LocalDate, LocalDate> {
        val monday = startOfWeek().minusWeeks(weeksAgo.toLong())
        return monday to monday.plusDays(6)
    }

    fun isDateInWeek(dateKey: String, weeksAgo: Int): Boolean =
        runCatching {
            val d = LocalDate.parse(dateKey, keyFormatter)
            val (start, end) = weekKeyRange(weeksAgo)
            !d.isBefore(start) && !d.isAfter(end)
        }.getOrDefault(false)

    fun shortDayName(day: DayOfWeek): String =
        day.getDisplayName(TextStyle.SHORT, Locale.getDefault())

    fun nextScanStatus(
        preferredDays: Set<DayOfWeek>,
        scansThisWeek: Int,
        todayHasPhoto: Boolean,
        weeklyGoal: Int = 2
    ): String {
        if (scansThisWeek >= weeklyGoal) return "Weekly goal met"
        val today = LocalDate.now().dayOfWeek
        if (today in preferredDays && !todayHasPhoto) return "Scan due today"

        val sorted = preferredDays.sortedBy { it.value }
        if (sorted.isEmpty()) return "Pick 2 scan days"

        for (offset in 1..7) {
            val candidate = LocalDate.now().plusDays(offset.toLong()).dayOfWeek
            if (candidate in sorted) {
                return if (offset == 1) "Next scan tomorrow" else "Next: ${shortDayName(candidate)}"
            }
        }
        return "2x / week"
    }
}
