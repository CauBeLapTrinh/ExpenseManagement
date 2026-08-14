package com.example.ui.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object CurrencyUtils {

    fun formatVnd(amount: Double, showSign: Boolean = false, isIncome: Boolean = false): String {
        val symbols = DecimalFormatSymbols(Locale.GERMANY).apply {
            groupingSeparator = '.'
            decimalSeparator = ','
        }
        val formatter = DecimalFormat("#,###", symbols)
        val formattedNumber = formatter.format(Math.abs(amount))
        
        return when {
            showSign && isIncome -> "+$formattedNumber ₫"
            showSign && !isIncome -> "-$formattedNumber ₫"
            else -> "$formattedNumber ₫"
        }
    }

    fun formatVndCompact(amount: Double): String {
        return when {
            amount >= 1_000_000_000 -> String.format(Locale.US, "%.1f Tỷ", amount / 1_000_000_000.0)
            amount >= 1_000_000 -> String.format(Locale.US, "%.1f Tr", amount / 1_000_000.0)
            amount >= 1_000 -> String.format(Locale.US, "%.0f k", amount / 1_000.0)
            else -> "${amount.toLong()} ₫"
        }
    }

    fun getMonthYearDisplay(monthYear: String): String {
        return try {
            val parts = monthYear.split("-")
            if (parts.size == 2) {
                "Tháng ${parts[1]}/${parts[0]}"
            } else {
                monthYear
            }
        } catch (e: Exception) {
            monthYear
        }
    }

    fun formatDateDisplay(timestamp: Long): String {
        val calendar = Calendar.getInstance()
        val todayYear = calendar.get(Calendar.YEAR)
        val todayDay = calendar.get(Calendar.DAY_OF_YEAR)

        val txCalendar = Calendar.getInstance().apply { timeInMillis = timestamp }
        val txYear = txCalendar.get(Calendar.YEAR)
        val txDay = txCalendar.get(Calendar.DAY_OF_YEAR)

        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val timeStr = timeFormat.format(Date(timestamp))

        return when {
            todayYear == txYear && todayDay == txDay -> "Hôm nay, $timeStr"
            todayYear == txYear && todayDay - txDay == 1 -> "Hôm qua, $timeStr"
            else -> {
                val fullFormat = SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.getDefault())
                fullFormat.format(Date(timestamp))
            }
        }
    }

    fun formatGroupDateHeader(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = inputFormat.parse(dateString) ?: return dateString
            val calendar = Calendar.getInstance().apply { time = date }

            val dayOfWeek = when (calendar.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> "Thứ Hai"
                Calendar.TUESDAY -> "Thứ Ba"
                Calendar.WEDNESDAY -> "Thứ Tư"
                Calendar.THURSDAY -> "Thứ Năm"
                Calendar.FRIDAY -> "Thứ Sáu"
                Calendar.SATURDAY -> "Thứ Bảy"
                Calendar.SUNDAY -> "Chủ Nhật"
                else -> ""
            }

            val displayFormat = SimpleDateFormat("dd 'thg' MM, yyyy", Locale.getDefault())
            "$dayOfWeek, ${displayFormat.format(date)}"
        } catch (e: Exception) {
            dateString
        }
    }
}
