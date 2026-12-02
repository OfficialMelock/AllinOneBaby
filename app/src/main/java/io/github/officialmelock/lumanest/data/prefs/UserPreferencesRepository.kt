/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.officialmelock.lumanest.core.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lumanest_prefs")

data class UserPrefs(
    val language: AppLanguage = AppLanguage.DE,
    val softDarkMode: Boolean = false,
    val activeChildId: Long = -1L,
    val pinHash: String = "",
    val launchCount: Int = 0,
    val firstLaunchMillis: Long = 0L,
    val kofiDismissedForever: Boolean = false,
    val kofiLastShownMillis: Long = 0L,
    val lastBreastSide: String = "LEFT",
    val feedingAlarmEnabled: Boolean = false,
    val feedingAlarmIntervalMinutes: Int = 180,
    val feedingAlarmNextEpochMillis: Long = 0L,
    val feedingAlarmAutoReset: Boolean = true,
    val checkedEssentialIds: Set<String> = emptySet(),
    val favoriteContrastCardIds: Set<Int> = emptySet()
) {
    val isPinEnabled: Boolean get() = pinHash.isNotBlank()

    /**
     * Play-Store-friendly, never-annoying Ko-fi prompt logic:
     * Only eligible after 6+ launches AND 3+ days since first launch,
     * never more than once every 30 days, and immediately respects permanent dismissal.
     */
    fun shouldShowGentleSupportPrompt(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (kofiDismissedForever) return false
        if (launchCount < 6) return false
        if (firstLaunchMillis <= 0L) return false
        val threeDaysMs = 3L * 24L * 60L * 60L * 1000L
        val thirtyDaysMs = 30L * 24L * 60L * 60L * 1000L
        if (nowMillis - firstLaunchMillis < threeDaysMs) return false
        if (kofiLastShownMillis > 0L && nowMillis - kofiLastShownMillis < thirtyDaysMs) return false
        return true
    }
}

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val SOFT_DARK_MODE = booleanPreferencesKey("soft_dark_mode")
        val ACTIVE_CHILD_ID = longPreferencesKey("active_child_id")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val LAUNCH_COUNT = intPreferencesKey("launch_count")
        val FIRST_LAUNCH_MILLIS = longPreferencesKey("first_launch_millis")
        val KOFI_DISMISSED_FOREVER = booleanPreferencesKey("kofi_dismissed_forever")
        val KOFI_LAST_SHOWN_MILLIS = longPreferencesKey("kofi_last_shown_millis")
        val LAST_BREAST_SIDE = stringPreferencesKey("last_breast_side")
        val FEEDING_ALARM_ENABLED = booleanPreferencesKey("feeding_alarm_enabled")
        val FEEDING_ALARM_INTERVAL_MIN = intPreferencesKey("feeding_alarm_interval_min")
        val FEEDING_ALARM_NEXT_MILLIS = longPreferencesKey("feeding_alarm_next_millis")
        val FEEDING_ALARM_AUTO_RESET = booleanPreferencesKey("feeding_alarm_auto_reset")
        val CHECKED_ESSENTIALS = stringSetPreferencesKey("checked_essentials")
        val FAVORITE_CONTRAST_CARDS = stringSetPreferencesKey("favorite_contrast_cards")
    }

    val prefsFlow: Flow<UserPrefs> = context.dataStore.data.map { p ->
        val defaultLang = if (Locale.getDefault().language.equals("de", ignoreCase = true)) {
            AppLanguage.DE
        } else {
            AppLanguage.EN
        }
        UserPrefs(
            language = p[Keys.LANGUAGE]?.let { AppLanguage.fromCode(it) } ?: defaultLang,
            softDarkMode = p[Keys.SOFT_DARK_MODE] ?: false,
            activeChildId = p[Keys.ACTIVE_CHILD_ID] ?: -1L,
            pinHash = p[Keys.PIN_HASH] ?: "",
            launchCount = p[Keys.LAUNCH_COUNT] ?: 0,
            firstLaunchMillis = p[Keys.FIRST_LAUNCH_MILLIS] ?: 0L,
            kofiDismissedForever = p[Keys.KOFI_DISMISSED_FOREVER] ?: false,
            kofiLastShownMillis = p[Keys.KOFI_LAST_SHOWN_MILLIS] ?: 0L,
            lastBreastSide = p[Keys.LAST_BREAST_SIDE] ?: "LEFT",
            feedingAlarmEnabled = p[Keys.FEEDING_ALARM_ENABLED] ?: false,
            feedingAlarmIntervalMinutes = p[Keys.FEEDING_ALARM_INTERVAL_MIN] ?: 180,
            feedingAlarmNextEpochMillis = p[Keys.FEEDING_ALARM_NEXT_MILLIS] ?: 0L,
            feedingAlarmAutoReset = p[Keys.FEEDING_ALARM_AUTO_RESET] ?: true,
            checkedEssentialIds = p[Keys.CHECKED_ESSENTIALS] ?: emptySet(),
            favoriteContrastCardIds = (p[Keys.FAVORITE_CONTRAST_CARDS] ?: emptySet())
                .mapNotNull { it.toIntOrNull() }
                .toSet()
        )
    }

    suspend fun recordAppLaunch() {
        val now = System.currentTimeMillis()
        context.dataStore.edit { p ->
            p[Keys.LAUNCH_COUNT] = (p[Keys.LAUNCH_COUNT] ?: 0) + 1
            if ((p[Keys.FIRST_LAUNCH_MILLIS] ?: 0L) == 0L) {
                p[Keys.FIRST_LAUNCH_MILLIS] = now
            }
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setSoftDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOFT_DARK_MODE] = enabled }
    }

    suspend fun setActiveChildId(childId: Long) {
        context.dataStore.edit { it[Keys.ACTIVE_CHILD_ID] = childId }
    }

    suspend fun setPinHash(hash: String) {
        context.dataStore.edit { it[Keys.PIN_HASH] = hash }
    }

    suspend fun setLastBreastSide(side: String) {
        context.dataStore.edit { it[Keys.LAST_BREAST_SIDE] = side }
    }

    suspend fun markKofiPromptShown(dismissForever: Boolean) {
        context.dataStore.edit { p ->
            p[Keys.KOFI_LAST_SHOWN_MILLIS] = System.currentTimeMillis()
            if (dismissForever) p[Keys.KOFI_DISMISSED_FOREVER] = true
        }
    }

    suspend fun updateFeedingAlarm(
        enabled: Boolean,
        intervalMinutes: Int,
        nextEpochMillis: Long,
        autoReset: Boolean
    ) {
        context.dataStore.edit { p ->
            p[Keys.FEEDING_ALARM_ENABLED] = enabled
            p[Keys.FEEDING_ALARM_INTERVAL_MIN] = intervalMinutes
            p[Keys.FEEDING_ALARM_NEXT_MILLIS] = nextEpochMillis
            p[Keys.FEEDING_ALARM_AUTO_RESET] = autoReset
        }
    }

    suspend fun toggleCheckedEssential(itemId: String) {
        context.dataStore.edit { p ->
            val current = p[Keys.CHECKED_ESSENTIALS] ?: emptySet()
            p[Keys.CHECKED_ESSENTIALS] = if (current.contains(itemId)) current - itemId else current + itemId
        }
    }

    suspend fun toggleFavoriteContrastCard(cardIndex: Int) {
        context.dataStore.edit { p ->
            val key = cardIndex.toString()
            val current = p[Keys.FAVORITE_CONTRAST_CARDS] ?: emptySet()
            p[Keys.FAVORITE_CONTRAST_CARDS] = if (current.contains(key)) current - key else current + key
        }
    }
}
