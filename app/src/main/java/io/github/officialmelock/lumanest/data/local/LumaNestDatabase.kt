/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ChildEntity::class,
        GrowthEntryEntity::class,
        IllnessEpisodeEntity::class,
        HealthLogEntity::class,
        FeedingEntryEntity::class,
        CareLogEntity::class,
        CheckupRecordEntity::class,
        ToothRecordEntity::class,
        CustomAudioStoryEntity::class,
        TipBookmarkEntity::class,
        PhotoAlbumEntity::class,
        BabyPhotoEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class LumaNestDatabase : RoomDatabase() {
    abstract fun childDao(): ChildDao
    abstract fun growthDao(): GrowthDao
    abstract fun healthDao(): HealthDao
    abstract fun feedingDao(): FeedingDao
    abstract fun careLogDao(): CareLogDao
    abstract fun checkupDao(): CheckupDao
    abstract fun toothDao(): ToothDao
    abstract fun customAudioDao(): CustomAudioDao
    abstract fun tipBookmarkDao(): TipBookmarkDao
    abstract fun photoDao(): PhotoDao

    companion object {
        @Volatile
        private var INSTANCE: LumaNestDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `photo_albums` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `childId` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `accentStyle` TEXT NOT NULL,
                        `isTimelapseAlbum` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        FOREIGN KEY(`childId`) REFERENCES `children`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_photo_albums_childId` ON `photo_albums` (`childId`)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `baby_photos` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `childId` INTEGER NOT NULL,
                        `albumId` INTEGER NOT NULL,
                        `filePath` TEXT NOT NULL,
                        `caption` TEXT NOT NULL,
                        `takenAtMillis` INTEGER NOT NULL,
                        `isTimelapseFrame` INTEGER NOT NULL,
                        `ageLabelSnapshot` TEXT NOT NULL,
                        FOREIGN KEY(`childId`) REFERENCES `children`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`albumId`) REFERENCES `photo_albums`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_baby_photos_childId` ON `baby_photos` (`childId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_baby_photos_albumId` ON `baby_photos` (`albumId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_baby_photos_takenAtMillis` ON `baby_photos` (`takenAtMillis`)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `children` ADD COLUMN `photoPath` TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): LumaNestDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LumaNestDatabase::class.java,
                    "lumanest_offline_vault.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
