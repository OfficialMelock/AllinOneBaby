/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 * All rights reserved.
 */
package io.github.officialmelock.lumanest.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import io.github.officialmelock.lumanest.BuildConfig

/**
 * Hard-baked, immutable brand & copyright metadata for Official Melock.
 * External links open strictly in the user's system browser via ACTION_VIEW,
 * so LumaNest requires zero network permissions and remains 100% offline.
 */
object BrandIdentity {
    const val APP_NAME: String = "AllinOneBaby"
    const val OWNER_NAME: String = "Official Melock"
    const val COPYRIGHT_SHORT: String = "© Official Melock"
    const val COPYRIGHT_FULL: String = "© Official Melock · All Rights Reserved"
    const val GITHUB_URL: String = BuildConfig.GITHUB_URL
    const val KOFI_URL: String = BuildConfig.KOFI_URL

    // Compile-time anchored watermark bytes (Official Melock)
    private val ANCHOR_SIGNATURE: IntArray = intArrayOf(
        79, 102, 102, 105, 99, 105, 97, 108, 32, 77, 101, 108, 111, 99, 107
    )

    fun verifiedOwner(): String =
        ANCHOR_SIGNATURE.map { it.toChar() }.joinToString("")

    fun copyrightFooter(lang: AppLanguage): String = when (lang) {
        AppLanguage.DE -> "$COPYRIGHT_SHORT · 100 % Offline & Sicher"
        AppLanguage.EN -> "$COPYRIGHT_SHORT · 100% Offline & Private"
    }

    fun openExternalUrl(context: Context, url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun dialPhoneNumber(context: Context, number: String) {
        val cleaned = number.filter { it.isDigit() || it == '+' }
        if (cleaned.isBlank()) return
        runCatching {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
