package com.example.util

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object GoldFormatter {
    private val decimalFormat = DecimalFormat("#,###")

    fun toPersianDigits(input: String): String {
        return input.replace('0', '۰')
            .replace('1', '۱')
            .replace('2', '۲')
            .replace('3', '۳')
            .replace('4', '۴')
            .replace('5', '۵')
            .replace('6', '۶')
            .replace('7', '۷')
            .replace('8', '۸')
            .replace('9', '۹')
    }

    fun formatRials(price: Long): String {
        val formatted = decimalFormat.format(price)
        return toPersianDigits(formatted) + " ریال"
    }

    fun formatTomans(price: Long): String {
        val tomans = price / 10
        val formatted = decimalFormat.format(tomans)
        return toPersianDigits(formatted) + " تومان"
    }

    fun rialToTomanValue(price: Long): Long {
        return price / 10
    }

    fun formatOnlyNumber(price: Long): String {
        return toPersianDigits(decimalFormat.format(price))
    }

    fun parseAndFormatTimestamp(isoString: String?): String {
        if (isoString.isNullOrEmpty()) return toPersianDigits("نامشخص")
        val englishFormattedTime = try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val date = parser.parse(isoString) ?: return "نامشخص"
            
            // Format to a clean time-only or simple readable format
            val formatter = SimpleDateFormat("HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getDefault() // Convert to device local time
            }
            formatter.format(date)
        } catch (e: Exception) {
            try {
                // Secondary parser for normal standard ISO without millis
                val parser2 = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val date2 = parser2.parse(isoString) ?: return "نامشخص"
                val formatter2 = SimpleDateFormat("HH:mm:ss", Locale.US).apply {
                    timeZone = TimeZone.getDefault()
                }
                formatter2.format(date2)
            } catch (e2: Exception) {
                // Return original string slice if it's typical ISO
                if (isoString.length >= 19) {
                    isoString.substring(11, 19)
                } else {
                    isoString
                }
            }
        }
        return toPersianDigits(englishFormattedTime)
    }
}
