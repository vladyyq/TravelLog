package com.example.travellog.utils

import android.content.Context
import com.example.travellog.R
import java.text.SimpleDateFormat
import java.util.Locale

object DateFormatters {
    fun display(context: Context, value: String): String {
        return try {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(value) ?: return value
            SimpleDateFormat(context.getString(R.string.date_display_pattern), context.resources.configuration.locales[0] ?: Locale.getDefault()).format(date)
        } catch (_: Exception) {
            value
        }
    }

    fun range(context: Context, start: String, end: String): String =
        context.getString(R.string.date_range, display(context, start), display(context, end))
}
