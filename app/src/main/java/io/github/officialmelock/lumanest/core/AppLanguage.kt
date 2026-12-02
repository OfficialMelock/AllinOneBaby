/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import java.util.Locale

enum class AppLanguage(val code: String, val displayName: String) {
    DE("de", "Deutsch"),
    EN("en", "English");

    fun toLocale(): Locale = when (this) {
        DE -> Locale.GERMANY
        EN -> Locale.US
    }

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DE
    }
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.DE }

@Composable
fun tr(de: String, en: String): String =
    if (LocalAppLanguage.current == AppLanguage.DE) de else en

fun AppLanguage.pick(de: String, en: String): String =
    if (this == AppLanguage.DE) de else en

data class BiText(val de: String, val en: String) {
    fun get(lang: AppLanguage): String = if (lang == AppLanguage.DE) de else en

    @Composable
    fun value(): String = get(LocalAppLanguage.current)
}
