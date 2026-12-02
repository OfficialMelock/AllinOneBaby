/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChildDao {
    @Query("SELECT * FROM children ORDER BY createdAtMillis ASC")
    fun observeAll(): Flow<List<ChildEntity>>

    @Query("SELECT * FROM children ORDER BY createdAtMillis ASC")
    suspend fun getAll(): List<ChildEntity>

    @Query("SELECT * FROM children WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ChildEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(child: ChildEntity): Long

    @Update
    suspend fun update(child: ChildEntity)

    @Delete
    suspend fun delete(child: ChildEntity)
}

@Dao
interface GrowthDao {
    @Query("SELECT * FROM growth_entries WHERE childId = :childId ORDER BY dateEpochDay ASC")
    fun observeForChild(childId: Long): Flow<List<GrowthEntryEntity>>

    @Query("SELECT * FROM growth_entries ORDER BY dateEpochDay ASC")
    suspend fun getAll(): List<GrowthEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: GrowthEntryEntity): Long

    @Delete
    suspend fun delete(entry: GrowthEntryEntity)
}

@Dao
interface HealthDao {
    @Query("SELECT * FROM illness_episodes WHERE childId = :childId ORDER BY startTimeMillis DESC")
    fun observeEpisodes(childId: Long): Flow<List<IllnessEpisodeEntity>>

    @Query("SELECT * FROM illness_episodes ORDER BY startTimeMillis DESC")
    suspend fun getAllEpisodes(): List<IllnessEpisodeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisode(episode: IllnessEpisodeEntity): Long

    @Update
    suspend fun updateEpisode(episode: IllnessEpisodeEntity)

    @Delete
    suspend fun deleteEpisode(episode: IllnessEpisodeEntity)

    @Query("SELECT * FROM health_logs WHERE childId = :childId ORDER BY timestampMillis DESC")
    fun observeLogs(childId: Long): Flow<List<HealthLogEntity>>

    @Query("SELECT * FROM health_logs ORDER BY timestampMillis DESC")
    suspend fun getAllLogs(): List<HealthLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: HealthLogEntity): Long

    @Delete
    suspend fun deleteLog(log: HealthLogEntity)
}

@Dao
interface FeedingDao {
    @Query("SELECT * FROM feeding_entries WHERE childId = :childId ORDER BY timestampMillis DESC")
    fun observeForChild(childId: Long): Flow<List<FeedingEntryEntity>>

    @Query("SELECT * FROM feeding_entries ORDER BY timestampMillis DESC")
    suspend fun getAll(): List<FeedingEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: FeedingEntryEntity): Long

    @Delete
    suspend fun delete(entry: FeedingEntryEntity)
}

@Dao
interface CareLogDao {
    @Query("SELECT * FROM care_logs WHERE childId = :childId ORDER BY startTimeMillis DESC")
    fun observeForChild(childId: Long): Flow<List<CareLogEntity>>

    @Query("SELECT * FROM care_logs ORDER BY startTimeMillis DESC")
    suspend fun getAll(): List<CareLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: CareLogEntity): Long

    @Update
    suspend fun update(entry: CareLogEntity)

    @Delete
    suspend fun delete(entry: CareLogEntity)
}

@Dao
interface CheckupDao {
    @Query("SELECT * FROM checkup_records WHERE childId = :childId")
    fun observeForChild(childId: Long): Flow<List<CheckupRecordEntity>>

    @Query("SELECT * FROM checkup_records")
    suspend fun getAll(): List<CheckupRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: CheckupRecordEntity): Long

    @Query("DELETE FROM checkup_records WHERE childId = :childId AND scheduleCode = :code")
    suspend fun deleteByCode(childId: Long, code: String)
}

@Dao
interface ToothDao {
    @Query("SELECT * FROM tooth_records WHERE childId = :childId")
    fun observeForChild(childId: Long): Flow<List<ToothRecordEntity>>

    @Query("SELECT * FROM tooth_records")
    suspend fun getAll(): List<ToothRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: ToothRecordEntity): Long

    @Query("DELETE FROM tooth_records WHERE childId = :childId AND toothCode = :code")
    suspend fun deleteByCode(childId: Long, code: String)
}

@Dao
interface CustomAudioDao {
    @Query("SELECT * FROM custom_audio_stories ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<CustomAudioStoryEntity>>

    @Query("SELECT * FROM custom_audio_stories ORDER BY createdAtMillis DESC")
    suspend fun getAll(): List<CustomAudioStoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(story: CustomAudioStoryEntity): Long

    @Delete
    suspend fun delete(story: CustomAudioStoryEntity)
}

@Dao
interface TipBookmarkDao {
    @Query("SELECT tipId FROM tip_bookmarks")
    fun observeBookmarkedIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookmark: TipBookmarkEntity)

    @Query("DELETE FROM tip_bookmarks WHERE tipId = :tipId")
    suspend fun delete(tipId: String)
}

@Dao
interface PhotoDao {
    @Query("SELECT * FROM photo_albums WHERE childId = :childId ORDER BY isTimelapseAlbum DESC, createdAtMillis ASC")
    fun observeAlbumsForChild(childId: Long): Flow<List<PhotoAlbumEntity>>

    @Query("SELECT * FROM photo_albums WHERE childId = :childId ORDER BY isTimelapseAlbum DESC, createdAtMillis ASC")
    suspend fun getAlbumsForChild(childId: Long): List<PhotoAlbumEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlbum(album: PhotoAlbumEntity): Long

    @Delete
    suspend fun deleteAlbum(album: PhotoAlbumEntity)

    @Query("SELECT * FROM baby_photos WHERE childId = :childId ORDER BY takenAtMillis DESC")
    fun observePhotosForChild(childId: Long): Flow<List<BabyPhotoEntity>>

    @Query("SELECT * FROM baby_photos WHERE albumId = :albumId ORDER BY takenAtMillis ASC")
    suspend fun getPhotosInAlbumAsc(albumId: Long): List<BabyPhotoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: BabyPhotoEntity): Long

    @Delete
    suspend fun deletePhoto(photo: BabyPhotoEntity)
}
