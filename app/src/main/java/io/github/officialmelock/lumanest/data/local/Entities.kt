/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "children")
data class ChildEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val birthDateEpochDay: Long,
    val birthTimeMinutes: Int = 480, // 08:00 default
    val gender: String = "NEUTRAL",  // GIRL, BOY, NEUTRAL
    val birthWeightGrams: Int = 3400,
    val birthHeightCm: Float = 51.0f,
    val birthHeadCm: Float = 35.0f,
    val bloodType: String = "",
    val allergies: String = "",
    val pediatricianName: String = "",
    val pediatricianPhone: String = "",
    val pediatricianAddress: String = "",
    val notes: String = "",
    val accentStyle: String = "SAGE", // SAGE, PEACH, LAVENDER, OAT
    val photoPath: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "growth_entries",
    foreignKeys = [
        ForeignKey(
            entity = ChildEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("childId")]
)
data class GrowthEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val childId: Long,
    val dateEpochDay: Long,
    val weightGrams: Int?,
    val heightCm: Float?,
    val headCircumferenceCm: Float?,
    val note: String = ""
)

@Entity(
    tableName = "illness_episodes",
    foreignKeys = [
        ForeignKey(
            entity = ChildEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("childId")]
)
data class IllnessEpisodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val childId: Long,
    val title: String,
    val symptoms: String,
    val startTimeMillis: Long,
    val endTimeMillis: Long? = null,
    val severity: String = "MODERATE", // MILD, MODERATE, HIGH
    val notes: String = ""
)

@Entity(
    tableName = "health_logs",
    foreignKeys = [
        ForeignKey(
            entity = ChildEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("childId"), Index("timestampMillis")]
)
data class HealthLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val childId: Long,
    val episodeId: Long? = null,
    val timestampMillis: Long,
    val type: String, // TEMPERATURE, MEDICATION, SYMPTOM, DOCTOR_VISIT
    val temperatureCelsius: Float? = null,
    val medicationName: String = "",
    val activeIngredient: String = "",
    val dosageAmount: String = "",
    val dosageUnit: String = "ml",
    val nextDoseTimeMillis: Long? = null,
    val notes: String = ""
)

@Entity(
    tableName = "feeding_entries",
    foreignKeys = [
        ForeignKey(
            entity = ChildEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("childId"), Index("timestampMillis")]
)
data class FeedingEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val childId: Long,
    val timestampMillis: Long,
    val type: String, // BREAST_LEFT, BREAST_RIGHT, BREAST_BOTH, BOTTLE_FORMULA, BOTTLE_BREASTMILK, SOLID_FOOD, WATER_TEA
    val durationSeconds: Int = 0,
    val amountMl: Int = 0,
    val foodItems: String = "",
    val reaction: String = "NONE", // NONE, LIKED, DISLIKED, MILD_REACTION, ALLERGY_ALERT
    val notes: String = ""
)

@Entity(
    tableName = "care_logs",
    foreignKeys = [
        ForeignKey(
            entity = ChildEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("childId"), Index("startTimeMillis")]
)
data class CareLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val childId: Long,
    val startTimeMillis: Long,
    val endTimeMillis: Long? = null,
    val kind: String, // SLEEP, DIAPER_WET, DIAPER_DIRTY, DIAPER_BOTH
    val detail: String = "",
    val notes: String = ""
)

@Entity(
    tableName = "checkup_records",
    foreignKeys = [
        ForeignKey(
            entity = ChildEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["childId", "scheduleCode"], unique = true)]
)
data class CheckupRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val childId: Long,
    val scheduleCode: String, // e.g. "U1", "U4", "VAC_6IN1_1"
    val category: String,     // U_CHECKUP, VACCINATION
    val status: String = "UPCOMING", // UPCOMING, SCHEDULED, DONE, SKIPPED
    val scheduledDateEpochDay: Long? = null,
    val completedDateEpochDay: Long? = null,
    val doctorName: String = "",
    val batchNumber: String = "",
    val notes: String = ""
)

@Entity(
    tableName = "tooth_records",
    foreignKeys = [
        ForeignKey(
            entity = ChildEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["childId", "toothCode"], unique = true)]
)
data class ToothRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val childId: Long,
    val toothCode: String, // U_L5..U_L1, U_R1..U_R5, L_L5..L_L1, L_R1..L_R5
    val eruptedDateEpochDay: Long,
    val notes: String = ""
)

@Entity(tableName = "custom_audio_stories")
data class CustomAudioStoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val narrator: String,
    val uriOrPath: String,
    val durationSeconds: Int = 0,
    val sourceType: String = "RECORDED", // RECORDED, IMPORTED
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "tip_bookmarks")
data class TipBookmarkEntity(
    @PrimaryKey val tipId: String,
    val savedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "photo_albums",
    foreignKeys = [
        ForeignKey(
            entity = ChildEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("childId")]
)
data class PhotoAlbumEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val childId: Long,
    val title: String,
    val description: String = "",
    val accentStyle: String = "PEACH", // SAGE, PEACH, LAVENDER, OAT
    val isTimelapseAlbum: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "baby_photos",
    foreignKeys = [
        ForeignKey(
            entity = ChildEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PhotoAlbumEntity::class,
            parentColumns = ["id"],
            childColumns = ["albumId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("childId"), Index("albumId"), Index("takenAtMillis")]
)
data class BabyPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val childId: Long,
    val albumId: Long,
    val filePath: String,
    val caption: String = "",
    val takenAtMillis: Long = System.currentTimeMillis(),
    val isTimelapseFrame: Boolean = false,
    val ageLabelSnapshot: String = ""
)
