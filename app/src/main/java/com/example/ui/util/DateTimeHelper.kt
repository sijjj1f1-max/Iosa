package com.example.ui.util

import android.icu.text.DateFormat as IcuDateFormat
import android.icu.util.IslamicCalendar
import android.os.Build
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateTimeHelper {

    private val arabicLocale = Locale("ar")
    private val latinLocale = Locale.US

    fun formatTime(date: Date = Date()): String {
        return SimpleDateFormat("HH:mm", latinLocale).format(date)
    }

    fun formatTime12(date: Date = Date()): String {
        return SimpleDateFormat("h:mm", latinLocale).format(date)
    }

    fun formatAmPmAr(date: Date = Date()): String {
        val hour = SimpleDateFormat("HH", latinLocale).format(date).toIntOrNull() ?: 12
        return if (hour < 12) "ص" else "م"
    }

    fun formatGregorianDateAr(date: Date = Date()): String {
        return SimpleDateFormat("EEEE، d MMMM", arabicLocale).format(date)
    }

    fun formatShortDayAr(date: Date = Date()): String {
        return SimpleDateFormat("EEEE", arabicLocale).format(date)
    }

    fun formatHijriDateAr(date: Date = Date()): String {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                val hijri = IslamicCalendar().apply { time = date }
                val day = hijri.get(IslamicCalendar.DAY_OF_MONTH)
                val monthIdx = hijri.get(IslamicCalendar.MONTH)
                val year = hijri.get(IslamicCalendar.YEAR)
                val months = arrayOf(
                    "محرم", "صفر", "ربيع الأول", "ربيع الثاني",
                    "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
                    "رمضان", "شوال", "ذو القعدة", "ذو الحجة",
                )
                val monthName = months.getOrElse(monthIdx) { "" }
                "$day $monthName $year هـ"
            } else {
                ""
            }
        } catch (_: Exception) {
            ""
        }
    }

    fun formatSeconds(seconds: Int): String {
        val clamped = seconds.coerceAtLeast(0)
        val mins = clamped / 60
        val secs = clamped % 60
        return String.format(latinLocale, "%02d:%02d", mins, secs)
    }

    fun formatGb(gb: Float): String {
        return String.format(latinLocale, "%.1f", gb.coerceAtLeast(0f))
    }

    @Suppress("unused")
    fun safeUnusedCheck(): Int = IcuDateFormat.LONG
}
