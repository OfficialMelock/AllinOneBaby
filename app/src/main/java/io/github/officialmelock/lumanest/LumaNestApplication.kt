/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest

import android.app.Application
import io.github.officialmelock.lumanest.audio.StoryAudioManager
import io.github.officialmelock.lumanest.data.local.LumaNestDatabase
import io.github.officialmelock.lumanest.data.prefs.UserPreferencesRepository

class LumaNestApplication : Application() {
    val database: LumaNestDatabase by lazy { LumaNestDatabase.getInstance(this) }
    val preferences: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }
    val storyAudioManager: StoryAudioManager by lazy { StoryAudioManager(this) }
}
