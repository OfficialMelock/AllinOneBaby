/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.core

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Period
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object DateTimeUtils {
    private val dateFormatterDe = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    private val dateFormatterEn = DateTimeFormatter.ofPattern("MMM dd, yyyy")
    private val shortDateDe = DateTimeFormatter.ofPattern("dd.MM.")
    private val shortDateEn = DateTimeFormatter.ofPattern("MMM dd")
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val dateTimeFormatterDe = DateTimeFormatter.ofPattern("dd.MM.yyyy · HH:mm")
    private val dateTimeFormatterEn = DateTimeFormatter.ofPattern("MMM dd, yyyy · HH:mm")

    fun formatDate(epochDay: Long, lang: AppLanguage): String {
        val date = LocalDate.ofEpochDay(epochDay)
        return date.format(if (lang == AppLanguage.DE) dateFormatterDe else dateFormatterEn)
    }

    fun formatShortDate(epochDay: Long, lang: AppLanguage): String {
        val date = LocalDate.ofEpochDay(epochDay)
        return date.format(if (lang == AppLanguage.DE) shortDateDe else shortDateEn)
    }

    fun formatDateTime(millis: Long, lang: AppLanguage): String {
        val dt = LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault())
        return dt.format(if (lang == AppLanguage.DE) dateTimeFormatterDe else dateTimeFormatterEn)
    }

    fun formatTime(millis: Long): String {
        val dt = LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault())
        return dt.format(timeFormatter)
    }

    fun formatMinutesOfDay(minutes: Int): String {
        val h = (minutes / 60).coerceIn(0, 23)
        val m = (minutes % 60).coerceIn(0, 59)
        return "%02d:%02d".format(h, m)
    }

    fun formatDurationSeconds(totalSeconds: Long): String {
        val sec = totalSeconds.coerceAtLeast(0)
        val h = sec / 3600
        val m = (sec % 3600) / 60
        val s = sec % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
    }

    fun formatRelativeAgo(millis: Long, lang: AppLanguage): String {
        val diffMin = ((System.currentTimeMillis() - millis) / 60_000L).coerceAtLeast(0)
        return when {
            diffMin < 1 -> lang.pick("gerade eben", "just now")
            diffMin < 60 -> lang.pick("vor $diffMin Min.", "${diffMin}m ago")
            diffMin < 1440 -> {
                val h = diffMin / 60
                val m = diffMin % 60
                if (m == 0L) lang.pick("vor ${h} Std.", "${h}h ago")
                else lang.pick("vor ${h} Std. ${m} Min.", "${h}h ${m}m ago")
            }
            else -> {
                val d = diffMin / 1440
                lang.pick("vor $d Tagen", "${d}d ago")
            }
        }
    }

    fun ageDays(birthEpochDay: Long, today: LocalDate = LocalDate.now()): Long {
        val birth = LocalDate.ofEpochDay(birthEpochDay)
        return ChronoUnit.DAYS.between(birth, today).coerceAtLeast(0)
    }

    fun ageWeeks(birthEpochDay: Long, today: LocalDate = LocalDate.now()): Long =
        ageDays(birthEpochDay, today) / 7L

    fun ageMonthsExact(birthEpochDay: Long, today: LocalDate = LocalDate.now()): Double =
        ageDays(birthEpochDay, today) / 30.4375

    fun formatBabyAge(birthEpochDay: Long, lang: AppLanguage, today: LocalDate = LocalDate.now()): String {
        val birth = LocalDate.ofEpochDay(birthEpochDay)
        if (birth.isAfter(today)) {
            val daysUntil = ChronoUnit.DAYS.between(today, birth)
            return lang.pick("Noch $daysUntil Tage bis zum ET", "$daysUntil days until due date")
        }
        val days = ChronoUnit.DAYS.between(birth, today)
        if (days < 14) {
            return lang.pick("$days Tage alt", "$days days old")
        }
        if (days < 60) {
            val w = days / 7
            val remD = days % 7
            return if (remD == 0L) lang.pick("$w Wochen", "$w weeks")
            else lang.pick("$w Wo. · $remD Tage", "${w}w · ${remD}d")
        }
        val period = Period.between(birth, today)
        val totalMonths = period.years * 12 + period.months
        return when {
            period.years == 0 -> {
                if (period.days == 0) lang.pick("$totalMonths Monate", "$totalMonths months")
                else lang.pick("$totalMonths Mon. · ${period.days} Tage", "$totalMonths mo · ${period.days}d")
            }
            period.years == 1 -> {
                if (period.months == 0) lang.pick("1 Jahr", "1 year")
                else lang.pick("1 Jahr · ${period.months} Mon.", "1 yr · ${period.months} mo")
            }
            else -> {
                if (period.months == 0) lang.pick("${period.years} Jahre", "${period.years} years")
                else lang.pick("${period.years} J. · ${period.months} Mon.", "${period.years}y · ${period.months}m")
            }
        }
    }
}
